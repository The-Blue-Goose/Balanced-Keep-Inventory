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
    private static final String[] TABS = {"Death","Slots","Gear","Items","Tax","Bags"};
    private static final Row[][] PAGES = {
        {
            flag("enabled","Enabled","Leave the vanilla keepInventory gamerule off for these rules to apply."),
            new Row("mode","Keep items","Specific uses both keep lists under Items. Durability protects damageable gear.",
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
            flag("respectVanishing","Respect Vanishing","Leave cursed items to normal death handling."),
            flag("vanillaPvp","Normal PvP deaths","Bypass this policy when another player deals the killing blow."),
            new Row("toolItems","Extra tools",IDS),
            new Row("armorItems","Extra armor",IDS),
            new Row("soulboundEnchantments","Soulbound IDs","Applied enchantments handled by other mods. Comma-separated IDs or *:soulbound. Blank disables.")
        },{
            new Row("alwaysKeep","Always keep",IDS),
            new Row("itemWhitelist","Item whitelist","Keep extra items alongside the preset. "+IDS),
            new Row("alwaysDrop","Always drop","Overrides other protections. "+IDS),
            new Row("backpackItems","Extra backpacks","Adds to automatic backpack and rucksack name detection. "+IDS),
            flag("commandsEnabled","Config commands","Global. Restart the server or reopen your world to apply.")
        },{
            new Row("wearPercent","Durability tax %","Percent of maximum durability charged on respawn. Zero disables the tax."),
            new Row("wearCoveragePercent","Items taxed %","Random share of retained damageable items to tax. 50 selects half."),
            flag("protectFromBreaking","Protect from breaking","Off allows the tax to destroy gear. On respects the remaining uses below."),
            new Row("minimumDurability","Minimum durability","Minimum remaining uses, at least 1. Gear below this limit stays unchanged.")
        },{
            new Row("bundleRule","Bundles","None follows ordinary rules. Keep or Drop overrides them.","NONE","KEEP","DROP"),
            new Row("backpackDropPercent","Pack contents drop %","Kept packs in supported slots. Zero preserves all cargo. Set Backpacks under Slots."),
            new Row("bundleDropPercent","Bundle contents drop %","Kept bundles only. Zero preserves everything inside."),
            flag("refillBags","Refill on recovery","Route recovered cargo into its original bag if it fits. Works with pickups and graves.")
        }
    };
    private final Map<String,AbstractWidget> taxControls = new HashMap<>();
    private static boolean positive(String value) {
        try { return Integer.parseInt(value.trim()) > 0; }
        catch (NumberFormatException e) { return false; }
    }
    static boolean visible(Properties p,String key,boolean global) {
        if (key.equals("commandsEnabled")) return global;
        if (key.equals("enabled")) return true;
        if (!Boolean.parseBoolean(p.getProperty("enabled").trim())) return false;
        String mode=p.getProperty("mode").trim().toUpperCase(Locale.ROOT);
        return switch (key) {
            case "percent" -> p.getProperty("experience").trim().equalsIgnoreCase("CUSTOM");
            case "backpackDropPercent" -> !p.getProperty("backpackRule").equalsIgnoreCase("DROP");
            case "bundleDropPercent" -> !p.getProperty("bundleRule").equalsIgnoreCase("DROP");
            case "refillBags" -> visible(p,"backpackDropPercent",global) && positive(p.getProperty("backpackDropPercent"))
                || visible(p,"bundleDropPercent",global) && positive(p.getProperty("bundleDropPercent"));
            case "backpackItems" -> positive(p.getProperty("backpackDropPercent")) || !p.getProperty("backpackRule").trim().equalsIgnoreCase("NONE");
            case "toolItems" -> mode.equals("TOOLS") || mode.equals("TOOLS_ARMOR");
            case "armorItems" -> mode.equals("ARMOR") || mode.equals("TOOLS_ARMOR");
            case "extraKeepPercent","keepAccessories","keepHotbar","keepOffhand","keepWornArmor",
                 "alwaysKeep","itemWhitelist" -> !mode.equals("ALL");
            case "wearCoveragePercent" -> positive(p.getProperty("wearPercent"));
            case "protectFromBreaking","minimumDurability" -> positive(p.getProperty("wearPercent"))
                && positive(p.getProperty("wearCoveragePercent"))
                && (!key.equals("minimumDurability") || Boolean.parseBoolean(p.getProperty("protectFromBreaking").trim()));
            default -> true;
        };
    }
    private boolean shown(Row row) { return visible(draft,row.key,server==null); }

    // Tax controls form a suffix. Toggle them in place so typing never loses focus.
    private void updateTax() {
        taxControls.forEach((key,control)->control.visible=visible(draft,key,server==null));
    }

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
        taxControls.clear();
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
            if (Arrays.stream(PAGES[t]).noneMatch(this::shown)) continue;
            int index=t;
            button(x-146+49*t,top+31,46,TABS[t],b->{page=index;init();}).active=t!=page;
        }
        int y=top+58;
        for (Row row : PAGES[page]) {
            String key=row.key;
            if (page!=4 && !key.equals("refillBags") && !shown(row)) continue;
            String value=draft.getProperty(key).trim();
            AbstractWidget widget;
            if (row.options.length>0) {
                widget=button(x+2,y,143,label(value),b->{
                    String old=draft.getProperty(key).trim();
                    int i=0;
                    while (i<row.options.length && !row.options[i].equalsIgnoreCase(old)) i++;
                    String next=row.options[i==row.options.length?0:(i+1)%row.options.length];
                    draft.setProperty(key,next);
                    if (page==4) {
                        b.setMessage(Component.literal(label(next)));
                        updateTax();
                    } else init();
                });
            } else {
                boolean minimum=key.equals("minimumDurability");
                boolean number=minimum || key.endsWith("Percent") || key.equals("percent");
                EditBox field=new EditBox(font,x+3,y+1,number || key.equals("soulboundEnchantments")?141:96,18,Component.literal(row.name));
                if (!number && !key.equals("soulboundEnchantments")) button(x+103,y,42,"Pick",b->minecraft.setScreen(
                    new Picker(this,row.name,field.getValue(),text->{
                        field.setMaxLength(Math.max(65535,text.length()));
                        field.setValue(text);
                        draft.setProperty(key,text);
                    })));
                field.setMaxLength(Math.max(value.length(),minimum?10:number?3:65535));
                field.setValue(value);
                if (number) field.setFilter(s->s.matches("[0-9]*"));
                field.setResponder(s->{
                    draft.setProperty(key,s);
                    if (page>=4) updateTax();
                });
                widget=addRenderableWidget(field);
            }
            if (page==4 || key.equals("refillBags")) taxControls.put(key,widget);
            widget.setTooltip(Tooltip.create(Component.literal(row.help)));
            y+=24;
        }
        updateTax();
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
            // An unfinished number must not trap the player behind a hidden field.
            for (Row[] rows:PAGES) for (Row row:rows) {
                if (shown(row) || !draft.containsKey(row.key)) continue;
                boolean minimum=row.key.equals("minimumDurability");
                if (!minimum && !row.key.endsWith("Percent") && !row.key.equals("percent")) continue;
                try {
                    int n=Integer.parseInt(draft.getProperty(row.key).trim());
                    if (minimum ? n>=1 : n>=0 && n<=100) continue;
                } catch (NumberFormatException ignored) {}
                draft.setProperty(row.key,original.getProperty(row.key));
            }
            Rules.save(file,draft);
            if (server!=null) server.execute(()->{
                try { Rules.reload(server); }
                catch (Exception e) { System.err.println("[BalancedKeep] Reload failed: "+e); }
            });
            onClose();
        } catch (IllegalArgumentException e) {
            error="Check numbers. Percentages 0–100, minimum 1 or more.";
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
            for (Row row : PAGES[page]) { if(!shown(row)) continue; g.drawString(font,row.name,x-143,y,0xeeeeee); y+=24; }
        }
        String hint=error.isEmpty()?"Hover for details  •  Percentages range from 0 to 100":error;
        g.drawCenteredString(font,font.plainSubstrByWidth(hint,298),x,top+183,error.isEmpty()?0xbac5d2:0xff8989);
        super.render(g,mx,my,delta);
    }
}
