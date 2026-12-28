package dev.everworld;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import java.nio.file.*;
import java.io.IOException;

public final class Journal implements ClientModInitializer {
    private Report current;
    private int theme, position, scale;
    private final Path config = FabricLoader.getInstance().getConfigDir().resolve("everworld-hud.txt");
    private static Component tr(String key,Object... args) {
        return Component.translatable("ew."+key,args);
    }
    private int background() {
        return switch(theme) { case 1 -> 0xf0ddc494; case 2 -> 0xc0000000; default -> 0xee171c22; };
    }
    private int text() { return theme==1?0xff302114:0xfff9efdc; }
    private Component weather(Report r) {
        return tr("weather",tr("season"+r.season()),r.day(),r.hour(),r.temperature(),
            tr(r.warmth()<8?"cold":r.warmth()>30?"hot":"mild"));
    }
    private void save() {
        try { Files.writeString(config,""+theme+position+scale); }
        catch(IOException ex) { System.getLogger("everworld").log(System.Logger.Level.WARNING,"HUD",ex); }
    }

    public void onInitializeClient() {
        try {
            if (Files.exists(config)) {
                String settings=Files.readString(config).trim();
                if (settings.matches("[0-2]{3}")) {
                    theme=settings.charAt(0)-48;
                    position=settings.charAt(1)-48;
                    scale=settings.charAt(2)-48;
                }
            }
        } catch(IOException ex) { System.getLogger("everworld").log(System.Logger.Level.WARNING,"HUD",ex); }
        var id = Identifier.fromNamespaceAndPath("everworld","journal");
        var key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.everworld.journal",74,
            KeyMapping.Category.register(id)));
        ClientPlayNetworking.registerGlobalReceiver(Report.TYPE,(report,context) -> current=report);
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client) -> current=null);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(key.consumeClick()) if (current!=null && client.screen==null) client.setScreen(new Book());
        });
        HudElementRegistry.addLast(id,(g,delta) -> {
            var mc=Minecraft.getInstance();
            if (position==2 || current==null || mc.options.hideGui || mc.screen!=null) return;
            var line=weather(current);
            int w=mc.font.width(line);
            float factor=Math.min((g.guiWidth()-12f)/w,scale==0?1f:scale==1?.8f:1.2f);
            int x=position==0?(int)(g.guiWidth()/factor)-w-7:7;
            g.pose().pushMatrix().scale(factor);
            g.fill(x-4,5,x+w+4,21,background());
            g.text(mc.font,line,x,9,text(),false);
            g.pose().popMatrix();
        });
    }

    private class Book extends Screen {
        boolean work, planning;
        String page="";
        Book() { super(tr("journal")); }
        public boolean isPauseScreen() { return false; }

        protected void init() {
            String[] actions=switch(page) {
                case "district" -> new String[]{"delegate","estate","government","capital","back","close"};
                case "estate" -> new String[]{"claim","list","lease","rent","zone","back","close"};
                case "government" -> new String[]{"join","fine","back","close"};
                case "capital" -> new String[]{"shares","invest","fund","manage","back","close"};
                default -> planning?new String[]{"plan","build","pause","resume","cancel","back","close"}:work?new String[]{"post","deliver","collect","bakery","business","planning","borrow","repay","extend","district","back","close"}:
                new String[]{"sell","buy","deposit","withdraw","copper","silver","gold","redeem",
                "coat","found","theme","position","scale","work"};
            };
            for (int i=0; i<actions.length; i++) {
                String action=actions[i];
                var widget=addRenderableWidget(Button.builder(tr(action),button -> {
                    switch(action) {
                        case "district","estate","government","capital" -> { page=action; rebuildWidgets(); return; }
                        case "planning" -> { planning=true; rebuildWidgets(); return; }
                        case "work","back" -> {
                            if (!page.isEmpty()) page=page.equals("district")?"":"district";
                            else if (planning) planning=false;
                            else work=!work;
                            rebuildWidgets();
                            return;
                        }
                        case "theme" -> theme=(theme+1)%3;
                        case "position" -> position=(position+1)%3;
                        case "scale" -> scale=(scale+1)%3;
                        case "close" -> { onClose(); return; }
                        default -> {
                            if (minecraft.getConnection()!=null) {
                                minecraft.getConnection().sendCommand("everworld "+action);
                                if (action.equals("plan")) onClose();
                            }
                            return;
                        }
                    }
                    save();
                }).bounds(width/2-145+i%2*146,height/2-29+i/2*20,144,19).build());
                if ((planning && i<5) || action.equals("delegate")) widget.active=current!=null && current.owner();
            }
        }

        public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float partial) {
            super.extractRenderState(g,mx,my,partial);
            var r=current;
            if (r==null) return;
            int x=width/2, y=height/2-114;
            g.fill(x-150,y,x+150,y+82,background());
            g.fill(x-150,y,x+150,y+2,0xffba914d);
            var d=r.district();
            Component[] lines=switch(page) {
                case "district" -> new Component[]{tr("district"),tr("capacity",tr("tier."+d.tier()),r.population(),d.beds()),
                    tr("labor",d.employed(),d.unemployed(),d.funds()),tr("stores",d.timber(),d.tools(),d.coats()),
                    tr("sites",d.projects(),tr("kind."+d.project())),tr("stages",d.paid(),d.built(),tr(d.delegated()?"auto":"manual"))};
                case "estate" -> new Component[]{tr("estate"),tr("parcel",tr("title."+d.deed()),tr("use."+d.use())),
                    tr("purchase"),tr("duration"),tr("rules"),tr("money",r.wallet(),r.bank(),r.sales())};
                case "government" -> new Component[]{tr("government"),tr("realm",tr("state."+d.state()),d.council()),
                    tr("fiscal",d.funds(),d.tax()*10),tr("patrol",d.guards(),d.fine()),
                    tr(d.citizen()?"citizen":"visitor"),tr("joinRule")};
                case "capital" -> new Component[]{tr("capital"),tr("firm."+d.firm()),
                    d.cash()<0?tr("private"):tr("income",d.cash(),d.dividends()),tr("sharesRule"),
                    tr("fundRule"),tr("money",r.wallet(),r.bank(),r.sales())};
                default -> planning?new Component[]{tr("planning"),
                r.population()<0?tr("wild"):tr("anchor",r.x(),r.z(),r.present()),
                tr("outbound",r.cargo(),r.wetness()),tr("progress",tr("phase."+r.phase()),r.placed()),
                tr(r.owner()?"permit":"noPermit"),tr("materials")}:work?new Component[]{tr("work"),tr("order",tr(r.order()),r.reputation()),
                tr("terms"),tr("expiry"),r.debt()>0?tr("balance",r.debt(),r.remaining()):tr("credit"),tr("money",r.wallet(),r.bank(),r.sales())}:
                new Component[]{title,weather(r),tr("money",r.wallet(),r.bank(),r.sales()),
                r.population()<0?tr("wild"):tr("town",r.population(),r.leader(),tr(r.news())),
                tr("market",r.grain(),r.bread(),r.price()),tr(r.coat()?"worn":"bare")};
            };
            for(int i=0;i<lines.length;i++) {
                var line=font.substrByWidth(lines[i],290);
                g.text(font,font.split(line,292).getFirst(),x-font.width(line)/2,y+7+i*12,text(),false);
            }
        }
    }
}
