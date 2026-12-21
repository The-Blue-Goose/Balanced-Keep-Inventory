package dev.balanced;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import java.nio.file.Path;
import java.util.*;

public final class Editor extends Panel {
    private record Row(String key,String name,String help,String... options) {}
    private static Row flag(String k,String n,String help) { return new Row(k,n,help,"true","false"); }
    private static final String IDS = "Comma-separated item IDs, namespace:* or #tags. Use Pick to browse items.";
    private static final String[] TABS = {"Death","Slots","Gear","Items"};
    private static final Row[][] PAGES = {
        {
            flag("enabled","Enabled","Leave the vanilla keepInventory gamerule off for these rules to apply."),
            new Row("mode","Keep items","Specific uses Always keep on the Items page. Durability protects damageable gear.",
                "ALL","DURABILITY","TOOLS_ARMOR","TOOLS","ARMOR","SPECIFIC","NONE"),
            new Row("extraKeepPercent","Keep other items %","Share of remaining inventory items. For example, 50 keeps 32 out of 64 blocks."),
            new Row("experience","Experience","Partial keeps seven points per level, capped at 100. None leaves normal XP drops.",
                "FULL","PARTIAL","NONE","CUSTOM"),
            new Row("percent","Custom XP %","Only applies to Custom experience. Unretained points are lost.")
        },{
            new Row("backpackRule","Backpacks","None uses ordinary rules. Drop overrides accessory protection and the extra percentage.",
                "NONE","KEEP","DROP"),
            flag("keepAccessories","Equipped accessories","Protect supported modded slots. Off applies normal item rules."),
            flag("keepHotbar","Hotbar","Always protect the nine hotbar slots."),
            flag("keepOffhand","Offhand","Always protect the item in your offhand."),
            flag("keepWornArmor","Worn armor","Protect the four equipped armor slots.")
        },{
            new Row("wearPercent","Durability cost %","Percent of maximum durability lost on kept gear. Leaves at least one use."),
            flag("respectVanishing","Respect Vanishing","Leave cursed items to normal death handling."),
            flag("vanillaPvp","Normal PvP deaths","Bypass this policy when another player deals the killing blow."),
            new Row("toolItems","Extra tools",IDS),
            new Row("armorItems","Extra armor",IDS)
        },{
            new Row("alwaysKeep","Always keep",IDS),
            new Row("alwaysDrop","Always drop","Overrides other protections. "+IDS),
            new Row("backpackItems","Extra backpacks","Adds to automatic backpack and rucksack name detection. "+IDS),
            flag("commandsEnabled","Config commands","Global. Restart the server or reopen your world to apply.")
        }
    };
    private final Screen parent;
    private int page;
    private MinecraftServer server;
    private Path file;
    private Properties draft, original;
    private String error = "";
    private int top;
    public Editor(Screen parent) {
        super(Component.literal("Balanced Keep Inventory"));
        this.parent = parent;
    }
    private Button button(int x,int y,int w,String label,Button.OnPress press) {
        return addRenderableWidget(Button.builder(Component.literal(label),press).bounds(x,y,w,20).build());
    }
    private static String label(String v) {
        return switch(v) {
            case "true" -> "On";
            case "false" -> "Off";
            case "TOOLS_ARMOR" -> "Tools + armor";
            default -> v.isEmpty() ? "?" : v.substring(0,1).toUpperCase(Locale.ROOT)+v.substring(1).toLowerCase(Locale.ROOT);
        };
    }
    @Override protected void init() {
        clearWidgets();
        setFocused(null);
        int x = width/2;
        top = Math.max(3,(height-225)/2);
        if (draft == null) {
            server = minecraft.getSingleplayerServer();
            try {
                file = Rules.path(server);
                original = Rules.read(file);
                draft = (Properties)original.clone();
            } catch (Exception e) { error = "Cannot read balancedkeep.properties"; }
        }
        button(x-146,top+198,92,"Cancel",b->onClose());
        if (draft == null) return;
        for (int t=0;t<TABS.length;t++) {
            int index=t;
            button(x-146+74*t,top+31,70,TABS[t],b->{page=index;init();}).active=t!=page;
        }
        int y=top+58;
        for (Row row : PAGES[page]) {
            String key=row.key;
            if (server!=null && key.equals("commandsEnabled")) continue;
            String value=draft.getProperty(key).trim();
            AbstractWidget widget;
            if (row.options.length>0) {
                widget=button(x+2,y,143,label(value),b->{
                    String old=draft.getProperty(key).trim();
                    int i=0;
                    while (i<row.options.length && !row.options[i].equalsIgnoreCase(old)) i++;
                    String next=row.options[i==row.options.length?0:(i+1)%row.options.length];
                    draft.setProperty(key,next);
                    b.setMessage(Component.literal(label(next)));
                });
            } else {
                boolean number=key.endsWith("Percent") || key.equals("percent");
                EditBox field=new EditBox(font,x+3,y+1,number?141:96,18,Component.literal(row.name));
                if (!number) button(x+103,y,42,"Pick",b->minecraft.setScreen(
                    new Picker(this,row.name,field.getValue(),text->{
                        field.setMaxLength(Math.max(65535,text.length()));
                        field.setValue(text);
                        draft.setProperty(key,text);
                    })));
                field.setMaxLength(Math.max(value.length(),number?3:65535));
                field.setValue(value);
                if (number) field.setFilter(s->s.matches("[0-9]{0,3}"));
                field.setResponder(s->draft.setProperty(key,s));
                widget=addRenderableWidget(field);
            }
            widget.setTooltip(Tooltip.create(Component.literal(row.help)));
            y+=24;
        }
        button(x-48,top+198,96,"Reset page",b->{
            Properties defaults=Rules.defaults();
            for (Row r:PAGES[page]) {
                if (r.key.equals("commandsEnabled")) {
                    if (server==null) draft.setProperty(r.key,"true");
                } else draft.setProperty(r.key,defaults.getProperty(r.key));
            }
            error="";init();
        });
        button(x+54,top+198,92,"Save",b->save());
    }
    private void save() {
        try {
            if (!Rules.read(file).equals(original)) { error="File changed. Reopen to refresh."; return; }
            if (minecraft.getSingleplayerServer()!=server) { error="World changed. Reopen settings."; return; }
            Rules.save(file,draft);
            if (server!=null) server.execute(()->{
                try { Rules.reload(server); }
                catch (Exception e) { System.err.println("[BalancedKeep] Reload failed: "+e); }
            });
            onClose();
        } catch (IllegalArgumentException e) {
            error="Check "+e.getMessage()+" (percentages 0–100)";
        } catch (Exception e) { error="Unable to save. Check file permissions."; }
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public void render(GuiGraphics g,int mx,int my,float delta) {
        int x=width/2;
        g.fill(0,0,width,height,0xff171b20);
        g.fill(x-151,top+54,x+151,top+178,0xff242b32);
        g.drawCenteredString(font,title,x,top+4,0xffffff);
        String scope=server!=null?"This world":minecraft.level==null?"Defaults for new worlds":"Local defaults only • server controls this world";
        g.drawCenteredString(font,scope,x,top+17,0x84ddc3);
        if (draft!=null) {
            int y=top+64;
            for (Row row : PAGES[page]) { if(server!=null && row.key.equals("commandsEnabled")) continue; g.drawString(font,row.name,x-143,y,0xeeeeee); y+=24; }
        }
        String hint=error.isEmpty()?"Hover for details  •  Percentages range from 0 to 100":error;
        g.drawCenteredString(font,font.plainSubstrByWidth(hint,298),x,top+183,error.isEmpty()?0xbac5d2:0xff8989);
        super.render(g,mx,my,delta);
    }
}
