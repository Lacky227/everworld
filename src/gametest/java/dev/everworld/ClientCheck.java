package dev.everworld;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.TitleScreen;

public class ClientCheck implements FabricClientGameTest {
    public void runTest(ClientGameTestContext c) {
        c.waitForScreen(TitleScreen.class);
        try (var world=c.worldBuilder().create()) {
            world.getClientLevel().waitForChunksDownload();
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
            c.waitTicks(120);
            c.takeScreenshot("building");
            c.waitTicks(360);
            c.takeScreenshot("workshop");
            server.runOnServer(mc -> {
                var data=WorldData.get(mc.overworld());
                var t=data.sim.towns.getFirst();
                var player=mc.getPlayerList().getPlayers().getFirst();
                if (data.sim.local(player.getBlockX(),player.getBlockZ())!=t) throw new AssertionError("Lost local access");
                if (!t.site.finished() || data.sim.audit()!=0)
                    throw new AssertionError("Workshop stopped at "+t.site.placed+" "+t.site.phase);
            });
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

    private void checkBook(ClientGameTestContext c,String label) {
        c.waitTicks(45);
        c.getInput().pressKey(74);
        c.waitFor(mc->mc.screen!=null && mc.screen.getTitle().getString().contains("Everworld"),100);
        c.takeScreenshot(label);
        c.clickScreenButton("ew.work");
        c.clickScreenButton("ew.planning");
        c.getInput().resizeWindow(960,720);
        c.waitTicks(5);
        c.takeScreenshot(label+"-town");
        c.getInput().pressKey(256);
        c.waitFor(mc->mc.screen==null,60);
    }
}
