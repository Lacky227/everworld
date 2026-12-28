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

    void update(ServerLevel level,WorldData data) {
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
        if (s.paused || level.players().isEmpty()) return;
        var visited=new HashSet<Simulation.Town>();
        for (var p : level.players()) {
            if (p.isSpectator()) continue;
            var pos=p.blockPosition();
            for (int x=-512;x<=512;x+=512) for (int z=-512;z<=512;z+=512) {
                var town=s.at(pos.getX()+x,pos.getZ()+z);
                if (town==null || Math.hypot(p.getX()-town.x,p.getZ()-town.z)>64 || !visited.add(town)) continue;
                visit(level,data,town);
            }
        }
        for (int i=0;i<Math.min(128,s.towns.size());i++) {
            cursor=(cursor+1)%s.towns.size();
            var town=s.towns.get(cursor);
            if (town.cargo!=null && town.courier!=null)
                travel(level,data,town,town.courier,town.cargo.destination(),town.departure,town.cargo.arrival());
            var trip=town.expedition;
            if (trip!=null) for (var id : trip.party())
                travel(level,data,town,id,trip.destination(),trip.departure(),trip.arrival());
        }
    }

    void visit(ServerLevel level,WorldData data,Simulation.Town town) {
        if (town.site!=null) Construction.inspect(level,town.site);
        var home=ground(level,town.x,town.z);
        if (home==null) return;
        if (town.y==Integer.MIN_VALUE) town.y=home.getY();
        long time=Math.floorMod(level.getOverworldClockTime(),24000);
        boolean shift=time<12000;
        boolean built=false;
        for (int i=0;i<Math.min(4,town.people.size());i++) {
            var person=town.people.get(i);
            if (town.away(person)) continue;
            var start=ground(level,town.x+(i%2==0?-2:2),town.z+(i<2?-2:2));
            if (start==null || Math.abs(start.getY()-home.getY())>4) continue;
            var r=realize(level,data,town,person,start);
            if (r==null) continue;
            r.profession(level);
            var site=town.site;
            BlockPos work=site!=null && (site.running() || site.finished()) ? Construction.center(site):home;
            if (!shift || !person.adult()) {
                r.walk(start);
                continue;
            }
            if (site!=null && site.running()) {
                // Keep the scaffold and center clear while the frame goes up.
                r.walk(work.offset(i%2==0?2:-2,0,i<2?-1:1));
            } else r.walk(home.offset(i%2==0?2:-2,0,i<2?1:-1));
            if (!r.blockPosition().closerThan(work,4)) continue;
            if (site!=null && site.running()) {
                if (!built && Construction.advance(level,town,person)) {
                    built=true;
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
