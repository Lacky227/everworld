package dev.everworld;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

final class Justice {
    static void report(Resident victim, DamageSource damage) {
        if (!(damage.getEntity() instanceof ServerPlayer attacker) || attacker.gameMode.isCreative() || attacker.isSpectator()) return;
        var t=victim.town;
        var s=victim.data.sim;
        for (var witness:victim.data.active.bodies.values()) {
            if (witness==victim || witness.town!=t || !witness.isAlive() || witness.isSleeping() ||
                !witness.closerThan(victim,12) || !witness.hasLineOfSight(victim) || !witness.hasLineOfSight(attacker)) continue;
            var a=s.accounts.computeIfAbsent(attacker.getUUID(),k->new Simulation.Account());
            long key=Simulation.region(t.x,t.z);
            a.fines.merge(key,10,(x,y)->Math.min(x+y,1000));
            a.reputation=Math.max(-100,a.reputation-3);
            attacker.sendSystemMessage(net.minecraft.network.chat.Component.translatable("ew.witness",witness.citizen.name));
            victim.data.setDirty();
            break;
        }
    }
    static boolean settle(Simulation.Account a,Simulation.Town t) {
        if (t==null) return false;
        long key=Simulation.region(t.x,t.z);
        int due=a.fines.getOrDefault(key,0);
        if (due<=0 || a.wallet<due) return false;
        a.wallet-=due;
        t.treasury+=due;
        a.fines.remove(key);
        return true;
    }
}
