package dev.balanced;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Client draft only. Never mutate the running server's policy from a GUI thread. */
final class LegacyEditor {
    static final String[] TABS={"Death","Split","Slots","Gear","Items","Bags","Tax"};
    static final class Row {
        final String key, label, hint;
        final String[] choices;
        Row(String key,String label,String hint,String... choices) {
            this.key=key; this.label=label; this.hint=hint; this.choices=choices;
        }
    }
    static Row flag(String key,String label,String hint) {
        return new Row(key,label,hint,"true","false");
    }
    static Row list(String key,String label,String hint) {
        return new Row(key,label,hint);
    }
    static final Row[][] PAGES={
        {flag("enabled","Enabled","Leave vanilla keepInventory off for BKI."),
         new Row("mode","Keep items","Durability protects damageable items.","ALL","DURABILITY","TOOLS_ARMOR","TOOLS","ARMOR","SPECIFIC","NONE"),
         new Row("experience","Experience","Partial keeps up to 100 recoverable XP.","FULL","PARTIAL","NONE","CUSTOM"),
         new Row("percent","Custom XP %","Share of total XP to keep, from 0 to 100."),
         flag("vanillaPvp","Vanilla PvP","Skip these rules on direct player kills.")},
        {flag("splitEnabled","Split extra items","Keep part of otherwise dropped inventory."),
         new Row("minKeepPercent","Minimum kept %","Match both limits for a fixed share."),
         new Row("maxKeepPercent","Maximum kept %","Roll once per death between both limits."),
         new Row("splitMode","Choose items","Even by stack or random individual items.","EVEN","RANDOM"),
         new Row("splitRounding","Round kept total","Up favors you. Random uses the fraction.","RANDOM","UP","DOWN")},
        {flag("keepHotbar","Hotbar","Keep the first nine inventory slots."),
         flag("keepWornArmor","Worn armor","Protect the four equipped armor slots."),
         flag("keepOffhand","Offhand","Keep the item in your other hand.")},
        {flag("respectVanishing","Respect Vanishing","Let cursed items disappear normally."),
         list("soulboundEnchantments","Soulbound IDs","Defer to these enchantments' own handlers."),
         list("toolItems","Extra tools","Treat these items as tools."),
         list("armorItems","Extra armor","Treat these items as armor.")},
        {list("alwaysKeep","Always keep","Protect these items in addition to the mode."),
         list("itemWhitelist","Whitelist","Add your items to preset protections."),
         list("alwaysDrop","Always drop","Exclude items even from percentage splits.")},
        {flag("dropContainersIntact","Drop bags intact","Off lets you choose a whole-bag rule."),
         new Row("backpackRule","Backpacks","Keep or drop the whole bag with its cargo.","NONE","KEEP","DROP"),
         list("backpackItems","Extra backpacks","Recognize additional storage items.")},
        {new Row("wearPercent","Durability tax %","Cost as a percent of maximum durability."),
         new Row("wearCoveragePercent","Items taxed %","Share of kept gear to charge."),
         flag("protectFromBreaking","Protect low gear","Stop at the minimum uses remaining."),
         new Row("minimumDurability","Minimum uses","At least one. Never repairs an item.")}
    };
    final boolean oldest;
    Properties draft;
    int page;
    Row edit;
    String error="";
    LegacyEditor(boolean oldest) {
        this.oldest=oldest;
        try { draft=Legacy.read(); }
        catch (Exception e) { error="Cannot read balancedkeep.properties"; }
    }
    String value(String key) { return draft.getProperty(key).trim(); }
    boolean on(String key) { return Boolean.parseBoolean(value(key)); }
    boolean positive(String key) {
        try { return Integer.parseInt(value(key))>0; }
        catch (NumberFormatException e) { return false; }
    }
    boolean visible(String key) {
        if(key.equals("enabled")) return true;
        if(!on("enabled")) return false;
        String mode=value("mode").toUpperCase(Locale.ROOT);
        switch(key) {
            case "percent": return value("experience").equalsIgnoreCase("CUSTOM");
            case "splitEnabled": case "keepHotbar": case "keepWornArmor":
            case "alwaysKeep": case "itemWhitelist": return !mode.equals("ALL");
            case "keepOffhand": return !oldest && !mode.equals("ALL");
            case "respectVanishing": return !oldest;
            case "toolItems": return mode.contains("TOOLS");
            case "armorItems": return mode.contains("ARMOR");
            case "backpackRule": return !on("dropContainersIntact");
            case "backpackItems": return !on("dropContainersIntact") && !value("backpackRule").equalsIgnoreCase("NONE");
            case "minKeepPercent": case "maxKeepPercent": return !mode.equals("ALL") && on("splitEnabled");
            case "splitMode": case "splitRounding": return visible("minKeepPercent")
                && positive("maxKeepPercent") && !value("minKeepPercent").equals("100");
            case "wearCoveragePercent": return positive("wearPercent");
            case "protectFromBreaking": return positive("wearPercent") && positive("wearCoveragePercent");
            case "minimumDurability": return visible("protectFromBreaking") && on("protectFromBreaking");
            default: return true;
        }
    }
    List<Row> rows(int index) {
        List<Row> result=new ArrayList<>();
        for(Row r:PAGES[index]) if(visible(r.key)) result.add(r);
        return result;
    }
    String display(Row row) {
        String v=value(row.key);
        if(row.choices.length==0) return numeric(row) ? v : v.isEmpty() ? "Add IDs..." : "Edit IDs...";
        if(v.equalsIgnoreCase("true")) return "On";
        if(v.equalsIgnoreCase("false")) return "Off";
        if(v.equalsIgnoreCase("TOOLS_ARMOR")) return "Tools + armor";
        return v.isEmpty()?"?":v.substring(0,1).toUpperCase(Locale.ROOT)+v.substring(1).toLowerCase(Locale.ROOT);
    }
    void choose(Row row) {
        if(row.choices.length==0) { edit=row; return; }
        int i=0;
        while(i<row.choices.length && !row.choices[i].equalsIgnoreCase(value(row.key))) i++;
        draft.setProperty(row.key,row.choices[i==row.choices.length?0:(i+1)%row.choices.length]);
    }
    boolean numeric(Row row) {
        return row.key.endsWith("Percent") || row.key.equals("percent") || row.key.equals("minimumDurability");
    }
    void accept(String text) {
        text=text.trim();
        if(numeric(edit)) {
            boolean floor=edit.key.equals("minimumDurability");
            try {
                int n=Integer.parseInt(text);
                if(floor?n<1:n<0 || n>100) throw new NumberFormatException();
                text=Integer.toString(n);
            } catch(NumberFormatException e) {
                error=floor?"Enter at least 1":"Enter a whole number from 0 to 100";
                return;
            }
        }
        draft.setProperty(edit.key,text);
        edit=null;
    }
    boolean save() {
        try { new Legacy(draft); }
        catch (IllegalArgumentException e) { error="Check values and split limits"; return false; }
        try {
            Path tmp=Files.createTempFile(Legacy.FILE.getParent(),"balancedkeep",".tmp");
            try {
                try(Writer w=Files.newBufferedWriter(tmp)) { draft.store(w,"Balanced Keep Inventory - restart after editing"); }
                Files.move(tmp,Legacy.FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(tmp); }
            return true;
        } catch(IOException e) { error="Could not save balancedkeep.properties"; return false; }
    }
}
