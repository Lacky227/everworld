package dev.everworld;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;

public class SaveTest {
    @GameTest
    public void corruptLedger(GameTestHelper helper) {
        var data=new WorldData();
        data.sim.discover(0,0,42,null).treasury++;
        var pages=data.pages();
        var rejected=WorldData.restore(pages);
        if (!rejected.locked() || !rejected.sim.paused || !pages.equals(rejected.pages()))
            throw new AssertionError("Rejected data overwritten");
        helper.succeed();
    }

    @GameTest
    public void save(GameTestHelper helper) {
        var data = new WorldData();
        var town = data.sim.discover(0,0,42,null);
        data.setDirty();
        String legacy=String.join("",data.pages()).replace("\"version\":4","\"version\":1");
        if (WorldData.decode(legacy).sim.at(0,0).order!=null) throw new AssertionError("Migration");
        var older=com.google.gson.JsonParser.parseString(String.join("",data.pages())).getAsJsonObject();
        older.addProperty("version",3);
        var state=older.getAsJsonObject("simulation");
        for (String key:java.util.List.of("land","foodIn","foodUsed")) state.remove(key);
        var settlement=state.getAsJsonArray("towns").get(0).getAsJsonObject();
        settlement.remove("district");
        settlement.remove("council");
        var migrated=WorldData.decode(older.toString()).sim;
        if (!migrated.land.isEmpty() || migrated.foodIn!=migrated.foodStock() ||
            !migrated.towns.getFirst().district.balanced() || migrated.audit()!=0)
            throw new AssertionError("Missing schema 3 defaults");
        if (!Order.post(data.sim,town,null)) throw new AssertionError("Town order");
        var nbt = WorldData.CODEC.encodeStart(NbtOps.INSTANCE,data).getOrThrow();
        var loaded = WorldData.CODEC.parse(NbtOps.INSTANCE,nbt).getOrThrow();
        if (!loaded.sim.at(0,0).leader.equals(town.leader) || loaded.sim.audit()!=0 || loaded.sim.at(0,0).order.escrow()!=20)
            throw new AssertionError("Save round trip failed");
        helper.succeed();
    }
}
