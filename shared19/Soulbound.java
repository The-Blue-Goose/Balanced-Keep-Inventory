package dev.balanced;

import java.util.Set;

/** Match only applied enchantments. The owning mod decides whether a charge is spent or the item returns. */
public final class Soulbound {
    private Soulbound() {}
    public static boolean matches(Set<String> ids, String id) {
        int colon = id.indexOf(':');
        return colon > 0 && (ids.contains(id) || ids.contains("*" + id.substring(colon)));
    }
}
