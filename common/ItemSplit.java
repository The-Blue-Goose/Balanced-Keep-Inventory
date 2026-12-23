package dev.balanced;

import java.util.Locale;
import java.util.Properties;
import java.util.Random;

/** Shared by all loaders, including Java 8. Only positive counts participate in a split. */
public final class ItemSplit {
    public enum Distribution {
        EVEN,
        RANDOM
    }

    public enum Rounding {
        RANDOM,
        UP,
        DOWN
    }

    private final boolean enabled;
    private final int min, max;
    private final Distribution distribution;
    private final Rounding rounding;

    public ItemSplit(Properties props) {
        String active = props.getProperty("splitEnabled").trim();
        if (!active.equals("true") && !active.equals("false"))
            throw new IllegalArgumentException("splitEnabled");
        enabled = Boolean.parseBoolean(active);
        min = percentage(props.getProperty("minKeepPercent"));
        max = percentage(props.getProperty("maxKeepPercent"));
        if (min > max)
            throw new IllegalArgumentException("Minimum kept % cannot exceed maximum kept %");
        distribution =
                Distribution.valueOf(
                        props.getProperty("splitMode").trim().toUpperCase(Locale.ROOT));
        rounding =
                Rounding.valueOf(
                        props.getProperty("splitRounding").trim().toUpperCase(Locale.ROOT));
    }

    private static int percentage(String value) {
        int n = Integer.parseInt(value.trim());
        if (n < 0 || n > 100) throw new IllegalArgumentException("Keep percentages must be 0–100");
        return n;
    }

    // Old files and commands use a single fixed rate. Explicit new settings take precedence.
    public static void migrate(Properties input) {
        String previous = (String) input.remove("extraKeepPercent");
        if (previous == null || input.containsKey("splitEnabled")) return;
        int n = percentage(previous);
        input.setProperty("splitEnabled", Boolean.toString(n > 0));
        if (n > 0) {
            input.putIfAbsent("minKeepPercent", Integer.toString(n));
            input.putIfAbsent("maxKeepPercent", Integer.toString(n));
        }
    }

    public int roll(Random rng) {
        if (!enabled) return 0;
        return min == max ? min : min + rng.nextInt(max - min + 1);
    }

    public String description() {
        if (!enabled) return "off";
        return (min == max ? Integer.toString(min) : min + "-" + max)
                + "% "
                + distribution
                + " "
                + rounding;
    }

    /** Bag counts describe withdrawals, so rounding in the player's favor rounds those down. */
    public void allocate(int[] counts, int percent, boolean withdrawing, Random rng) {
        if (percent == 100) return;
        if (percent == 0) {
            for (int i = 0; i < counts.length; i++) if (counts[i] > 0) counts[i] = 0;
            return;
        }
        int offset =
                rounding == Rounding.RANDOM
                        ? rng.nextInt(100)
                        : (rounding == Rounding.UP) != withdrawing ? 99 : 0;
        if (distribution == Distribution.EVEN) even(counts, percent, offset, rng);
        else random(counts, percent, offset, rng);
    }

    // Carry fractions between shuffled stacks. Each receives its floor or ceiling, and
    // the sum is floor((total * percent + offset) / 100) regardless of slot order.
    private static void even(int[] counts, int percent, int offset, Random rng) {
        int n = 0;
        for (int count : counts) if (count > 0) n++;
        if (n == 0) return;
        int[] order = new int[n];
        int next = 0;
        for (int i = 0; i < counts.length; i++) if (counts[i] > 0) order[next++] = i;
        while (n > 0) {
            int k = rng.nextInt(n), slot = order[k];
            order[k] = order[--n];
            long share = (long) counts[slot] * percent + offset;
            counts[slot] = (int) (share / 100);
            offset = (int) (share % 100);
        }
    }

    // Sample individual units without replacement, without building a list of all items.
    private static void random(int[] counts, int percent, int offset, Random rng) {
        long remaining = 0;
        for (int count : counts) if (count > 0) remaining += count;
        long wanted = (remaining * percent + offset) / 100;
        for (int i = 0; i < counts.length; i++) {
            int size = counts[i];
            if (size <= 0) continue;
            if (wanted == remaining) break;
            int selected = sample(remaining, wanted, size, rng);
            counts[i] = selected;
            remaining -= size;
            wanted -= selected;
        }
    }

    private static int sample(long total, long wanted, int size, Random rng) {
        if (wanted == 0) return 0;
        if (total == size) return (int) wanted;
        if (size > 4096) return largeSample(total, wanted, size, rng);
        int selected = 0;
        for (int j = 0; j < size && wanted > 0; j++, total--) {
            if (wanted == total) return selected + size - j;
            if (rng.nextDouble() * total < wanted) {
                selected++;
                wanted--;
            }
        }
        return selected;
    }

    // For very large modded stacks, sample the same hypergeometric distribution by
    // walking its probability masses outwards from the mode. Ratios avoid factorials
    // and keep work proportional to the distribution's width, not the stack count.
    private static int largeSample(long total, long wanted, int size, Random rng) {
        int low = (int) Math.max(0L, size - (total - wanted));
        int high = (int) Math.min(size, wanted);
        int mode = (int) ((size + 1.0) * (wanted + 1.0) / (total + 2.0));
        mode = Math.max(low, Math.min(high, mode));
        double mass = 1.0;
        int result = mode;
        for (int step = -1; step <= 1; step += 2) {
            double weight = 1.0;
            for (int k = mode; step < 0 ? k > low : k < high; k += step) {
                long other = total - wanted - size + k;
                if (step < 0)
                    weight *= (double) k * other / ((size - k + 1.0) * (wanted - k + 1.0));
                else weight *= (double) (size - k) * (wanted - k) / ((k + 1.0) * (other + 1.0));
                if (mass + weight == mass) break;
                mass += weight;
                if (rng.nextDouble() * mass < weight) result = k + step;
            }
        }
        return result;
    }
}
