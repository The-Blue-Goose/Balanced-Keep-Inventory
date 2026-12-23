package dev.balanced;

public final class Policy {
    public enum Mode {
        ALL,
        DURABILITY,
        TOOLS_ARMOR,
        TOOLS,
        ARMOR,
        SPECIFIC,
        NONE
    }

    public enum XP {
        FULL,
        PARTIAL,
        NONE,
        CUSTOM
    }

    public static boolean keep(Mode mode, boolean durable, boolean tool, boolean armor) {
        return switch (mode) {
            case ALL -> true;
            case DURABILITY -> durable;
            case TOOLS_ARMOR -> tool || armor;
            case TOOLS -> tool;
            case ARMOR -> armor;
            default -> false;
        };
    }

    // Shuffle only eligible slots. Carry fractional shares forward so even a
    // bag of singletons keeps floor or ceil of the aggregate target.
    public static void allocate(int[] counts, int percent, java.util.random.RandomGenerator rng) {
        if (percent == 100) return;
        if (percent == 0) {
            java.util.Arrays.fill(counts, 0);
            return;
        }
        int n = 0;
        for (int count : counts) if (count > 0) n++;
        if (n == 0) return;
        int[] order = new int[n];
        int next = 0;
        for (int i = 0; i < counts.length; i++) if (counts[i] > 0) order[next++] = i;
        long carry = rng.nextInt(100);
        while (n > 0) {
            int k = rng.nextInt(n), slot = order[k];
            order[k] = order[--n];
            long share = (long) counts[slot] * percent + carry;
            counts[slot] = (int) (share / 100);
            carry = share % 100;
        }
    }

    public static int points(int level, float progress, int next) {
        double base =
                level < 17
                        ? level * (level + 6d)
                        : level < 32
                                ? 2.5 * level * level - 40.5 * level + 360
                                : 4.5 * level * level - 162.5 * level + 2220;
        return (int) (base + Math.round(progress * next));
    }

    public static int retained(XP mode, int level, int points, int percent) {
        return switch (mode) {
            case FULL -> points;
            case PARTIAL -> Math.min(points, Math.min(100, level * 7));
            case CUSTOM -> (int) ((long) points * percent / 100);
            case NONE -> 0;
        };
    }
}
