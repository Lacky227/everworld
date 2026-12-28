package dev.everworld;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

final class Active {
    final Map<UUID,Resident> bodies=new HashMap<>();
    final Map<UUID,PackAnimal> packs=new HashMap<>();
    private int cursor;
    private final Set<District> previous=new HashSet<>();
    private final ArrayDeque<Simulation.Town> visits=new ArrayDeque<>();
    private int routes;
    private Crew crew;

    // A town visit can span ticks, but its placement allowance is shared by all four workers.
    private static final class Crew {
        final Simulation.Town town;
        final BlockPos home;
        final Worksite site;
        final List<Simulation.Citizen> roster=new ArrayList<>(4);
        int next;
        boolean built;

        Crew(Simulation.Town town,BlockPos home,Worksite site) {
            this.town=town;
            this.home=home;
            this.site=site;
            // Stable adult-first order without sorting the entire population.
            for (int pass=0;pass<2;pass++) for (var person:town.people) {
                if (person.adult()==(pass==0) && !town.away(person)) roster.add(person);
                if (roster.size()==4) return;
            }
        }
    }

    boolean pending() { return crew!=null || !visits.isEmpty() || routes>0; }

    // One candidate per visit. Only surveyed plots can be used off-screen.
    static void survey(ServerLevel level,Simulation s,Simulation.Town t) {
        var d=t.district;
        if (d.surveyed.size()+d.buildings.size()>=District.MAX) return;
        int k=Math.floorMod(d.surveyCursor++,24);
        int slot=(k+13)%25;
        if (slot==12) return;
        int x=t.x+6*(slot%5-2), z=t.z+6*(slot/5-2);
        if (!Estate.clear(s,x,z,null) || !d.available(x,z) || (t.site!=null && Math.abs(t.site.x-x)<5 && Math.abs(t.site.z-z)<5)) return;
        for (var plot:d.surveyed) if (plot.x()==x && plot.z()==z) return;
        var pos=ground(level,x,z);
        if (pos==null || Math.abs(pos.getY()-t.y)>3 || !level.canSeeSky(pos)) return;
        var site=new Worksite(null,x,pos.getY(),z);
        if (Construction.clear(level,site)) d.surveyed.add(new District.Plot(x,pos.getY(),z));
    }

    static Worksite select(ServerLevel level,Simulation.Town t) {
        if (t.site!=null && t.site.running()) return t.site;
        var d=t.district;
        if (!d.buildings.isEmpty()) {
            var b=d.buildings.get(Math.floorMod(d.inspectCursor++,d.buildings.size()));
            Construction.inspect(level,b);
            if (b.phase==Worksite.Phase.BLOCKED && Construction.clear(level,b)) b.phase=Worksite.Phase.BUILDING;
        }
        return d.pending();
    }

    void accompany(ServerLevel level,WorldData data,Resident driver) {
        var town=driver.town;
        if (town.pack==null || town.cargo==null || !driver.getUUID().equals(town.courier)) return;
        var pack=packs.get(town.pack);
        if (pack==null) {
            if (packs.size()>=12 || level.getEntity(town.pack)!=null) return;
            var point=ground(level,driver.getBlockX()+2,driver.getBlockZ());
            if (point==null || Math.abs(point.getY()-driver.getBlockY())>2) return;
            pack=new PackAnimal(level,data,town);
            pack.snapTo(point.getX()+.5,point.getY(),point.getZ()+.5);
            if (!level.noCollision(pack) || !level.addFreshEntity(pack)) return;
            packs.put(town.pack,pack);
        }
        if (pack.distanceTo(driver)>3) pack.getNavigation().moveTo(driver,.9);
    }

