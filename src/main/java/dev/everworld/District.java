package dev.everworld;

import java.util.*;
import static dev.everworld.Simulation.*;

/** A town's surveyed land, work orders, production stocks and paid labor. */
final class District {
    enum Kind { HOME, FARM, MILL, FORGE, LOOM, INN, WATCH }
    enum Tier { CAMP, HAMLET, VILLAGE, LARGE_VILLAGE, TOWN, CITY, METROPOLIS }
    record Plot(int x,int y,int z) {}
    static final int MAX=24;
    List<Plot> surveyed=new ArrayList<>();
    List<Worksite> buildings=new ArrayList<>();
    int surveyCursor;
    long limit=18;
    int timber=16, forest=96, ore, deposit=160, ingots, tools, wool, cloth, coats;
    long cut, regrown, mined, smelted, forged, wornTools, shorn, woven, sewn, wornCoats;
    long wages, receipts, output, starts;
    int employment, unemployed, guards;
    boolean delegated=true;
    transient boolean active;
    transient int inspectCursor;
    transient long planned=-1;

    boolean available(int x,int z) {
        for (var site:buildings)
            if (Math.abs(site.x-x)<5 && Math.abs(site.z-z)<5) return false;
        return true;
    }
    int count(Kind k) {
        int n=0;
        for (var site:buildings) if (site.kind==k && site.functional()) n++;
        return n;
    }
    int capacity(Town t) { return 4*(t.houses+count(Kind.HOME)); }
    Tier tier(Town t) {
        int n=t.people.size(), works=0;
        for (var b:buildings) if (b.functional()) works++;
        int support=Math.min(n,Math.min(capacity(t), (int)Math.min(t.treasury/4,t.bread/2)));
        if (support>=56 && works>=16 && guards>0 && t.relations>=10) return Tier.METROPOLIS;
        if (support>=36 && works>=10 && employment>=12) return Tier.CITY;
        if (support>=24 && works>=5 && employment>=8) return Tier.TOWN;
        if (support>=16 && works>=3) return Tier.LARGE_VILLAGE;
        if (support>=10 && works>=1) return Tier.VILLAGE;
        return support>=5?Tier.HAMLET:Tier.CAMP;
    }
    Worksite pending() {
        for (var b:buildings) if (!b.finished() && b.phase!=Worksite.Phase.BLOCKED) return b;
        return null;
    }
    Worksite unpaid() {
        for (var b:buildings) if (b.paid<Worksite.COUNT) return b;
        return null;
    }

    Kind need(Town t,Calendar.Season season,boolean trade) {
        int n=t.people.size();
        int reserve=n*(season==Calendar.Season.AUTUMN?24:10);
        if ((t.bread<reserve || t.fertility<0) && count(Kind.FARM)<1+n/24) return Kind.FARM;
        if (n+1>=capacity(t) && n<64 && t.bread>=n*3) return Kind.HOME;
        if (t.grain>=3*n && t.bakery==null && count(Kind.MILL)==0) return Kind.MILL;
        if (n>=8 && count(Kind.FORGE)==0 && deposit>0) return Kind.FORGE;
        if (n>=6 && count(Kind.LOOM)==0 && (unemployed>0 || season==Calendar.Season.AUTUMN)) return Kind.LOOM;
        if (trade && n>=8 && count(Kind.INN)==0) return Kind.INN;
        if (n>=12 && (trade || t.relations>0) && count(Kind.WATCH)==0) return Kind.WATCH;
        return null;
    }

    boolean plan(Town t,Calendar.Season season,boolean trade) {
        if (!delegated || limit<Worksite.COUNT || unpaid()!=null || surveyed.isEmpty() ||
            t.people.isEmpty() || buildings.size()>=MAX || timber<12 || t.treasury<Worksite.COUNT+5L*t.people.size() ||
            (t.site!=null && t.site.running())) return false;
        Kind kind=need(t,season,trade);
        if (kind==null || t.people.stream().noneMatch(p->p.adult() && !t.away(p))) return false;
        var plot=surveyed.removeFirst();
        if (!available(plot.x,plot.z)) return false;
        var b=new Worksite(null,plot.x,plot.y,plot.z);
        b.kind=kind;
        b.phase=Worksite.Phase.SUPPLIED;
        t.treasury-=Worksite.COUNT;
        b.reserved=Worksite.COUNT;
        timber-=12;
        buildings.add(b);
        starts++;
        return true;
    }

    static void labor(Worksite b,Citizen p) {
        if (b.paid>=Worksite.COUNT || b.reserved<=0) throw new IllegalStateException("Unfunded labor");
        b.paid++;
        b.reserved--;
        p.savings++;
        p.skill=Math.min(100,p.skill+1);
        b.worker=p.id;
    }

    // Recomputed for each operating day. Hire in stable roster order, with no repeat census.
    private transient int free, nextHire;

    private boolean hire(Town t,String job,Worksite workplace) {
        if (t.treasury<1) return false;
        // Keep at least one adult available for communal food production.
        int needed=t.bread<20*t.people.size() ? (t.people.size()+3)/4 : 1;
        if (free<=needed && !job.equals("grower")) return false;
        while (nextHire<t.people.size()) {
            var p=t.people.get(nextHire++);
            if (!p.adult() || t.away(p) || p.job!=null ||
                (t.bakery!=null && p.id.equals(t.bakery.worker))) continue;
            free--;
            p.job=job;
            p.savings++;
            t.treasury--;
            if (workplace!=null) workplace.worker=p.id;
            p.skill=Math.min(100,p.skill+1);
            wages++;
            employment++;
            return true;
        }
        return false;
    }
    private Worksite first(Kind kind) {
        for (var b:buildings) if (b.kind==kind && b.functional()) return b;
        return null;
    }

