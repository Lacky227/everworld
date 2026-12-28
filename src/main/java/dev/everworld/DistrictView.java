package dev.everworld;

import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;

public record DistrictView(String tier,int beds,int employed,int unemployed,long funds,int timber,int tools,
    int coats,int projects,String project,int paid,int built,boolean delegated,String deed,String use,
    String state,int tax,int council,boolean citizen,int fine,int guards,String firm,long dividends,int cash) {

    static DistrictView capture(Simulation s,Simulation.Town t,UUID id,int x,int z) {
        var title=s.land.get(Estate.key(x,z));
        String deed=Estate.status(s,x,z,id);
        String use=title==null?"unclaimed":title.use.name();
        if (t==null) return new DistrictView("WILD",0,0,0,0,0,0,0,0,"NONE",0,0,false,deed,use,
            "NONE",0,0,false,0,0,"none",0,0);
        var a=s.accounts.get(id);
        var d=t.district;
        var b=d.pending();
        if (b==null && !d.buildings.isEmpty()) b=d.buildings.getLast();
        var bakery=t.bakery;
        boolean insider=bakery!=null && (id.equals(bakery.owner) || id.equals(bakery.partner));
        long key=Simulation.region(t.x,t.z);
        return new DistrictView(d.tier(t).name(),d.capacity(t),d.employment,d.unemployed,t.treasury,
            d.timber,d.tools,d.coats,d.buildings.size(),b==null?"NONE":b.kind.name(),
            b==null?0:b.paid,b==null?0:b.placed,d.delegated,deed,use,
            t.council.capital?"CAPITAL":t.council.treaty.name(),t.council.tax,t.council.seats.size(),
            Objects.equals(a.citizenship,key),a.fines.getOrDefault(key,0),d.guards,
            bakery==null?"none":bakery.suspended?"paused":bakery.openShares?"open":"running",
            insider?bakery.dividends:0,insider?(int)bakery.cash:-1);
    }

    void write(RegistryFriendlyByteBuf b) {
        b.writeUtf(tier,16);
        b.writeInt(beds); b.writeInt(employed); b.writeInt(unemployed); b.writeLong(funds);
        b.writeInt(timber); b.writeInt(tools); b.writeInt(coats); b.writeInt(projects);
        b.writeUtf(project,16); b.writeInt(paid); b.writeInt(built); b.writeBoolean(delegated);
        b.writeUtf(deed,16); b.writeUtf(use,16); b.writeUtf(state,16);
        b.writeInt(tax); b.writeInt(council); b.writeBoolean(citizen); b.writeInt(fine); b.writeInt(guards);
        b.writeUtf(firm,16); b.writeLong(dividends); b.writeInt(cash);
    }
    static DistrictView read(RegistryFriendlyByteBuf b) {
        return new DistrictView(b.readUtf(16),b.readInt(),b.readInt(),b.readInt(),b.readLong(),
            b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readUtf(16),b.readInt(),b.readInt(),
            b.readBoolean(),b.readUtf(16),b.readUtf(16),b.readUtf(16),b.readInt(),b.readInt(),
            b.readBoolean(),b.readInt(),b.readInt(),b.readUtf(16),b.readLong(),b.readInt());
    }
}
