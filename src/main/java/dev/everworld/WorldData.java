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
        pages -> decode(String.join("",pages)), WorldData::pages);
    static final SavedDataType<WorldData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("everworld","world"), WorldData::new, CODEC, null);
    final Simulation sim;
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

    record Save(int version, Simulation simulation) {}
    List<String> pages() {
        String json = JSON.toJson(new Save(2,sim));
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
        if (save.version != 2) throw new IllegalArgumentException("Unsupported Everworld schema");
        Simulation s = save.simulation;
        if (s.clock == null || s.towns.size() > Simulation.LIMIT || s.issued < 0 ||
            s.issued > Simulation.LIMIT*2000L || s.circulating < 0 || s.audit() != 0)
            throw new IllegalArgumentException("Invalid Everworld ledger");
        s.regions.clear();
        Set<UUID> ids = new HashSet<>();
        for (int i=0; i<s.towns.size(); i++) {
            var t = s.towns.get(i);
            if (t.order!=null && (t.order.status==null || (t.order.buyer!=null &&
                !s.accounts.containsKey(t.order.buyer)))) throw new IllegalArgumentException("Invalid order");
            if (t.bakery != null && (!s.accounts.containsKey(t.bakery.owner) || t.bakery.cash<0 || t.bakery.bread<0 || t.bakery.grain<0)) throw new IllegalArgumentException("Invalid bakery");
            if (s.regions.put(Simulation.region(t.x,t.z),i) != null || t.treasury < 0 ||
                t.processed < 0 || t.processed > s.clock.day() || t.grain < 0 || t.bread < 0 ||
                t.people.size()>64 || (t.cargo != null && (t.cargo.destination()<0 ||
                t.cargo.destination()>=s.towns.size() || t.cargo.bread()!=8)))
                throw new IllegalArgumentException("Invalid Everworld town " + i);
            for (var p : t.people)
                if (p.id == null || !ids.add(p.id) || p.savings < 0)
                    throw new IllegalArgumentException("Invalid Everworld citizen");
        }
        for (var a : s.accounts.values())
            if (a.wallet < 0 || a.bank < 0) throw new IllegalArgumentException("Negative balance");
        if (s.cursor < 0 || s.cursor >= s.towns.size()) s.cursor = 0;
        return new WorldData(s);
    }
}