    static BlockPos ground(ServerLevel level,int x,int z) {
        if (!level.hasChunkAt(new BlockPos(x,64,z))) return null;
        int y=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        var pos=new BlockPos(x,y,z);
        if (!level.isPositionEntityTicking(pos) || !level.getWorldBorder().isWithinBounds(pos) ||
            !level.getBlockState(pos.below()).isSolidRender() ||
            !level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return null;
        return pos;
    }

    Resident realize(ServerLevel level,WorldData data,Simulation.Town town,Simulation.Citizen citizen,BlockPos pos) {
        var old=bodies.get(citizen.id);
        if (old!=null && !old.isRemoved()) return old;
        if (bodies.size()>=48 || !town.people.contains(citizen) || !level.hasChunkAt(pos) ||
            !level.isPositionEntityTicking(pos) || level.getEntity(citizen.id)!=null) return null;
        var entity=new Resident(level,data,town,citizen);
        entity.snapTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
        if (!level.noCollision(entity) || !level.addFreshEntity(entity)) return null;
        bodies.put(citizen.id,entity);
        return entity;
    }

    void retire(UUID id) {
        Resident entity=bodies.remove(id);
        if (entity!=null && !entity.isRemoved()) entity.discard();
    }

    private static boolean nearby(ServerLevel level,int x,int z) {
        for (var p : level.players()) {
            double dx=p.getX()-x,dz=p.getZ()-z;
            if (!p.isSpectator() && dx*dx+dz*dz<64*64) return true;
        }
        return false;
    }

    private void begin(ServerLevel level,WorldData data) {
        var s=data.sim;
        for (var r : List.copyOf(bodies.values())) {
            if (r.isRemoved() || !r.town.people.contains(r.citizen) ||
                !nearby(level,r.blockPosition().getX(),r.blockPosition().getZ()) ||
                (!r.town.away(r.citizen) &&
                 Math.hypot(r.getX()-r.town.x,r.getZ()-r.town.z)>48)) retire(r.citizen.id);
        }
        for (var pack : List.copyOf(packs.values())) {
            var driver=bodies.get(pack.town.courier);
            if (pack.isRemoved() || pack.town.cargo==null || driver==null || pack.distanceTo(driver)>24) {
                if (!pack.isRemoved()) pack.discard();
                packs.remove(pack.getUUID());
            }
        }
        for (var d:previous) d.active=false;
        previous.clear();
        if (s.paused || level.players().isEmpty()) return;
        routes=Math.min(128,s.towns.size());
        for (var p : level.players()) {
            if (p.isSpectator()) continue;
            var pos=p.blockPosition();
            for (int x=-512;x<=512;x+=512) for (int z=-512;z<=512;z+=512) {
                var town=s.at(pos.getX()+x,pos.getZ()+z);
                if (town==null || Math.hypot(p.getX()-town.x,p.getZ()-town.z)>64 ||
                    !previous.add(town.district)) continue;
                town.district.active=true;
                visits.addLast(town);
            }
        }
    }

    void update(ServerLevel level,WorldData data,int slot,long deadline) {
        var s=data.sim;
        if (slot==0) begin(level,data);
        if (s.paused || level.players().isEmpty()) {
            visits.clear();
            crew=null;
            routes=0;
            return;
        }
        int minimum=TickBudget.minimum(visits.size()+(crew==null?0:1),slot);
        int completed=0;
        while (crew!=null || !visits.isEmpty()) {
            if (crew==null) {
                var town=visits.removeFirst();
                if (slot==0 || inRange(level,town)) crew=prepare(level,data,town);
                if (crew==null) town.district.active=false;
            } else if (!inRange(level,crew.town)) {
                crew.town.district.active=false;
                crew=null;
            }
            if (crew!=null) {
                visit(level,data,crew,deadline,slot==19 || minimum>1);
                if (crew.next<crew.roster.size()) break;
                crew=null;
            }
            if (++completed>=minimum && System.nanoTime()-deadline>=0) break;
        }
        int required=TickBudget.minimum(routes,slot);
        while (routes>0) {
            routes--;
            cursor=(cursor+1)%s.towns.size();
            var town=s.towns.get(cursor);
            if (town.cargo!=null && town.courier!=null)
                travel(level,data,town,town.courier,town.cargo.destination(),town.departure,town.cargo.arrival());
            var trip=town.expedition;
            if (trip!=null) for (var id : trip.party())
                travel(level,data,town,id,trip.destination(),trip.departure(),trip.arrival());
            if (--required<=0 && System.nanoTime()-deadline>=0) break;
        }
    }

    private boolean inRange(ServerLevel level,Simulation.Town town) {
        for (var p:level.players())
            if (!p.isSpectator() && Math.hypot(p.getX()-town.x,p.getZ()-town.z)<=64) return true;
        return false;
    }

    private Crew prepare(ServerLevel level,WorldData data,Simulation.Town town) {
        if (town.site!=null) Construction.inspect(level,town.site);
        var home=ground(level,town.x,town.z);
        if (home==null) return null;
        if (town.y==Integer.MIN_VALUE) town.y=home.getY();
        var district=town.district;
        survey(level,data.sim,town);
        if (district.planned!=data.sim.clock.day()) {
            district.plan(town,data.sim.clock.season(),data.sim.towns.size()>1);
            if (!district.surveyed.isEmpty() || district.starts>0) district.planned=data.sim.clock.day();
        }
        var work=new Crew(town,home,select(level,town));
        for (var resident:List.copyOf(bodies.values()))
            if (resident.town==town && !town.away(resident.citizen) && !work.roster.contains(resident.citizen))
                retire(resident.citizen.id);
        return work;
    }

    private void visit(ServerLevel level,WorldData data,Crew batch,long deadline,boolean flush) {
        var town=batch.town;
        var district=town.district;
        var site=batch.site;
        var home=batch.home;
        boolean shift=Math.floorMod(level.getOverworldClockTime(),24000)<12000;
        int first=batch.next;
        while (batch.next<batch.roster.size()) {
            if (!flush && batch.next>first && System.nanoTime()-deadline>=0) return;
            int i=batch.next++;
            var person=batch.roster.get(i);
            if (town.away(person) || !town.people.contains(person)) continue;
            var start=ground(level,town.x+(i%2==0?-2:2),town.z+(i<2?-2:2));
            if (start==null || Math.abs(start.getY()-home.getY())>4) continue;
            var r=realize(level,data,town,person,start);
            if (r==null) continue;
            r.profession(level);
            BlockPos work=site!=null && (site.running() || site.finished()) ? Construction.center(site):home;
            if (!shift || !person.adult()) {
                BlockPos bed=start;
                if (person.home!=null) for (var homeSite:district.buildings)
                    if (homeSite.functional() && homeSite.address()==person.home) bed=Construction.center(homeSite);
                r.walk(bed);
                continue;
            }
            if (site!=null && site.running()) {
                // Keep the scaffold and center clear while the frame goes up.
                r.walk(work.offset(i%2==0?2:-2,0,i<2?-1:1));
            } else {
                BlockPos job=home.offset(i%2==0?2:-2,0,i<2?1:-1);
                for (var b:district.buildings)
                    if (b.operating && person.id.equals(b.worker)) job=Construction.center(b);
                r.walk(job);
            }
            if (!r.blockPosition().closerThan(work,4)) continue;
            if (site!=null && site.running()) {
                if (!batch.built && (site.kind!=null || site==town.site) && Estate.clear(data.sim,site.x,site.z,site.owner) && Construction.advance(level,town,person,site)) {
                    batch.built=true;
                    r.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
            } else if (Simulation.mill(town,person,data.sim.clock.day())) {
                r.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                level.sendParticles(ParticleTypes.COMPOSTER,r.getX(),r.getY()+1,r.getZ(),5,.2,.2,.2,0);
            }
        }
    }

    void travel(ServerLevel level,WorldData data,Simulation.Town town,UUID id,int destination,long departure,long arrival) {
        var dest=data.sim.towns.get(destination);
        double fraction=Math.clamp((data.sim.clock.ticks()/(double)Calendar.DAY-departure)/
            Math.max(1,arrival-departure),0,1);
        int x=(int)Math.round(town.x+(dest.x-town.x)*fraction);
        int z=(int)Math.round(town.z+(dest.z-town.z)*fraction);
        if (!nearby(level,x,z)) { retire(id); return; }
        var pos=ground(level,x,z);
        if (pos==null) return;
        var driver=town.people.stream().filter(c -> c.id.equals(id)).findFirst().orElse(null);
        if (driver==null) return;
        var r=realize(level,data,town,driver,pos);
        if (r!=null) {
            r.profession(level);
            r.walk(pos);
            accompany(level,data,r);
        }
    }
}
