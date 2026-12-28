package dev.everworld;

import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import java.util.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.*;

public final class WorldData extends SavedData {
    private static final Gson JSON = new Gson();
    private static final int PAGE = 12000;
    static final Codec<WorldData> CODEC = Codec.STRING.listOf().xmap(
        WorldData::restore, WorldData::pages);
    static final SavedDataType<WorldData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("everworld","world"), WorldData::new, CODEC, null);
    final Simulation sim;
    final transient Active active=new Active();
    transient long remaining;
    transient long lastTime = -1, nanos;
    final transient Map<UUID,Integer> requests = new HashMap<>();

    public WorldData() { this(new Simulation()); }
    WorldData(Simulation sim) {
        this.sim = sim;
        for (var t : sim.towns) remaining += sim.clock.day()-t.processed;
    }
    static WorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private List<String> rejected;
    boolean locked() { return rejected!=null; }

    static WorldData restore(List<String> pages) {
        try {
            return decode(String.join("",pages));
        } catch (RuntimeException invalid) {
            var locked=new WorldData();
            locked.rejected=List.copyOf(pages);
            locked.sim.paused=true;
            System.getLogger("everworld").log(System.Logger.Level.ERROR,
                "Everworld data rejected. Simulation disabled. Restore a backup before continuing.",invalid);
            return locked;
        }
    }

    record Save(int version, Simulation simulation) {}
    List<String> pages() {
        if (locked()) return rejected;
        String json = JSON.toJson(new Save(4,sim));
        List<String> pages = new ArrayList<>();
        for (int i=0; i<json.length(); i+=PAGE)
            pages.add(json.substring(i, Math.min(i+PAGE,json.length())));
        return pages;
    }

    static WorldData decode(String json) {
        Save save = JSON.fromJson(json, Save.class);
        if (save.version == 1) {
            for (var town : save.simulation.towns) town.order=null;
            save=new Save(2,save.simulation);
        }
        if (save.version==2) {
            for (var t : save.simulation.towns) {
                Simulation.households(t);
                t.y=Integer.MIN_VALUE;
                for (var p : t.people) { p.health=20; p.worked=-1; }
            }
            save=new Save(3,save.simulation);
        }
        if (save.version==3) {
            for (var town:save.simulation.towns) town.district=new District();
            save.simulation.foodIn=save.simulation.foodStock();
            save.simulation.foodUsed=0;
            save=new Save(4,save.simulation);
        }
        if (save.version != 4) throw new IllegalArgumentException("Unsupported Everworld schema");
        Simulation s = save.simulation;
        if (s.clock == null || s.towns.size() > Simulation.LIMIT || s.issued < 0 ||
            s.issued > Simulation.LIMIT*2000L || s.circulating < 0 || s.audit() != 0)
            throw new IllegalArgumentException("Invalid Everworld ledger");
        if (s.land.size()>8192 || s.land.values().stream().anyMatch(e->e.use==null || !s.accounts.containsKey(e.owner) ||
            (e.tenant!=null && !s.accounts.containsKey(e.tenant))))
            throw new IllegalArgumentException("Invalid title");
        s.regions.clear();
        Set<UUID> ids = new HashSet<>();
        for (int i=0; i<s.towns.size(); i++) {
            var t = s.towns.get(i);
            if (t.district==null || !t.district.balanced() || t.district.buildings.size()>District.MAX ||
                t.district.surveyed.size()>District.MAX || t.district.buildings.stream().anyMatch(b->b.kind==null || !b.valid(t)))
                throw new IllegalArgumentException("Invalid district");
            if (t.council==null || t.council.partner<-1 || t.council.partner>=s.towns.size() ||
                t.council.partner==i || t.council.tax<0 || t.council.tax>2) throw new IllegalArgumentException("Invalid government");
            if (t.credit!=null && (t.credit.balance<1 || t.credit.balance>24 ||
                !s.accounts.containsKey(t.credit.borrower) ||
                !Objects.equals(s.accounts.get(t.credit.borrower).lender,Simulation.region(t.x,t.z))))
                throw new IllegalArgumentException("Invalid loan");
            if (t.expedition!=null && (t.expedition.destination()<0 || t.expedition.destination()>=s.towns.size() ||
                t.expedition.cash()!=60 || t.expedition.bread()!=32 || t.expedition.party().size()>2))
                throw new IllegalArgumentException("Invalid expedition");
            if (t.site!=null && !t.site.valid(t)) throw new IllegalArgumentException("Invalid worksite");
            if (t.order!=null && (t.order.status==null || (t.order.buyer!=null &&
                !s.accounts.containsKey(t.order.buyer)))) throw new IllegalArgumentException("Invalid order");
            if (t.bakery != null && (!s.accounts.containsKey(t.bakery.owner) || (t.bakery.partner!=null && !s.accounts.containsKey(t.bakery.partner)) || t.bakery.cash<0 || t.bakery.bread<0 || t.bakery.grain<0)) throw new IllegalArgumentException("Invalid bakery");
            if (s.regions.put(Simulation.region(t.x,t.z),i) != null || t.treasury < 0 ||
                t.processed < 0 || t.processed > s.clock.day() || t.grain < 0 || t.bread < 0 ||
                t.people.size()>64 || (t.cargo != null && (t.cargo.destination()<0 ||
                t.cargo.destination()>=s.towns.size() || t.cargo.bread()!=8)))
                throw new IllegalArgumentException("Invalid Everworld town " + i);
            for (var p : t.people)
                if (p.household==null || p.health<=0 || p.health>20 || p.id == null || !ids.add(p.id) || p.savings < 0)
                    throw new IllegalArgumentException("Invalid Everworld citizen");
        }
        for (var entry : s.accounts.entrySet()) {
            var a=entry.getValue();
            if (a.lender!=null && (!s.regions.containsKey(a.lender) || Credit.find(s,a)==null ||
                !entry.getKey().equals(Credit.find(s,a).borrower))) throw new IllegalArgumentException("Invalid lender");
        }
        for (var a : s.accounts.values())
            if (a.wallet < 0 || a.bank < 0) throw new IllegalArgumentException("Negative balance");
        if (s.cursor < 0 || s.cursor >= s.towns.size()) s.cursor = 0;
        return new WorldData(s);
    }
}
