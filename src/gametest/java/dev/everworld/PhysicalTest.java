package dev.everworld;

import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.NbtOps;

public class PhysicalTest {
    @GameTest
    public void transition(GameTestHelper h) {
        var data=new WorldData();
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        var town=data.sim.discover(pos.getX(),pos.getZ(),17,null);
        var p=town.people.getFirst();
        var r=data.active.realize(level,data,town,p,pos);
        if (r==null || !r.getUUID().equals(p.id) || r.shouldBeSaved() || r.canBreed() ||
            data.active.realize(level,data,town,p,pos)!=r || !Community.meet(data.sim,r).id().equals(p.id))
            throw new AssertionError("Duplicate body or identity");
        int grain=town.grain;
        if (!Simulation.mill(town,p,0)) throw new AssertionError("Work refused");
        data.active.retire(p.id);
        var nbt=WorldData.CODEC.encodeStart(NbtOps.INSTANCE,data).getOrThrow();
        var next=WorldData.CODEC.parse(NbtOps.INSTANCE,nbt).getOrThrow();
        var loaded=next.sim.towns.getFirst();
        var worker=loaded.people.getFirst();
        h.runAfterDelay(2,()->{
            var back=next.active.realize(level,next,loaded,worker,pos);
            if (back==null || !back.getUUID().equals(p.id) || worker.savings!=1 ||
                loaded.grain!=grain-3 || next.sim.audit()!=0 || Simulation.mill(loaded,worker,0))
                throw new AssertionError("Identity or payroll lost");
            back.kill(level);
            if (loaded.people.contains(worker) || next.sim.audit()!=0)
                throw new AssertionError("Death or inheritance failed");
            h.succeed();
        });
    }

    @GameTest
    public void caravan(GameTestHelper h) {
        var data=new WorldData();
        var s=data.sim;
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        var t=s.discover(pos.getX(),pos.getZ(),11,null);
        var dest=s.discover(pos.getX()+512,pos.getZ(),11,null);
        t.bread=500;
        dest.bread=0;
        s.clock=s.clock.advance(24000);
        s.process(Long.MAX_VALUE);
        if (t.cargo==null || t.pack==null) throw new AssertionError("No cargo");
        var driver=t.people.stream().filter(p -> p.id.equals(t.courier)).findFirst().orElseThrow();
        var rider=data.active.realize(level,data,t,driver,pos);
        var llama=new PackAnimal(level,data,t);
        llama.snapTo(pos.getX()+2.5,pos.getY(),pos.getZ()+.5);
        if (rider==null || !level.addFreshEntity(llama) || llama.shouldBeSaved())
            throw new AssertionError("Caravan spawn");
        long due=t.cargo.arrival();
        llama.kill(level);
        if (t.pack!=null || t.cargo.bread()!=8 || t.cargo.arrival()!=due+2)
            throw new AssertionError("Pack loss duplicated freight or ignored delay");
        data.active.retire(driver.id);
        var loaded=WorldData.decode(String.join("",data.pages())).sim;
        if (loaded.towns.getFirst().cargo.arrival()!=due+2 || loaded.audit()!=0)
            throw new AssertionError("Freight reload");
        h.succeed();
    }

    @GameTest
    public void protection(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(3,2,3));
        for(int i=-2;i<=2;i++) for(int j=-2;j<=2;j++)
            level.setBlockAndUpdate(pos.offset(i,-1,j),Blocks.DIRT.defaultBlockState());
        var s=new Simulation();
        var t=s.discover(pos.getX(),pos.getZ(),42,UUID.randomUUID());
        t.y=pos.getY();
        var site=new Worksite(t.owner,t.x,t.y,t.z);
        t.site=site;
        site.phase=Worksite.Phase.SUPPLIED;
        site.reserved=Worksite.COUNT;
        t.treasury-=Worksite.COUNT;
        var worker=t.people.getFirst();
        if (!Construction.advance(level,t,worker)) throw new AssertionError("First block not placed");
        var obstacle=Construction.target(site,4);
        level.setBlockAndUpdate(obstacle,Blocks.CHEST.defaultBlockState());
        if (Construction.advance(level,t,worker) || site.placed!=1 || worker.savings!=1 ||
            !level.getBlockState(obstacle).is(Blocks.CHEST)) throw new AssertionError("Chest not protected");
        level.setBlockAndUpdate(obstacle,Blocks.AIR.defaultBlockState());
        for(int i=1;i<Worksite.COUNT;i++)
            if(!Construction.advance(level,t,worker)) throw new AssertionError("Blocked at "+i);
        if(!site.finished() || !level.getBlockState(pos).is(Blocks.CRAFTING_TABLE) ||
            Construction.advance(level,t,worker) || worker.savings!=18 || s.audit()!=0)
            throw new AssertionError("Invalid project settlement");
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        Construction.inspect(level,site);
        if (!site.damaged || site.operating) throw new AssertionError("Missing workplace still operating");
        level.setBlockAndUpdate(pos,Blocks.CRAFTING_TABLE.defaultBlockState());
        Construction.inspect(level,site);
        if (site.damaged) throw new AssertionError("Repair not recognized");
        h.succeed();
    }
}
