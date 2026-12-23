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
    private static final int SPLIT_TAB=1, BAGS_TAB=6, CARGO_TAB=7;
    private static final String[] TABS = {"Death","Split","Slots","Gear","Items","Tax","Bags","Cargo"};
    private static final Row[][] PAGES = {
        {
            flag("enabled","Enabled","Leave the vanilla keepInventory gamerule off for these rules to apply."),
            new Row("mode","Keep items","Specific uses both keep lists under Items. Durability protects damageable gear.",
                "ALL","DURABILITY","TOOLS_ARMOR","TOOLS","ARMOR","SPECIFIC","NONE"),
            new Row("experience","Experience","Partial keeps seven points per level, capped at 100. None leaves normal XP drops.",
                "FULL","PARTIAL","NONE","CUSTOM"),
            new Row("percent","Custom XP %","Only applies to Custom experience. Unretained points are lost.")
        },{
            flag("splitEnabled","Split extra items","Off drops ordinary items after gear and slot protections. On keeps a percentage of those items."),
            new Row("minKeepPercent","Minimum kept %","Lowest share the player keeps. Set both limits to the same value for a fixed percentage every death."),
            new Row("maxKeepPercent","Maximum kept %","Highest share kept. Roll once per death between the limits, including both ends. Match the minimum for a fixed rate."),
            new Row("splitMode","Choose items","Even takes the same share of each stack. Random draws individual items from the whole pool. Also applies to partial bag drops.","EVEN","RANDOM"),
            new Row("splitRounding","Round kept total","Up gives the player the extra item. Down leaves it behind. Random uses the fraction as the chance to round up. Applies per inventory or bag.","RANDOM","UP","DOWN")
        },{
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
            new Row("alwaysDrop","Always drop","Active Cargo rules still keep their containers. "+IDS),
            new Row("backpackItems","Extra backpacks","Adds to automatic backpack and rucksack name detection. "+IDS),
            flag("commandsEnabled","Config commands","Global. Restart the server or reopen your world to apply.")
        },{
            new Row("wearPercent","Durability tax %","Percent of maximum durability charged on respawn. Zero disables the tax."),
            new Row("wearCoveragePercent","Items taxed %","Random share of retained damageable items to tax. 50 selects half."),
            flag("protectFromBreaking","Protect from breaking","Off allows the tax to destroy gear. On respects the remaining uses below."),
            new Row("minimumDurability","Minimum durability","Minimum remaining uses, at least 1. Gear below this limit stays unchanged.")
        },{
            flag("dropContainersIntact","Drop bags intact","On drops backpacks, satchels, bundles and shulker boxes with everything inside, even when equipped. Off opens Cargo. New configs start at 50% contents loss."),
            new Row("backpackRule","Backpacks","Whole bag rule. A positive Cargo rate always keeps the bag.","NONE","KEEP","DROP"),
            new Row("bundleRule","Bundles","Whole bundle rule. A positive Cargo rate always keeps the bundle.","NONE","KEEP","DROP"),
            new Row("shulkerRule","Shulker boxes","Applies to all vanilla colors. A positive Cargo rate always keeps the box.","NONE","KEEP","DROP")
        },{
            new Row("backpackDropPercent","Pack contents drop %","Keep the pack and lose this share of supported cargo. Use 50 or 40-60 per bag. Zero restores the Bags rule."),
            new Row("bundleDropPercent","Bundle drop %","Keep the bundle and lose this share of its contents. Use 50 or 40-60. Zero restores the Bags rule."),
            new Row("shulkerDropPercent","Shulker drop %","Keep the box and lose this share of its contents. Use 50 or 40-60. Zero restores the Bags rule."),
            flag("refillBags","Refill on recovery","Return cargo to its original slot when possible. Off leaves it loose. Without the original container, cargo falls at your feet.")
        }
    };
    private final Map<String,AbstractWidget> dynamicControls = new HashMap<>();
    private static boolean positive(String value) {
        try { return Integer.parseInt(value.trim()) > 0; }
        catch (NumberFormatException e) { return false; }
    }
    private static boolean bagRate(String key) {
        return key.equals("backpackDropPercent") || key.equals("bundleDropPercent") || key.equals("shulkerDropPercent");
    }
    private static boolean activeBag(Properties p,String key,boolean global,boolean partial) {
        if (!visible(p,key,global)) return false;
        try {
            var range=Rules.DropRange.parse(p.getProperty(key).trim());
            return range.high()>0 && (!partial || range.low()<100);
        } catch (IllegalArgumentException invalid) { return false; }
    }
    static boolean visible(Properties p,String key,boolean global) {
        if (key.equals("commandsEnabled")) return global;
        if (key.equals("enabled")) return true;
        if (!Boolean.parseBoolean(p.getProperty("enabled").trim())) return false;
        if (Boolean.parseBoolean(p.getProperty("dropContainersIntact").trim()) &&
                (bagRate(key) || key.endsWith("Rule") || key.equals("refillBags") || key.equals("backpackItems"))) return false;
        String mode=p.getProperty("mode").trim().toUpperCase(Locale.ROOT);
        return switch (key) {
            case "splitEnabled" -> !mode.equals("ALL");
            case "minKeepPercent","maxKeepPercent" -> !mode.equals("ALL") && Boolean.parseBoolean(p.getProperty("splitEnabled").trim());
            case "splitMode","splitRounding" -> activeBag(p,"backpackDropPercent",global,true)
                || activeBag(p,"bundleDropPercent",global,true)
                || activeBag(p,"shulkerDropPercent",global,true)
                || (visible(p,"minKeepPercent",global) && positive(p.getProperty("maxKeepPercent"))
                    && !p.getProperty("minKeepPercent").trim().equals("100"));
            case "percent" -> p.getProperty("experience").trim().equalsIgnoreCase("CUSTOM");
            case "backpackRule" -> !activeBag(p,"backpackDropPercent",global,false);
            case "bundleRule" -> !activeBag(p,"bundleDropPercent",global,false);
            case "shulkerRule" -> !activeBag(p,"shulkerDropPercent",global,false);
            case "refillBags" -> activeBag(p,"backpackDropPercent",global,false)
                || activeBag(p,"bundleDropPercent",global,false) || activeBag(p,"shulkerDropPercent",global,false);
            case "backpackItems" -> activeBag(p,"backpackDropPercent",global,false) || !p.getProperty("backpackRule").trim().equalsIgnoreCase("NONE");
            case "toolItems" -> mode.equals("TOOLS") || mode.equals("TOOLS_ARMOR");
            case "armorItems" -> mode.equals("ARMOR") || mode.equals("TOOLS_ARMOR");
            case "keepAccessories","keepHotbar","keepOffhand","keepWornArmor",
                 "alwaysKeep","itemWhitelist" -> !mode.equals("ALL");
            case "wearCoveragePercent" -> positive(p.getProperty("wearPercent"));
            case "protectFromBreaking","minimumDurability" -> positive(p.getProperty("wearPercent"))
                && positive(p.getProperty("wearCoveragePercent"))
                && (!key.equals("minimumDurability") || Boolean.parseBoolean(p.getProperty("protectFromBreaking").trim()));
            default -> true;
        };
    }
    private boolean shown(Row row) { return visible(draft,row.key,server==null); }

    // Numeric inputs only change the visibility of the rows below them. Do not rebuild
    // the screen on each keystroke or the field would lose focus and cursor position.
    private static boolean dynamic(String key) {
        return switch (key) {
            case "splitMode","splitRounding","refillBags","wearCoveragePercent",
                 "protectFromBreaking","minimumDurability" -> true;
            default -> false;
        };
    }
    private void updateVisibility() {
        dynamicControls.forEach((key,control)->control.visible=visible(draft,key,server==null));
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
            case "UP" -> "Up (player)";
            case "DOWN" -> "Down (grave)";
            case "true" -> "On";
            case "false" -> "Off";
            case "TOOLS_ARMOR" -> "Tools + armor";
            default -> v.isEmpty() ? "?" : v.substring(0,1).toUpperCase(Locale.ROOT)+v.substring(1).toLowerCase(Locale.ROOT);
        };
    }
    @Override protected void init() {
        dynamicControls.clear();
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
            if (Arrays.stream(PAGES[t]).noneMatch(this::shown) && !(t==SPLIT_TAB && page==CARGO_TAB)) continue;
            int index=t;
            Button tab=button(x-147+37*t,top+31,36,TABS[t],b->{page=index;init();});
            tab.active=t!=page;
            // ALL mode still needs Split when a partial bag drop is configured.
            if (t==SPLIT_TAB && page==CARGO_TAB && !visible(draft,"splitEnabled",server==null))
                dynamicControls.put("splitMode",tab);
        }
        int y=top+58;
        for (Row row : PAGES[page]) {
            String key=row.key;
            if (!dynamic(key) && !shown(row)) continue;
            String value=draft.getProperty(key).trim();
            AbstractWidget widget;
            if (row.options.length>0) {
                widget=button(x+2,y,143,label(value),b->{
                    String old=draft.getProperty(key).trim();
                    int i=0;
                    while (i<row.options.length && !row.options[i].equalsIgnoreCase(old)) i++;
                    String next=row.options[i==row.options.length?0:(i+1)%row.options.length];
                    draft.setProperty(key,next);
                    if (dynamic(key)) {
                        b.setMessage(Component.literal(label(next)));
                        updateVisibility();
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
                field.setMaxLength(Math.max(value.length(),minimum?10:bagRate(key)?7:number?3:65535));
                field.setValue(value);
                if (number) field.setFilter(s->s.matches(bagRate(key)?"[0-9]{0,3}(-[0-9]{0,3})?":"[0-9]*"));
                field.setResponder(s->{
                    draft.setProperty(key,s);
                    updateVisibility();
                });
                widget=addRenderableWidget(field);
            }
            if (dynamic(key)) dynamicControls.put(key,widget);
            widget.setTooltip(Tooltip.create(Component.literal(row.help)));
            y+=24;
        }
        updateVisibility();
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
                    if (bagRate(row.key)) {
                        Rules.DropRange.parse(draft.getProperty(row.key).trim());
                        continue;
                    }
                    int n=Integer.parseInt(draft.getProperty(row.key).trim());
                    if (minimum ? n>=1 : n>=0 && n<=100) continue;
                } catch (IllegalArgumentException ignored) {}
                draft.setProperty(row.key,original.getProperty(row.key));
            }
            int min=Integer.parseInt(draft.getProperty("minKeepPercent").trim());
            int max=Integer.parseInt(draft.getProperty("maxKeepPercent").trim());
            if (min > max) {
                if (visible(draft,"minKeepPercent",server==null)) {
                    error="Split: minimum kept % exceeds maximum.";return;
                }
                for (String key:List.of("minKeepPercent","maxKeepPercent"))
                    draft.setProperty(key,original.getProperty(key));
            }
            for (String key:List.of("backpackDropPercent","bundleDropPercent","shulkerDropPercent")) {
                try { Rules.DropRange.parse(draft.getProperty(key).trim()); }
                catch (IllegalArgumentException invalid) { error="Cargo: use 0–100 or a range like 40-60."; return; }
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
        if (error.isEmpty() && page==BAGS_TAB && draft!=null)
            hint=Boolean.parseBoolean(draft.getProperty("dropContainersIntact").trim())
                ? "Turn off to customize each container in Cargo."
                : "Set a Cargo rate to 0 for its whole-item rule.";
        g.drawCenteredString(font,font.plainSubstrByWidth(hint,298),x,top+183,error.isEmpty()?0xbac5d2:0xff8989);
        super.render(g,mx,my,delta);
    }
}
