package dev.everworld;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.npc.villager.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// Vanilla client type and Brain. The overworld record is the sole save owner.
final class Resident extends Villager {
    final Simulation.Citizen citizen;
    final Simulation.Town town;
    final WorldData data;

    // First use links hundreds of vanilla behavior factories. Do this during loading.
    // Never cache their stateful controls or share them between actual villagers.
    static void warmBehaviors() {
        var profession=Villager.createDefaultVillagerData().profession();
        float speed=Villager.SPEED_MODIFIER;
        VillagerGoalPackages.getWorkPackage(profession,speed);
        VillagerGoalPackages.getCorePackage(profession,speed);
        VillagerGoalPackages.getMeetPackage(speed);
        VillagerGoalPackages.getRestPackage(speed);
        VillagerGoalPackages.getIdlePackage(speed);
        VillagerGoalPackages.getPanicPackage(speed);
        VillagerGoalPackages.getPreRaidPackage(speed);
        VillagerGoalPackages.getRaidPackage(speed);
        VillagerGoalPackages.getHidePackage(speed);
    }

    Resident(ServerLevel level,WorldData data,Simulation.Town town,Simulation.Citizen citizen) {
        super(EntityType.VILLAGER,level);
        this.data=data;
        this.town=town;
        this.citizen=citizen;
        setUUID(citizen.id);
        setCustomName(Component.literal(citizen.name));
        setHealth(citizen.health);
        setCanPickUpLoot(false);
        setPersistenceRequired();
        setAge(citizen.days<16*480?-24000:0);
        setVillagerXp(1);
        profession(level);
    }

    void profession(ServerLevel level) {
        var role=town.away(citizen)?VillagerProfession.CARTOGRAPHER:
            ((town.site!=null && town.site.running()) || town.district.pending()!=null)?VillagerProfession.MASON:VillagerProfession.BUTCHER;
        if (!getVillagerData().profession().is(role))
            setVillagerData(getVillagerData().withProfession(level.registryAccess(),role));
    }

    void walk(BlockPos target) {
        if (!isSleeping() && !blockPosition().closerThan(target,1.8))
            getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(target,.55f,1));
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean canBreed() { return false; }
    @Override public boolean canUsePortal(boolean passengers) { return false; }
    @Override public boolean wantsToPickUp(ServerLevel level,ItemStack stack) { return false; }
    @Override public void thunderHit(ServerLevel level,LightningBolt bolt) {}
    @Override public void tick() {
        super.tick();
        if (isAlive() && citizen.health!=getHealth()) {
            citizen.health=getHealth();
            data.setDirty();
        }
    }
    @Override public void die(DamageSource source) {
        Justice.report(this,source);
        Simulation.lose(town,citizen);
        data.setDirty();
        super.die(source);
    }
    @Override public InteractionResult mobInteract(Player player,InteractionHand hand) {
        if (hand==InteractionHand.MAIN_HAND && !player.isShiftKeyDown())
            player.sendSystemMessage(Component.translatable("ew.resident",citizen.name,
                town.people.stream().filter(p -> p.household.equals(citizen.household)).count(),
                citizen.skill,Component.translatable(town.away(citizen)?"ew.driver":
                    ((town.site!=null && town.site.running()) || town.district.pending()!=null)?"ew.builder":"ew.miller")));
        return InteractionResult.SUCCESS;
    }
}
