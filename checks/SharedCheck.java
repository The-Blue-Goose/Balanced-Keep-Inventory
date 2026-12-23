package dev.balanced;

import java.util.Arrays;

/** Run the same cross-version contracts against every packaged build, including Java 8. */
final class SharedCheck {
    static ItemSplit split(String mode, String rounding) {
        java.util.Properties p = new java.util.Properties();
        p.setProperty("splitEnabled", "true");
        p.setProperty("minKeepPercent", "40");
        p.setProperty("maxKeepPercent", "60");
        p.setProperty("splitMode", mode);
        p.setProperty("splitRounding", rounding);
        return new ItemSplit(p);
    }

    private static void inventorySplits() {
        java.util.Random rng = new java.util.Random(9328);
        ItemSplit random = split("RANDOM", "RANDOM");
        ItemSplit even = split("EVEN", "RANDOM");
        int[] diamonds = new int[3];
        int roundedUp = 0;
        boolean[] rates = new boolean[21];
        for (int trial = 0; trial < 10000; trial++) {
            int[] example = {64, 2, -1, 0};
            even.allocate(example, 50, false, rng);
            assert Arrays.equals(example, new int[] {32, 1, -1, 0});
            int[] items = {64, 2, -1, 0};
            random.allocate(items, 50, false, rng);
            assert items[0] + items[1] == 33 && items[2] == -1 && items[3] == 0;
            diamonds[items[1]]++;
            rates[random.roll(rng) - 40] = true;
            int[] single = {1};
            random.allocate(single, 25, false, rng);
            roundedUp += single[0];
        }
        assert roundedUp > 2250 && roundedUp < 2750;
        assert diamonds[0] > 2100 && diamonds[1] > 4600 && diamonds[2] > 2100;
        for (boolean seen : rates) assert seen;

        for (String mode : Arrays.asList("EVEN", "RANDOM")) {
            for (String rounding : Arrays.asList("UP", "DOWN", "RANDOM")) {
                ItemSplit split = split(mode, rounding);
                for (int percent = 0; percent <= 100; percent++) {
                    for (boolean bag : new boolean[] {false, true}) {
                        int[] sizes = {0, 1, 2, 3, 17, 64, 0, 94, -1};
                        int[] result = sizes.clone();
                        split.allocate(result, percent, bag, rng);
                        int total = 0;
                        for (int i = 0; i < sizes.length; i++) {
                            if (sizes[i] <= 0) {
                                assert sizes[i] == result[i];
                                continue;
                            }
                            assert result[i] >= 0 && result[i] <= sizes[i];
                            if (mode.equals("EVEN"))
                                assert Math.abs(result[i] * 100 - sizes[i] * percent) < 100;
                            total += result[i];
                        }
                        int floor = 181 * percent / 100, ceil = (181 * percent + 99) / 100;
                        if (rounding.equals("RANDOM")) assert total == floor || total == ceil;
                        else assert total == ((rounding.equals("UP") != bag) ? ceil : floor);
                    }
                }
            }
        }
        int[] huge = {Integer.MAX_VALUE, Integer.MAX_VALUE, 1};
        split("RANDOM", "UP").allocate(huge, 50, false, rng);
        assert (long) huge[0] + huge[1] + huge[2] == 2147483648L;
        int[] sparse = {1000000000, 2, 1};
        random.allocate(sparse, 0, false, rng);
        assert Arrays.equals(sparse, new int[3]);
        int[] large = {9000, 1000};
        random.allocate(large, 50, false, rng);
        assert large[0] + large[1] == 5000 && large[1] > 300 && large[1] < 700;
    }

    static void run() {
        for (String id : new String[]{"ThermalExpansion:Satchel","thermalexpansion:satchel",
                "quark:seed_pouch","quark:backpack","Botania:flowerBag","forestry:minerBagT2",
                "forestry:miner_bag_t2","projecte:red_alchemical_bag","create:gray_toolbox",
                "immersiveengineering:toolbox","actuallyadditions:item_bag","supplementaries:sack",
                "cyclic:lunchbox","occultism:satchel"}) assert PortableItems.legacy(id) : id;
        for (String id : new String[]{"other:satchel","quark:berry_sack","quark:seed_pouch_items",
                "actuallyadditions:item_void_bag","immersiveengineering:shader_bag","blue_skies:loot_bag",
                "farmersdelight:rice_bag","thermal:upgrade_satchel"}) assert !PortableItems.legacy(id) : id;
        inventorySplits();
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