    int operate(Simulation s,Town t,long day,Calendar.Season season,boolean trade) {
        int n=t.people.size();
        employment=0;
        guards=0;
        int adults=0;
        nextHire=free=0;
        for (var p:t.people) {
            p.job=null;
            if (p.adult() && !t.away(p)) {
                adults++;
                if (t.bakery==null || !p.id.equals(t.bakery.worker)) free++;
            }
        }
        // Skip the already matched prefix only. Death or migration can leave gaps.
        int matched=0;
        for (var b:buildings) {
            b.operating=false;
            if (b.kind==Kind.HOME && b.functional()) {
                b.worker=null;
                long address=b.address();
                for (int i=matched;i<n;i++) {
                    var p=t.people.get(i);
                    if (p.home!=null && p.home!=address) continue;
                    if (i==matched) matched++;
                    if (p.home==null) p.home=address;
                    b.worker=p.household;
                    b.operating=true;
                    break;
                }
            }
        }
        if (n==0) { unemployed=0; return 0; }
        Worksite site=unpaid();
        if (!active && site!=null && site.running() && site.phase!=Worksite.Phase.BLOCKED) {
            for (var p:t.people) {
                if (!p.adult() || t.away(p) || site.reserved==0 || p.id.equals(site.worker)) continue;
                labor(site,p);
                p.job="builder";
                employment++;
                break;
            }
            if (employment==0) for (var p:t.people) if (p.adult() && !t.away(p)) {
                labor(site,p);
                p.job="builder";
                employment++;
                break;
            }
        }
        if (employment>0 && (t.bakery==null || !site.worker.equals(t.bakery.worker))) free--;
        if (day%4==0 && forest<96 && season!=Calendar.Season.WINTER) { forest++; regrown++; }
        if (forest>0 && timber<24 && hire(t,"forester",null)) {
            int logs=Math.min(forest,tools>0?3:2);
            forest-=logs; timber+=logs; cut+=logs;
            if (tools>0 && day%4==0) { tools--; wornTools++; }
        }
        var forge=first(Kind.FORGE);
        if (forge!=null) {
            if (deposit>0 && ore<4 && tools<6 && hire(t,"miner",forge)) { ore++; deposit--; mined++; }
            if (ore>=2 && timber>12 && tools<6 && hire(t,"smith",forge)) {
                ore-=2; timber--; smelted++; ingots++; forge.operating=true;
            }
            if (ingots>=2 && hire(t,"smith",forge)) { ingots-=2; forged++; tools++; }
        }
        var loom=first(Kind.LOOM);
        if (loom!=null && coats<n) {
            if (wool<4 && t.grain>=2 && hire(t,"shepherd",loom)) {
                t.grain-=2; s.foodUsed+=2; shorn+=2; wool+=2;
            }
            if (wool>=2 && hire(t,"weaver",loom)) {
                wool-=2; woven++; cloth++; loom.operating=true;
                if (cloth>=2) { cloth-=2; coats++; sewn++; }
            }
        }
        if (season==Calendar.Season.WINTER && coats>0) for (var p:t.people)
            if (p.insulatedUntil<=day && p.savings>=2 && !t.away(p)) {
                coats--; wornCoats++; p.insulatedUntil=day+120;
                p.savings-=2; t.treasury+=2; receipts+=2;
                break;
            }
        for (var farm:buildings) if (farm.kind==Kind.FARM && farm.functional() &&
            season!=Calendar.Season.WINTER && t.grain<=4988 && hire(t,"grower",farm)) {
            int yield=tools>0?12:8;
            s.foodIn+=yield;
            t.grain+=yield; output+=yield; farm.operating=true;
        }
        var mill=first(Kind.MILL);
        if (mill!=null && t.grain>=6 && t.bread<n*20 && hire(t,"miller",mill)) {
            t.grain-=6; t.bread+=2; mill.operating=true;
        }
        var watch=first(Kind.WATCH);
        if (watch!=null && t.bread>n*2 && tools>0 && hire(t,"guard",watch)) {
            t.bread--; s.foodUsed+=3; guards=1; watch.operating=true;
        }
        var inn=first(Kind.INN);
        if (inn!=null && t.cargo!=null && t.bread>n && hire(t,"host",inn)) {
            t.bread--; s.foodUsed+=3; inn.operating=true;
        }
        unemployed=Math.max(0,adults-employment-(t.bakery!=null && t.bakery.worker!=null?1:0));
        plan(t,season,trade);
        return free;
    }

    boolean balanced() {
        return timber>=0 && forest>=0 && ore>=0 && deposit>=0 && ingots>=0 && tools>=0 &&
            wool>=0 && cloth>=0 && coats>=0 && starts==buildings.size() &&
            96+regrown==forest+cut && 16+cut==timber+12*starts+smelted &&
            160==deposit+mined && mined==ore+smelted*2 && smelted==ingots+2*forged &&
            forged==tools+wornTools && shorn==wool+2*woven && woven==cloth+2*sewn && sewn==coats+wornCoats;
    }
}
