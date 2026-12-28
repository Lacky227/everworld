package dev.everworld;

import java.nio.file.Files;
import java.io.IOException;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.util.datafix.DataFixers;

public class DiskTest {
    @GameTest
    public void reopen(GameTestHelper helper) throws IOException {
        var path=Files.createTempDirectory(java.nio.file.Path.of("."),"ew-test-");
        var registries=helper.getLevel().registryAccess();
        UUID id=UUID.randomUUID();
        try(var storage=new SavedDataStorage(path,DataFixers.getDataFixer(),registries)) {
            var data=storage.computeIfAbsent(WorldData.TYPE);
            for(int i=0;i<40;i++) data.sim.discover(512*i,-3,43,null);
            data.sim.accounts.put(id,new Simulation.Account());
            var t=data.sim.towns.getFirst();
            t.y=64;
            t.fertility=-1;
            t.district.surveyed.add(new District.Plot(t.x+6,t.y,t.z));
            if (!t.district.plan(t,data.sim.clock.season(),false)) throw new AssertionError("Missing reservation");
            District.labor(t.district.pending(),t.people.getFirst());
            data.sim.transact(data.sim.accounts.get(id),data.sim.at(0,-3),Simulation.Action.SELL);
            data.sim.clock=data.sim.clock.advance(24000);
            data.setDirty();
            storage.saveAndJoin();
        }
        try(var storage=new SavedDataStorage(path,DataFixers.getDataFixer(),registries)) {
            var s=storage.get(WorldData.TYPE).sim;
            var site=s.towns.getFirst().district.pending();
            if (site==null || site.reserved!=17 || site.paid!=1 || site.placed!=0 ||
                !site.worker.equals(s.towns.getFirst().people.getFirst().id) ||
                !s.towns.getFirst().district.balanced()) throw new AssertionError("Lost municipal wages");
            if (s.clock.day()!=1 || s.accounts.get(id).wallet!=2 || s.audit()!=0 || s.towns.size()!=40)
                throw new AssertionError("Native data loss");
        }
        helper.succeed();
    }
}
