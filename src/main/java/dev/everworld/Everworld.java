package dev.everworld;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import static net.minecraft.commands.Commands.*;

public class Everworld implements ModInitializer {
    static final Map<String,Item> coins = new LinkedHashMap<>();
    static final Map<String,Integer> values = Map.of("copper",1,"silver",100,"gold",10000);

    public void onInitialize() {
        for (String name : values.keySet()) {
            var id = Identifier.fromNamespaceAndPath("everworld",name+"_coin");
            coins.put(name,Registry.register(BuiltInRegistries.ITEM,id,
                new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id)))));
        }
        Community.register();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            long start=System.nanoTime();
            Resident.warmBehaviors();
            if (observer!=null) System.out.println("EWWARM nanos="+(System.nanoTime()-start));
        });
        PayloadTypeRegistry.clientboundPlay().register(Report.TYPE, Report.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(Everworld::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher,access,environment) -> {
            var root = literal("everworld");
            for (String action : List.of("claim","list","lease","zone","rent","delegate","join","fine","shares","manage","fund","invest","borrow","repay","extend","plan","build","pause","resume","cancel","sell","buy","deposit","withdraw","coat","found","redeem","bakery","business","post","deliver","collect",
                                          "copper","silver","gold","journal"))
                root.then(literal(action).executes(c -> act(c.getSource().getServer(),
                    c.getSource().getPlayerOrException(),action)));
            var admin = literal("admin").requires(Commands.hasPermission(Commands.LEVEL_ADMINS));
            for (String op : List.of("pause","resume","step","status","audit"))
                admin.then(literal(op).executes(c -> {
                    var data = WorldData.get(c.getSource().getServer().overworld());
                    if (data.locked()) {
                        c.getSource().sendFailure(Component.translatable("ew.locked"));
                        return 0;
                    }
                    var s = data.sim;
                    switch (op) {
                        case "pause" -> s.paused=true;
                        case "resume" -> s.paused=false;
                        case "step" -> {
                            if (!s.paused) return 0;
                            s.clock=s.clock.advance(Calendar.DAY);
                            data.remaining += s.towns.size() - s.process(Long.MAX_VALUE);
                        }
                    }
                    data.setDirty();
                    c.getSource().sendSuccess(() -> Component.translatable("ew.status",s.clock.day(),
                        s.towns.size(),s.issued,s.audit(),data.nanos,Boolean.toString(s.paused)),false);
                    return 1;
                }));
            admin.then(literal("length").then(argument("days",IntegerArgumentType.integer(1,365))
                .executes(c -> {
                    var data = WorldData.get(c.getSource().getServer().overworld());
                    if (data.locked()) {
                        c.getSource().sendFailure(Component.translatable("ew.locked"));
                        return 0;
                    }
                    data.sim.clock = new Calendar(data.sim.clock.ticks(),IntegerArgumentType.getInteger(c,"days"));
                    data.setDirty();
                    return 1;
                })));
            dispatcher.register(root.then(admin));
        });
    }

    // Optional test observer. No history or logging on production servers.
    interface TickObserver {
        void sample(long total,long regional,long active,long reports,long remaining);
    }
    static volatile TickObserver observer;

    static void tick(MinecraftServer server) {
        long began=System.nanoTime();
        var level = server.overworld();
        var data = WorldData.get(level);
        if (data.locked()) return;
        var s = data.sim;
        long now = level.getOverworldClockTime();
        long delta = now-data.lastTime;
        var players=server.getPlayerList();
        boolean active = !players.getPlayers().isEmpty();
        var history=server.getTickTimesNanos();
        int tick=server.getTickCount();
        data.budget.begin(history[Math.floorMod(tick-1,history.length)],data.nanos);
        if (active && !s.paused) {
            long elapsed = data.lastTime < 0 || delta < 1 ? 1 : Math.min(Calendar.DAY,delta);
            long previous = s.clock.day();
            s.clock = s.clock.advance(elapsed);
            if (previous != s.clock.day()) data.remaining += s.towns.size();
            if (data.remaining > 0)
                data.remaining -= s.process(data.budget.regional());
            data.setDirty();
        }
        data.lastTime = active ? now : -1;
        int slot=Math.floorMod(tick,20);
        long regional=System.nanoTime();
        if (slot!=0 && !data.active.pending() && data.reports.isEmpty()) {
            data.nanos=regional-began;
            var probe=observer;
            if (probe!=null) probe.sample(data.nanos,data.nanos,0,0,data.remaining);
            return;
        }
        long deadline=began+data.budget.total();
        if (slot==0) {
            data.requests.clear();
            for (var player:players.getPlayers()) data.reports.addLast(player.getUUID());
        }
        data.active.update(level,data,slot,deadline);
        long afterActive=System.nanoTime();
        int required=TickBudget.minimum(data.reports.size(),slot);
        while (!data.reports.isEmpty() && (required-- > 0 || System.nanoTime()-deadline<0)) {
            var player=players.getPlayer(data.reports.removeFirst());
            if (player==null) continue;
            var pos = player.blockPosition();
            if (!s.paused && player.level()==level && s.local(pos.getX(),pos.getZ())==null &&
                    (s.towns.isEmpty() || Math.floorMod(new SplittableRandom(level.getSeed() ^
                    Simulation.region(pos.getX(),pos.getZ())).nextInt(),3)==0))
                s.discover(pos.getX(),pos.getZ(),level.getSeed(),null);
            report(player,s,!s.paused);
        }
        long end=System.nanoTime();
        data.nanos=end-began;
        var probe=observer;
        if (probe!=null) probe.sample(data.nanos,regional-began,afterActive-regional,end-afterActive,data.remaining);
    }

    static void report(ServerPlayer p, Simulation s, boolean update) {
        var level = p.level();
        var pos = p.blockPosition();
        var a = s.accounts.computeIfAbsent(p.getUUID(),id -> new Simulation.Account());
        long time = Math.floorMod(level.getOverworldClockTime(),24000);
        double ambient = s.clock.temperature(level.getBiome(pos).value().getBaseTemperature(),
            pos.getY(),time,level.isRainingAt(pos));
        ambient+=Climate.front(s.clock.ticks(),pos.getX(),pos.getZ());
        if (update) Atmosphere.update(p,s,a,ambient);
        var t = level == level.getServer().overworld() ? s.local(pos.getX(),pos.getZ()) : null;
        String leader = t==null?"":t.people.stream().filter(n -> n.id.equals(t.leader))
            .map(n -> n.name).findFirst().orElse("");
        String news = "quiet";
        if (t!=null) {
            for (var e : s.history.reversed()) if (s.towns.get(e.town())==t) {
                news=e.kind();
                break;
            }
        }
        var loan=Credit.find(s,a);
        int present=0;
        if (t!=null) for (var body : WorldData.get(level).active.bodies.values())
            if (body.town==t && body.isAlive() && body.closerThan(p,64)) present++;
        if (ServerPlayNetworking.canSend(p,Report.TYPE))
            ServerPlayNetworking.send(p,new Report(s.clock.season().ordinal(),s.clock.date(),
                (int)(time/1000+6)%24,(int)Math.round(ambient),(int)Math.round(a.warmth),a.coat,
                a.wallet,a.bank,t==null?-1:t.people.size(),t==null?0:t.grain,t==null?0:t.bread,
                t==null?0:t.price(s.clock),leader,a.sales,news,a.reputation,t==null || t.order==null ? "none" :
                t.order.status.name().toLowerCase(Locale.ROOT),t==null?0:t.x,t==null?0:t.z,present,
                t==null || t.cargo==null?0:t.cargo.bread(),
                t==null || t.site==null?"absent":t.site.phase.name().toLowerCase(Locale.ROOT),
                t==null || t.site==null?0:t.site.placed,(int)(100*a.wetness),t!=null && p.getUUID().equals(t.owner),
                loan==null?0:loan.balance,loan==null?0:loan.due-s.clock.day(),
                DistrictView.capture(s,t,p.getUUID(),pos.getX(),pos.getZ())));
    }

    static int act(MinecraftServer server, ServerPlayer p, String action) {
        var data = WorldData.get(server.overworld());
        if (data.locked()) {
            p.sendSystemMessage(Component.translatable("ew.locked"));
            return 0;
        }
        if (p.level()!=server.overworld() || p.isSpectator() || !p.isAlive() ||
            data.requests.merge(p.getUUID(),1,Integer::sum)>8) return 0;
        var s = data.sim;
        var pos = p.blockPosition();
        var t = s.local(pos.getX(),pos.getZ());
        if (t!=null && t.y==Integer.MIN_VALUE && t.owner!=null && t.owner.equals(p.getUUID()) && t.x==pos.getX() && t.z==pos.getZ()) t.y=pos.getY();
        var a = s.accounts.computeIfAbsent(p.getUUID(),id -> new Simulation.Account());
        boolean ok = !s.paused && (!p.isCreative() || action.equals("journal") || action.equals("business"))
            && execute(s,t,p,a,action);
        if (!ok) p.sendSystemMessage(Component.translatable("ew.denied"));
        data.setDirty();
        report(p,s,false);
        return ok?1:0;
    }

    static boolean execute(Simulation s, Simulation.Town t, ServerPlayer p, Simulation.Account a, String action) {
        var inv = p.getInventory();
        var hand = p.getMainHandItem();
        int slot = inv.getFreeSlot();
        switch (action) {
            case "claim","list","lease","zone","rent" -> {
                return Estate.transact(s,p.getUUID(),p.getBlockX(),p.getBlockZ(),action);
            }
            case "delegate" -> {
                if (t==null || !p.getUUID().equals(t.owner)) return false;
                t.district.delegated=!t.district.delegated;
                return true;
            }
            case "shares","manage","fund","invest" -> {
                return t!=null && t.bakery!=null && t.bakery.manage(p.getUUID(),a,action);
            }
            case "join" -> {
                if (t==null || t.people.isEmpty() || a.reputation<1 || !a.fines.isEmpty()) return false;
                a.citizenship=Simulation.region(t.x,t.z);
                return true;
            }
            case "fine" -> { return Justice.settle(a,t); }
            case "borrow" -> { return Credit.borrow(s,t,p.getUUID()); }
            case "repay","extend" -> {
                var loan=Credit.find(s,a);
                return loan!=null && loan.service(s,p.getUUID(),action.equals("extend"));
            }
            case "plan","build","pause","resume","cancel" -> { return Construction.command(p,t,action); }
            case "post" -> { return Order.post(s,t,p.getUUID()); }
            case "deliver" -> {
                if (t==null || t.order==null || !ItemStack.isSameItemSameComponents(hand,new ItemStack(Items.WHEAT)) || hand.getCount()<Order.QUANTITY ||
                    !t.order.deliver(s,t,p.getUUID())) return false;
                hand.shrink(Order.QUANTITY);
                return true;
            }
            case "collect" -> {
                if (t==null || t.order==null || slot<0 || !t.order.collect(p.getUUID())) return false;
                inv.setItem(slot,new ItemStack(Items.WHEAT,Order.QUANTITY));
                return true;
            }
            case "bakery" -> {
                if (t==null || t.bakery!=null || t.people.isEmpty() || a.wallet<20 || !hand.is(Items.FURNACE)) return false;
                hand.shrink(1);
                a.wallet-=20;
                t.bakery=new Bakery(p.getUUID());
                return true;
            }
            case "business" -> {
                if (t==null || t.bakery==null || !p.getUUID().equals(t.bakery.owner)) return false;
                var b=t.bakery;
                p.sendSystemMessage(Component.translatable("ew.business",b.cash,b.grain,b.bread));
                return true;
            }
            case "found" -> {
                if (t!=null || !hand.is(Items.OAK_LOG) || hand.getCount()<16) return false;
                var pos = p.blockPosition();
                if (s.discover(pos.getX(),pos.getZ(),p.level().getSeed(),p.getUUID())==null) return false;
                hand.shrink(16);
                return true;
            }
            case "coat" -> {
                if (a.coat) {
                    if (slot<0) return false;
                    inv.setItem(slot,new ItemStack(Items.WHITE_WOOL));
                } else {
                    if (!ItemStack.isSameItemSameComponents(hand,new ItemStack(Items.WHITE_WOOL))) return false;
                    hand.shrink(1);
                }
                a.coat=!a.coat;
                return true;
            }
            case "sell" -> {
                if (!hand.is(Items.WHEAT) || !s.transact(a,t,Simulation.Action.SELL)) return false;
                hand.shrink(1);
                return true;
            }
            case "buy" -> {
                if (slot<0 || !s.transact(a,t,Simulation.Action.BUY)) return false;
                inv.setItem(slot,new ItemStack(Items.BREAD));
                return true;
            }
            case "deposit" -> { return s.transact(a,t,Simulation.Action.DEPOSIT); }
            case "withdraw" -> { return s.transact(a,t,Simulation.Action.WITHDRAW); }
            case "journal" -> {
                p.sendSystemMessage(Component.translatable("ew.money",a.wallet,a.bank,a.sales));
                return true;
            }
        }
        if (t==null || t.people.isEmpty() || p.isCreative()) return false;
        if (action.equals("redeem")) {
            for (var entry : coins.entrySet()) if (hand.is(entry.getValue())) {
                int value = values.get(entry.getKey());
                if (s.circulating<value) return false;
                hand.shrink(1);
                s.circulating-=value;
                a.wallet+=value;
                return true;
            }
            return false;
        }
        int value = values.get(action);
        if (slot<0 || a.wallet<value) return false;
        inv.setItem(slot,new ItemStack(coins.get(action)));
        a.wallet-=value;
        s.circulating+=value;
        return true;
    }
}
