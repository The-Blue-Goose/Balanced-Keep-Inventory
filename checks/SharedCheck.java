package dev.balanced;

import java.util.Arrays;

/** Run the same cross-version contracts against every packaged build, including Java 8. */
final class SharedCheck {
    static void run() {
        java.util.Set<String> ids =
                new java.util.HashSet<>(
                        Arrays.asList("*:soulbound", "*:soul_bound", "custom:bind"));
        assert Soulbound.legacy(ids, "enchantment.enderio.soulBound");
        assert Soulbound.legacy(
                java.util.Collections.singleton("enderio:soulbound"),
                "enchantment.enderio.soulBound");
        assert !Soulbound.legacy(ids, "enchantment.enderio.soulVial");
        for (String mod :
                Arrays.asList(
                        "tombstone",
                        "enderio",
                        "cofhcore",
                        "ensorcellation",
                        "soulbound_sf",
                        "yigd")) assert Soulbound.matches(ids, mod + ":soulbound");
        assert Soulbound.matches(ids, "soulbound:soulbound");
        assert Soulbound.matches(ids, "example:soul_bound");
        assert Soulbound.matches(ids, "custom:bind");
        assert !Soulbound.matches(ids, "other:bind");
        assert !Soulbound.matches(ids, "minecraft:soul_speed");
        assert !Soulbound.matches(ids, "example:soulbound_sword");
        assert !Soulbound.matches(java.util.Collections.emptySet(), "tombstone:soulbound");
        assert DurabilityTax.damage(250, 0, 2, 2) == 5;
        assert DurabilityTax.damage(250, 249, 100, 2) == 249;
        assert DurabilityTax.damage(250, 10, 100, 2) == 248;
        assert DurabilityTax.damage(250, 10, 100, 0) == 250;
        assert DurabilityTax.damage(5, 0, 5, 10) == 0;
        assert DurabilityTax.damage(Integer.MAX_VALUE, 1, 100, 2) == Integer.MAX_VALUE - 2;
        java.util.Random taxRng = new java.util.Random(38);
        for (int n = 0; n <= 41; n++)
            for (int pct = 0; pct <= 100; pct++) {
                long eligible = ((1L << n) - 1) << (41 - n);
                long selected = DurabilityTax.select(eligible, pct, taxRng);
                assert (selected & ~eligible) == 0;
                int count = Long.bitCount(selected);
                assert count == n * pct / 100 || count == (n * pct + 99) / 100;
            }
    }
}
