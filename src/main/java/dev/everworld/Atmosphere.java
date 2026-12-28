package dev.everworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class Atmosphere {
    static double heat(ServerLevel level,BlockPos pos) {
        double strongest=0;
        for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) for (int y=-1;y<=1;y++) {
            var sample=pos.offset(x,y,z);
            if (!level.hasChunkAt(sample)) continue;
            var state=level.getBlockState(sample);
            if (CampfireBlock.isLitCampfire(state) || state.is(Blocks.FIRE) ||
                (state.getBlock() instanceof AbstractFurnaceBlock && state.getValue(BlockStateProperties.LIT)))
                strongest=Math.max(strongest,12-2*Math.sqrt(x*x+y*y+z*z));
        }
        return strongest;
    }

    static void update(ServerPlayer p,Simulation s,Simulation.Account a,double ambient) {
        var pos=p.blockPosition();
        var level=p.level();
        boolean sheltered=!level.canSeeSky(pos);
        new Climate(ambient,heat(level,pos),sheltered,p.isInWaterOrRain()).apply(a);
        if (level!=level.getServer().overworld() || sheltered) return;
        if (s.clock.season()==Calendar.Season.WINTER && ambient<4)
            level.sendParticles(ParticleTypes.SNOWFLAKE,p.getX(),p.getY()+4,p.getZ(),12,3,.5,3,.01);
        if (s.clock.season()==Calendar.Season.AUTUMN) {
            int offset=(int)(s.clock.ticks()/20%81);
            var tree=pos.offset(offset%9-4,0,offset/9-4);
            if (!level.hasChunkAt(tree)) return;
            for (int y=2;y<=8;y++) if (level.getBlockState(tree.above(y)).getBlock() instanceof LeavesBlock) {
                level.sendParticles(ParticleTypes.PALE_OAK_LEAVES,tree.getX()+.5,tree.getY()+y-.2,
                    tree.getZ()+.5,3,.5,.1,.5,0);
                break;
            }
        }
    }
}
