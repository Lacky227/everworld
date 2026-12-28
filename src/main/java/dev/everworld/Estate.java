package dev.everworld;

import java.util.*;
import static dev.everworld.Simulation.*;

/** A private title reserves an 8x8 footprint against municipal development. */
final class Estate {
    enum Use { RESIDENTIAL, COMMERCIAL, AGRICULTURAL, INDUSTRIAL, PROTECTED }
    UUID owner,tenant;
    long expires;
    Use use=Use.RESIDENTIAL;
    boolean sale, rental;
    static long key(int x,int z) { return ((long)(x>>3)<<32)|((z>>3)&0xffffffffL); }

    boolean leased(long day) { return tenant!=null && day<expires; }
    boolean permits(UUID actor,long day) {
        return use!=Use.PROTECTED && actor!=null && actor.equals(leased(day)?tenant:owner);
    }
    static boolean clear(Simulation s,int x,int z,UUID actor) {
        for (int dx=-2;dx<=2;dx+=4) for(int dz=-2;dz<=2;dz+=4) {
            var title=s.land.get(key(x+dx,z+dz));
            if (title!=null && !title.permits(actor,s.clock.day())) return false;
        }
        return true;
    }
    static boolean overlaps(int x,int z,int cx,int cz) {
        int left=x&~7, top=z&~7;
        return cx>=left-2 && cx<=left+9 && cz>=top-2 && cz<=top+9;
    }

    static boolean transact(Simulation s,UUID id,int x,int z,String action) {
        var payer=s.accounts.get(id);
        if (payer==null) return false;
        long key=key(x,z);
        var title=s.land.get(key);
        var t=s.local(x,z);
        if (title==null) {
            if (!action.equals("claim") || payer.wallet<24 || s.land.size()>=8192 || s.towns.isEmpty()) return false;
            for (var town:s.towns) {
                if (Math.abs(town.x-x)>48 || Math.abs(town.z-z)>48) continue;
                if (town.site!=null && overlaps(x,z,town.site.x,town.site.z)) return false;
                for (var b:town.district.buildings) if (overlaps(x,z,b.x,b.z)) return false;
            }
            for (var town:s.towns)
                town.district.surveyed.removeIf(p->overlaps(x,z,p.x(),p.z()));
            title=new Estate();
            title.owner=id;
            s.land.put(key,title);
            payer.wallet-=24;
            (t==null?s.towns.getFirst():t).treasury+=24;
            return true;
        }
        if (title.leased(s.clock.day())) return false;
        if (id.equals(title.owner)) {
            switch(action) {
                case "list" -> { title.sale=!title.sale; title.rental=false; }
                case "lease" -> { title.rental=!title.rental; title.sale=false; }
                case "zone" -> title.use=Use.values()[(title.use.ordinal()+1)%Use.values().length];
                default -> { return false; }
            }
            return true;
        }
        boolean purchase=action.equals("claim") && title.sale;
        if (!purchase && !(action.equals("rent") && title.rental)) return false;
        int price=purchase?30:10;
        if (payer.wallet<price) return false;
        int tax=t==null?0:price*t.council.tax/10;
        payer.wallet-=price;
        s.accounts.get(title.owner).wallet+=price-tax;
        if (t!=null) { t.treasury+=tax; t.council.revenue+=tax; }
        if (purchase) { title.owner=id; title.tenant=null; }
        else { title.tenant=id; title.expires=s.clock.day()+30; }
        title.sale=title.rental=false;
        return true;
    }

    static String status(Simulation s,int x,int z,UUID id) {
        var e=s.land.get(key(x,z));
        if (e==null) return "free";
        if (e.leased(s.clock.day())) return id.equals(e.tenant)?"tenant":"leased";
        if (e.sale) return "listed";
        if (e.rental) return "offered";
        return id.equals(e.owner)?"owned":"private";
    }
}
