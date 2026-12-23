package dev.balanced;

import static dev.balanced.Policy.*;

import java.util.Arrays;
import java.util.Random;

/** Exercise Policy from each compiled mod JAR in isolation, without booting the game. */
public class PolicyCheck {
    public static void main(String[] args) {
        SharedCheck.run();
        assert keep(Mode.DURABILITY, true, false, false);
        assert !keep(Mode.DURABILITY, false, true, false);
        assert keep(Mode.TOOLS_ARMOR, false, true, false);
        assert !keep(Mode.TOOLS, false, false, true);
        assert keep(Mode.ARMOR, false, false, true);
        assert !keep(Mode.NONE, true, true, true);
        assert !keep(Mode.SPECIFIC, true, true, true);
        assert keep(Mode.ALL, false, false, false);
        assert points(30, 0, 112) == 1395;
        assert retained(XP.PARTIAL, 30, 1395, 50) == 100;
        assert retained(XP.NONE, 30, 1395, 50) == 0;
        assert retained(XP.CUSTOM, 30, 1395, 50) == 697;
        assert retained(XP.FULL, 30, 1395, 50) == 1395;
        Random rng = new Random(311);
        ItemSplit split = SharedCheck.split("EVEN", "RANDOM");
        int[] sparse = new int[4096];
        sparse[0] = Integer.MAX_VALUE;
        sparse[4095] = 1;
        split.allocate(sparse, 50, false, rng);
        assert Arrays.stream(sparse).asLongStream().sum() == 1073741824L;
        assert sparse[4095] == 0 || sparse[4095] == 1;
        for (int percent = 0; percent <= 100; percent++) {
            for (int size = 0; size <= 41; size++) {
                int[] original = rng.ints(size, 0, 65).toArray();
                int[] kept = original.clone();
                split.allocate(kept, percent, false, rng);
                int target = Arrays.stream(original).sum() * percent;
                int actual = Arrays.stream(kept).sum();
                assert actual == target / 100 || actual == (target + 99) / 100;
                for (int i = 0; i < size; i++) assert kept[i] >= 0 && kept[i] <= original[i];
            }
        }
    }
}
