package dev.everworld;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.npc.villager.Villager;
import java.util.*;

final class Community {
    static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(Community::load);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server,manager,success) -> {
            if (success) load(server);
        });
        UseEntityCallback.EVENT.register((player,level,hand,entity,hit) -> {
            if (hand!=InteractionHand.MAIN_HAND || !player.isShiftKeyDown() ||
                !player.getMainHandItem().isEmpty() || !(entity instanceof Villager villager) ||
                player.isSpectator()) return InteractionResult.PASS;
            if (player instanceof ServerPlayer p && p.level()==p.level().getServer().overworld()) {
                var data=WorldData.get(p.level());
                if (data.sim.paused || data.requests.merge(p.getUUID(),1,Integer::sum)>8)
                    return InteractionResult.PASS;
                var contact=meet(data.sim,villager);
                if (contact!=null) {
                    var index=data.sim.regions.get(contact.home());
                    var town=index==null?null:data.sim.towns.get(index);
                    String key=town==null?"wild":town.bread<town.people.size()*4?"hungry":"stocked";
                    p.sendSystemMessage(Component.literal(contact.name()+" · ").append(Component.translatable("ew."+key)));
                    data.setDirty();
                }
            }
            return InteractionResult.PASS;
        });
    }

    static Simulation.Contact meet(Simulation sim,Villager villager) {
        UUID entity=villager.getUUID();
        if (villager instanceof Resident r)
            return new Simulation.Contact(entity,r.citizen.name,Simulation.region(r.town.x,r.town.z));
        var known=sim.contacts.get(entity);
        if (known!=null || sim.contacts.size()>=8192) return known;
        var pos=villager.blockPosition();
        var names=sim.rules.names();
        var contact=new Simulation.Contact(UUID.randomUUID(),
            names.get(Math.floorMod(entity.hashCode(),names.size())),Simulation.region(pos.getX(),pos.getZ()));
        sim.contacts.put(entity,contact);
        return contact;
    }

    static void load(MinecraftServer server) {
        var id=Identifier.fromNamespaceAndPath("everworld","simulation.json");
        try(var reader=server.getResourceManager().openAsReader(id)) {
            var rules=Objects.requireNonNull(new Gson().fromJson(reader,Rules.class));
            WorldData.get(server.overworld()).sim.rules=rules;
        } catch(Exception ex) {
            System.getLogger("everworld").log(System.Logger.Level.ERROR,"Invalid "+id+"; retaining previous rules",ex);
        }
    }
}
