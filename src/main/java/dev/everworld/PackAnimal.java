package dev.everworld;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.player.Player;

// The shipment owns the freight. No second copy in a vanilla chest inventory.
final class PackAnimal extends Llama {
    final Simulation.Town town;
    final WorldData data;
    PackAnimal(ServerLevel level,WorldData data,Simulation.Town town) {
        super(EntityType.LLAMA,level);
        this.town=town;
        this.data=data;
        setUUID(town.pack);
        setHealth(town.packHealth);
        setPersistenceRequired();
    }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean canUsePortal(boolean passengers) { return false; }
    @Override public boolean canMate(Animal other) { return false; }
    @Override protected boolean canAddPassenger(Entity entity) { return false; }
    @Override public InteractionResult mobInteract(Player p,InteractionHand hand) {
        if (town.cargo!=null && hand==InteractionHand.MAIN_HAND)
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("ew.freight",town.cargo.bread()));
        return InteractionResult.SUCCESS;
    }
    @Override public void tick() {
        super.tick();
        if (isAlive() && getUUID().equals(town.pack) && town.packHealth!=getHealth()) {
            town.packHealth=getHealth();
            data.setDirty();
        }
    }
    @Override public void die(DamageSource source) {
        if (getUUID().equals(town.pack)) {
            town.pack=null;
            town.packHealth=0;
            if (town.cargo!=null) {
                var c=town.cargo;
                town.cargo=new Simulation.Shipment(c.destination(),c.bread(),c.arrival()+2);
            }
            data.setDirty();
        }
        super.die(source);
    }
}
