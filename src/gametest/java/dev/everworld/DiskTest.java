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
            data.sim.transact(data.sim.accounts.get(id),data.sim.at(0,-3),Simulation.Action.SELL);
            data.sim.clock=data.sim.clock.advance(24000);
            data.setDirty();
            storage.saveAndJoin();
        }
        try(var storage=new SavedDataStorage(path,DataFixers.getDataFixer(),registries)) {
            var s=storage.get(WorldData.TYPE).sim;
            if (s.clock.day()!=1 || s.accounts.get(id).wallet!=2 || s.audit()!=0 || s.towns.size()!=40)
                throw new AssertionError("Native data loss");
        }
        helper.succeed();
    }
}
