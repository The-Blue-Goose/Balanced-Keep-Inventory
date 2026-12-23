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
