package dev.everworld;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.TitleScreen;

public class ClientCheck implements FabricClientGameTest {
    public void runTest(ClientGameTestContext c) {
        c.waitForScreen(TitleScreen.class);
        TickProbe.install();
        autonomous(c);
        c.waitForScreen(TitleScreen.class);
        try (var world=c.worldBuilder().create()) {
            world.getClientLevel().waitForChunksDownload();
            TickProbe.phase="journal";
            checkBook(c,"single");
            var server=world.getServer();
            server.runOnServer(mc -> {
                var p=mc.getPlayerList().getPlayers().getFirst();
                var data=WorldData.get(mc.overworld());
                var t=data.sim.local(p.getBlockX(),p.getBlockZ());
                if (t==null || data.active.bodies.isEmpty()) throw new AssertionError("No residents");
                if (Construction.command(p,t,"plan")) throw new AssertionError("Unauthorized site");
                t.owner=p.getUUID();
                p.setYRot(0);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG,12));
                if (!Construction.command(p,t,"plan") || !Construction.command(p,t,"build"))
                    throw new AssertionError("Workshop not funded");
                if (!p.getMainHandItem().isEmpty() || data.sim.audit()!=0)
                    throw new AssertionError("Payment mismatch");
            });
            TickProbe.phase="workshop";
            c.waitTicks(120);
            c.takeScreenshot("building");
            c.waitTicks(520);
            c.takeScreenshot("workshop");
            server.runOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                var player=mc.getPlayerList().getPlayers().getFirst();
                if (data.sim.local(player.getBlockX(),player.getBlockZ())!=t) throw new AssertionError("Lost local access");
                if (!t.site.finished() || data.sim.audit()!=0)
                    throw new AssertionError("Workshop stopped at "+t.site.placed+" "+t.site.phase);
            });
            TickProbe.phase="reload";
            var reload=c.computeOnClient(mc -> {
                mc.getLanguageManager().setSelected("uk_ua");
                return mc.reloadResourcePacks();
            });
            c.waitFor(mc->reload.isDone() && mc.getOverlay()==null,800);
            c.getInput().pressKey(74);
            c.waitFor(mc->mc.screen!=null && mc.screen.getTitle().getString().contains("Щоденник"),100);
            c.clickScreenButton("ew.theme");
            c.takeScreenshot("uk-parchment");
            c.clickScreenButton("ew.theme");
            c.clickScreenButton("ew.work");
            c.takeScreenshot("uk-vanilla");
            c.getInput().pressKey(256);
            c.waitFor(mc->mc.screen==null,60);
        }
        if (!"1".equals(System.getenv("EVERWORLD_TEST_DEDICATED"))) return;
        c.waitForScreen(TitleScreen.class);
        try (var server=c.worldBuilder().createServer(); var link=server.connect()) {
            link.getClientLevel().waitForChunksDownload();
            checkBook(c,"dedicated");
        }
    }

    private void autonomous(ClientGameTestContext c) {
        try (var world=c.worldBuilder().create()) {
            world.getClientLevel().waitForChunksDownload();
            var server=world.getServer();
            TickProbe.phase="active";
            c.waitTicks(65);
            int initial=server.computeOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                if (t.owner!=null || t.district.buildings.isEmpty()) throw new AssertionError("No autonomous proposal");
                var b=t.district.buildings.getFirst();
                if (b.reserved+b.paid!=18 || !t.district.balanced() || data.sim.audit()!=0)
                    throw new AssertionError("Project escrow");
                var player=mc.getPlayerList().getPlayers().getFirst();
                player.teleportTo(t.x+.5,t.y,t.z+.5);
                return t.people.size();
            });
            c.getInput().lookAt(-90,0);
            c.waitTicks(105);
            c.takeScreenshot("autonomous-frame");
            c.waitTicks(440);
            c.takeScreenshot("autonomous-complete");
            server.runOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                var b=t.district.buildings.getFirst();
                if (!b.finished() || b.paid!=18 || b.reserved!=0 || b.worker==null)
                    throw new AssertionError("Active project "+b.kind+" stopped at "+b.placed+" "+b.phase);
                var player=mc.getPlayerList().getPlayers().getFirst();
                TickProbe.phase="travel";
                player.teleportTo(t.x+180.5,t.y,t.z+.5);
            });
            c.waitTicks(60);
            server.runOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var town=data.sim.towns.getFirst();
                if (town.district.active || !data.active.bodies.isEmpty()) throw new AssertionError("Still active");
                // Only accelerate elapsed simulation time. The production tick drains this backlog.
                TickProbe.phase="catchup";
                data.sim.clock=data.sim.clock.advance(120L*Calendar.DAY);
                data.remaining+=120L*data.sim.towns.size();
            });
            c.waitTicks(150);
            long cash=server.computeOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                if (t.people.size()<=initial || t.district.buildings.size()<2 || !t.district.buildings.get(1).functional()
                    || t.district.buildings.get(1).placed!=0 || data.remaining!=0 || t.district.wages==0 ||
                    t.district.employment==0 || data.sim.foodStock()!=data.sim.foodIn-data.sim.foodUsed ||
                    t.district.buildings.stream().noneMatch(b -> b.kind==District.Kind.HOME && b.operating &&
                        t.people.stream().anyMatch(p -> p.home!=null && p.home==b.address())))
                    throw new AssertionError("Regional growth "+t.people.size()+" buildings "+t.district.starts);
                System.out.printf("Regional population %d -> %d, projects %d, wages %d, treasury %d%n",
                    initial,t.people.size(),t.district.starts,t.district.wages,t.treasury);
                var player=mc.getPlayerList().getPlayers().getFirst();
                player.teleportTo(t.x+.5,t.y,t.z+.5);
                TickProbe.phase="return";
                return t.treasury;
            });
            c.waitTicks(540);
            server.runOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                var b=t.district.buildings.get(1);
                if (!b.finished() || b.paid!=18 || !t.district.balanced() || data.sim.audit()!=0 ||
                    data.active.bodies.isEmpty() || t.treasury<cash-4)
                    throw new AssertionError("Reconciliation "+b.phase+" "+b.placed+" paid "+b.paid);
            });
            c.takeScreenshot("autonomous-return");
        }
    }

    private void checkBook(ClientGameTestContext c,String label) {
        c.waitTicks(45);
        c.getInput().pressKey(74);
        c.waitFor(mc->mc.screen!=null && mc.screen.getTitle().getString().contains("Everworld"),100);
        c.takeScreenshot(label);
        c.clickScreenButton("ew.work");
        c.clickScreenButton("ew.district");
        c.takeScreenshot(label+"-ledger");
        for (String page : new String[]{"estate","government","capital"}) {
            c.clickScreenButton("ew."+page);
            c.takeScreenshot(label+"-"+page);
            c.clickScreenButton("ew.back");
        }
        c.clickScreenButton("ew.back");
        c.clickScreenButton("ew.planning");
        c.getInput().resizeWindow(960,720);
        c.waitTicks(5);
        c.takeScreenshot(label+"-town");
        c.getInput().pressKey(256);
        c.waitFor(mc->mc.screen==null,60);
    }
}
