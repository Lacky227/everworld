package dev.everworld;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.nbt.NbtOps;

public class TradeTest {
    @GameTest
    public void exchange(GameTestHelper helper) {
        var p=helper.makeMockServerPlayerInLevel();
        var s=new Simulation();
        var t=s.discover(0,0,3,null);
        var a=new Simulation.Account();
        s.accounts.put(p.getUUID(),a);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WHEAT,12));
        for (int i=0;i<12;i++) if(!Everworld.execute(s,t,p,a,"sell")) throw new AssertionError("Sale");
        if(a.wallet!=24 || !p.getMainHandItem().isEmpty() || Everworld.execute(s,t,p,a,"sell"))
            throw new AssertionError("Invalid wheat transfer");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FURNACE));
        if(!Everworld.execute(s,t,p,a,"bakery")) throw new AssertionError("Bakery");
        s.clock=s.clock.advance(24000);
        s.process(Long.MAX_VALUE);
        if(t.bakery.worker==null || a.wallet!=5 || s.audit()!=0) throw new AssertionError("Payroll");
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(Items.IRON_CHESTPLATE));
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WHITE_WOOL));
        if(!Everworld.execute(s,t,p,a,"coat") || !a.coat || !p.getMainHandItem().isEmpty())
            throw new AssertionError("Clothing");
        if(!p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE))
            throw new AssertionError("Coat replaced armor");
        t.owner=java.util.UUID.randomUUID();
        if(Construction.command(p,t,"plan") || t.site!=null) throw new AssertionError("Unauthorized plan");
        helper.succeed();
    }

    @GameTest
    public void resident(GameTestHelper helper) {
        var v=helper.spawn(EntityType.VILLAGER,1,1,1);
        var data=new WorldData();
        var first=Community.meet(data.sim,v);
        var nbt=WorldData.CODEC.encodeStart(NbtOps.INSTANCE,data).getOrThrow();
        var second=WorldData.CODEC.parse(NbtOps.INSTANCE,nbt).getOrThrow();
        if(!first.equals(Community.meet(second.sim,v)) || second.sim.contacts.size()!=1)
            throw new AssertionError("Contact duplicated");
        helper.succeed();
    }
}
