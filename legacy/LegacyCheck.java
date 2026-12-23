package dev.balanced;

import java.util.Arrays;

/** Run with -ea in a scratch directory against any Java 8 edition. */
public final class LegacyCheck {
    public static void main(String[] args) {
        SharedCheck.run();
        Legacy r = Legacy.INSTANCE;
        assert r.enabled && r.wearFloor == 2 && r.wearCoverage == 100 && r.wear == 0;
        assert r.decision("minecraft:iron_pickaxe", true, true, false, 2) == 1;
        assert r.decision("minecraft:dirt", false, false, false, 2) == 0;
        assert r.decision("example:backpack", false, false, false, 1) == 0;
        r.pack = "KEEP";
        assert r.decision("example:backpack", false, false, false, 1) == 1;
        r.pack = "DROP";
        assert r.decision("example:backpack", true, true, false, 1) == -1;
        assert r.retained(30, 0, 100) == 100;
        assert r.split.roll(new java.util.Random(1)) == 0;
        for (int percent = 0; percent <= 100; percent++) {
            for (int n = 0; n <= 40; n++) {
                int[] slots = new int[n + 2];
                Arrays.fill(slots, 1);
                slots[0] = -1;
                slots[1] = 64;
                r.split.allocate(
                        slots, percent, false, java.util.concurrent.ThreadLocalRandom.current());
                assert slots[0] == -1;
                int sum = 0;
                for (int i = 1; i < slots.length; i++) {
                    assert slots[i] >= 0 && slots[i] <= (i == 1 ? 64 : 1);
                    sum += slots[i];
                }
                int target = (64 + n) * percent;
                assert sum == target / 100 || sum == (target + 99) / 100;
            }
        }
        System.out.println("OK");
    }
}
