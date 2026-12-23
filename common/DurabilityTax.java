package dev.balanced;

import java.util.Random;

/** Shared with Java 8. Each bit represents a retained, damageable inventory slot. */
public final class DurabilityTax {
    private DurabilityTax() {}

    public static long select(long eligible, int percent, Random random) {
        if (percent == 0 || eligible == 0) return 0;
        if (percent == 100) return eligible;
        int left = Long.bitCount(eligible);
        int count = (left * percent + random.nextInt(100)) / 100;
        long chosen = 0;
        while (count > 0) {
            if (left == count) return chosen | eligible;
            long bit = Long.lowestOneBit(eligible);
            if (random.nextInt(left--) < count) {
                chosen |= bit;
                count--;
            }
            eligible ^= bit;
        }
        return chosen;
    }

    // A result equal to max means breakage. Never repair an item below its floor.
    public static int damage(int max, int current, int rate, int floor) {
        if (max <= 0 || rate <= 0 || current >= max) return current;
        long loss = ((long) max * rate + 99) / 100;
        long room = Math.max(0L, (long) max - current - Math.max(0, floor));
        return (int) (current + Math.min(room, loss));
    }
}
