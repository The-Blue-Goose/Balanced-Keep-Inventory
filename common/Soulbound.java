package dev.balanced;

import java.util.Set;

/**
 * Match only applied enchantments. The owning mod decides whether a charge is spent or the item
 * returns.
 */
public final class Soulbound {
    private Soulbound() {}

    // Before registry names, e.g. enchantment.enderio.soulBound. Numeric IDs vary by pack.
    public static boolean legacy(Set<String> ids, String key) {
        if (key == null) return false;
        String name = key.toLowerCase(java.util.Locale.ROOT).replace(':', '.');
        int split = name.lastIndexOf('.');
        String path = name.substring(split + 1);
        if (split > 0) {
            String namespace = name.substring(name.lastIndexOf('.', split - 1) + 1, split);
            if (ids.contains(namespace + ":" + path)) return true;
        }
        return matches(ids, "legacy:" + path);
    }

    public static boolean matches(Set<String> ids, String id) {
        int colon = id.indexOf(':');
        return colon > 0 && (ids.contains(id) || ids.contains("*" + id.substring(colon)));
    }
}
