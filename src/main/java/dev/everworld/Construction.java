package dev.everworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;

final class Construction {
    static BlockPos center(Worksite site) { return new BlockPos(site.x,site.y,site.z); }

    static BlockPos target(Worksite site,int i) {
        var o=center(site);
        if (i<8) return o.offset((i&1)==0?-1:1,i/4,(i&2)==0?-1:1);
        if (i<17) return o.offset((i-8)%3-1,2,(i-8)/3-1);
        return o;
    }

    static Block material(Worksite site,int i) {
        if (i==17 && site.kind!=null) return switch(site.kind) {
            case HOME -> Blocks.OAK_STAIRS;
            case FARM -> Blocks.COMPOSTER;
            case LOOM -> Blocks.LOOM;
            case MILL -> Blocks.CRAFTING_TABLE;
            case FORGE -> Blocks.SMITHING_TABLE;
            case INN -> Blocks.OAK_SLAB;
            case WATCH -> Blocks.OAK_FENCE;
        };
        return i<8?Blocks.OAK_LOG:i<17?Blocks.OAK_PLANKS:Blocks.CRAFTING_TABLE;
    }

    static void inspect(ServerLevel level,Worksite site) {
        if (!site.finished()) return;
        boolean intact=true;
        for (int i=0;i<Worksite.COUNT;i++) {
            var pos=target(site,i);
            if (!level.hasChunkAt(pos)) return;
            if (!level.getBlockState(pos).is(material(site,i))) intact=false;
        }
        site.damaged=!intact;
        if (!intact) site.operating=false;
    }

    // Inverse of target(). Validate the entire footprint without rebuilding up to
    // 17 BlockPos values for each of the 100 cells on every placement.
    static int stage(int x,int y,int z) {
        if (Math.abs(x)>1 || Math.abs(z)>1) return Worksite.COUNT;
        if (y==2) return 8+(z+1)*3+x+1;
        if (y<2 && x!=0 && z!=0) return y*4+(z>0?2:0)+(x>0?1:0);
        if (y==0 && x==0 && z==0) return 17;
        return Worksite.COUNT;
    }

    static boolean clear(ServerLevel level,Worksite site) {
        var o=center(site);
        for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
            var base=o.offset(x,-1,z);
            if (!level.hasChunkAt(base) || !level.isPositionEntityTicking(base) ||
                !level.getWorldBorder().isWithinBounds(base)) return false;
            var ground=level.getBlockState(base);
            if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.DIRT) && !ground.is(Blocks.PODZOL))
                return false;
            for (int y=0;y<=3;y++) {
                var pos=o.offset(x,y,z);
                var block=level.getBlockState(pos);
                int i=stage(x,y,z);
                Block expected=i<site.placed?material(site,i):Blocks.AIR;
                if (!block.is(expected) || level.getBlockEntity(pos)!=null) return false;
            }
        }
        return true;
    }

    static boolean command(ServerPlayer p, Simulation.Town t,String action) {
        if (t==null || !p.getUUID().equals(t.owner)) return false;
        var site=t.site;
        if (action.equals("plan")) {
            if (site!=null && site.phase!=Worksite.Phase.CANCELLED && site.phase!=Worksite.Phase.PLANNED) return false;
            var o=p.blockPosition().relative(p.getDirection(),4);
            var proposal=new Worksite(t.owner,o.getX(),o.getY(),o.getZ());
            if (!Estate.clear(WorldData.get(p.level()).sim,proposal.x,proposal.z,t.owner) || !t.district.available(proposal.x,proposal.z) || !proposal.valid(t) || !clear(p.level(),proposal)) return false;
            t.district.surveyed.removeIf(plot -> Math.abs(plot.x()-proposal.x)<5 && Math.abs(plot.z()-proposal.z)<5);
            t.site=proposal;
            for (int i=0;i<Worksite.COUNT;i++) {
                var block=target(proposal,i);
                p.level().sendParticles(ParticleTypes.HAPPY_VILLAGER,block.getX()+.5,block.getY()+.5,
                    block.getZ()+.5,5,.2,.2,.2,0);
            }
            return true;
        }
        if (site==null || !p.blockPosition().closerThan(center(site),10)) return false;
        if (!action.equals("build")) {
            if (!site.manage(p.getUUID(),action)) return false;
            if (site.phase==Worksite.Phase.CANCELLED) {
                t.treasury+=site.reserved;
                site.reserved=0;
            }
            return true;
        }
        var stack=p.getMainHandItem();
        if (site.phase!=Worksite.Phase.PLANNED || !clear(p.level(),site) ||
            !stack.is(Items.OAK_LOG) || stack.getCount()<12 || t.treasury<Worksite.COUNT) return false;
        site.phase=Worksite.Phase.VALIDATED;
        t.treasury-=Worksite.COUNT;
        site.reserved=Worksite.COUNT;
        site.phase=Worksite.Phase.FUNDED;
        stack.shrink(12);
        site.phase=Worksite.Phase.SUPPLIED;
        return true;
    }

    static boolean advance(ServerLevel level,Simulation.Town t,Simulation.Citizen worker) {
        return advance(level,t,worker,t.site);
    }

    static boolean advance(ServerLevel level,Simulation.Town t,Simulation.Citizen worker,Worksite site) {
        if (site==null || !site.running() || !site.valid(t) || !worker.adult() ||
            !t.people.contains(worker) || (site.kind==null && site.reserved<1) || t.away(worker)) return false;
        var pos=target(site,site.placed);
        if (!clear(level,site) || !level.getEntities(null,new AABB(pos)).isEmpty() ||
            !level.setBlockAndUpdate(pos,material(site,site.placed).defaultBlockState())) {
            site.phase=Worksite.Phase.BLOCKED;
            return false;
        }
        if (site.kind==null) {
            worker.savings++;
            site.reserved--;
        } else if (site.placed==site.paid) District.labor(site,worker);
        site.phase=++site.placed==Worksite.COUNT?Worksite.Phase.COMPLETE:Worksite.Phase.BUILDING;
        return true;
    }
}
