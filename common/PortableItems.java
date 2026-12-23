package dev.balanced;

import java.util.Locale;

/** Whole-item exceptions only. Never infer a writable cargo format from a name. */
public final class PortableItems {
    private PortableItems() {}

    public static boolean legacy(String id) {
        int colon = id.indexOf(':');
        if (colon < 1) return false;
        return known(id.substring(0, colon).toLowerCase(Locale.ROOT),
                     id.substring(colon + 1).toLowerCase(Locale.ROOT));
    }

    public static boolean known(String mod, String item) {
        switch (mod) {
            case "thermalexpansion":
            case "thermalfoundation":
            case "thermal":
                // Legacy rarities share the same registry entry and differ by metadata.
                return item.equals("satchel") || item.equals("item.satchel");
            case "quark":
            case "quarkoddities":
                return item.equals("seed_pouch") || item.equals("backpack");
            case "botania":
                return item.equals("flowerbag") || item.equals("flower_bag");
            case "forestry":
                return item.endsWith("_bag") || item.endsWith("_bag_t2")
                    || item.endsWith("bag") || item.endsWith("bagt2");
            case "create": return item.endsWith("_toolbox");
            case "immersiveengineering": return item.equals("toolbox");
            case "supplementaries": return item.equals("sack") || item.equals("quiver");
            case "occultism": return item.equals("satchel");
            case "actuallyadditions": return item.equals("item_bag") || item.equals("bag");
            case "cyclic": return item.equals("storage_bag") || item.equals("lunchbox");
            case "projecte":
                return item.equals("alchemical_bag") || item.endsWith("_alchemical_bag")
                    || item.equals("alch_bag") || item.equals("alchbag");
            default: return false;
        }
    }
}
