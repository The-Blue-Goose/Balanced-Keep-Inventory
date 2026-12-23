package dev.balanced;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/** Stage actual withdrawals in ordinary drop slots, before grave collectors run. */
public final class Bags {
    static final String BAG = "balancedkeep_bag", ROUTE = "balancedkeep_return";

    interface Storage {
        int size();

        ItemStack get(int slot) throws ReflectiveOperationException;

        ItemStack take(int slot, int amount) throws ReflectiveOperationException;

        // Returns the part that did not fit. Never overwrite a changed slot.
        ItemStack put(int slot, ItemStack stack) throws ReflectiveOperationException;
    }

    private record Move(int index, ItemStack cargo, ItemStack bag, int slot) {}

    private final List<Move> moves = new ArrayList<>();

    static String namespace(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace();
    }

    private static void warn(Throwable e) {
        System.err.println("[BalancedKeep] Bag transfer unavailable: " + e);
    }

    private static final int MAIN_SLOTS = 36;
    private static final int MAX_BAG_SLOTS = 4096;
    private static final int ID_LENGTH = 36;
    private int nextSlot;

    public static Bags stage(ServerPlayer p, Rules rules, ItemStack[] held) {
        if (rules.backpackDrop.high() == 0 && rules.bundleDrop.high() == 0 && rules.shulkerDrop.high() == 0) return null;
        Bags result = new Bags();
        Set<String> seen = new HashSet<>();
        var candidates = new ArrayList<>(Arrays.asList(held));
        for (ItemStack stack : Slots.equipped(p)) {
            if (!stack.isEmpty() && rules.decision(stack, -1) == 1 && !candidates.contains(stack)) {
                candidates.add(stack);
            }
        }

        int limit = Math.min(MAIN_SLOTS, held.length);
        for (ItemStack bag : candidates) {
            if (result.nextSlot >= limit) break;
            if (bag == null || bag.getCount() != 1) continue;
            if (!rules.portable(bag)) continue;
            int percent = rules.cargoRate(bag).roll();
            if (percent == 0) continue;
            String id = BagStorage.read(bag, BAG);
            if (!id.isEmpty() && !seen.add(id)) continue;
            try {
                Storage storage = BagStorage.open(p, bag);
                if (storage == null || storage.size() <= 0 || storage.size() > MAX_BAG_SLOTS)
                    continue;
                int[] counts = withdrawals(storage, rules, percent);
                result.stageCargo(p, bag, storage, counts, limit, id);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                warn(e);
            }
        }
        return result.moves.isEmpty() ? null : result;
    }

    private static int[] withdrawals(Storage storage, Rules rules, int percent)
            throws ReflectiveOperationException {
        int[] counts = new int[storage.size()];
        for (int i = 0; i < counts.length; i++) {
            ItemStack s = storage.get(i);
            if (!s.isEmpty()
                    && !rules.portable(s)
                    && !rules.delegated(s)
                    && BagStorage.read(s, ROUTE).isEmpty()) counts[i] = s.getCount();
        }
        rules.split.allocate(counts, percent, true, java.util.concurrent.ThreadLocalRandom.current());
        return counts;
    }

    private void stageCargo(
            ServerPlayer p,
            ItemStack bag,
            Storage storage,
            int[] counts,
            int limit,
            String id)
            throws ReflectiveOperationException {
        var inv = p.getInventory();
        // Work backwards because removing a bundle entry shifts later entries.
        for (int i = counts.length - 1; i >= 0; i--) {
            while (counts[i] > 0) {
                while (nextSlot < limit && !inv.getItem(nextSlot).isEmpty()) nextSlot++;
                if (nextSlot >= limit) return;
                // Upgrades may allow stacks larger than vanilla inventory supports.
                int n = Math.min(counts[i], storage.get(i).getMaxStackSize());
                if (n <= 0) break;
                ItemStack cargo = storage.take(i, n);
                if (cargo.isEmpty()) break;
                counts[i] -= cargo.getCount();
                inv.setItem(nextSlot, cargo);
                moves.add(new Move(nextSlot++, cargo, bag, i));
                if (id.isEmpty()) {
                    id = UUID.randomUUID().toString();
                    BagStorage.mark(bag, BAG, id);
                }
                BagStorage.mark(cargo, ROUTE, id + ":" + i);
            }
        }
    }

    // A cancelled death leaves the actual staged objects in the inventory.
    public void finish(ServerPlayer p) {
        for (Move m : moves)
            if (p.getInventory().getItem(m.index) == m.cargo && !m.cargo.isEmpty())
                transfer(p, m.index, m.bag, m.slot, !BagStorage.read(m.cargo, ROUTE).isEmpty());
    }

    private static void transfer(
            ServerPlayer p, int index, ItemStack bag, int slot, boolean marked) {
        var inv = p.getInventory();
        ItemStack cargo = inv.getItem(index);
        if (marked) BagStorage.mark(cargo, ROUTE, "");
        inv.setChanged();
        if (bag == null || bag.isEmpty() || slot < 0 || slot >= MAX_BAG_SLOTS || cargo == bag)
            return;
        try {
            Storage storage = BagStorage.open(p, bag);
            if (storage != null) inv.setItem(index, storage.put(slot, cargo));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            warn(e);
        }
    }

    // Build the index only on a real return. Never guess between duplicate IDs.
    private static void indexBag(Map<String, ItemStack> index, ItemStack bag, Rules rules) {
        if (bag.getCount() != 1) return;
        String id = BagStorage.read(bag, BAG);
        if (id.isEmpty() || !rules.portable(bag)) return;
        ItemStack previous = index.putIfAbsent(id, bag);
        if (previous != null && previous != bag) index.put(id, ItemStack.EMPTY);
    }

    private static Map<String, ItemStack> destinations(ServerPlayer p, Rules rules, int size) {
        Map<String, ItemStack> index = new HashMap<>();
        for (int i = 0; i < size; i++) indexBag(index, p.getInventory().getItem(i), rules);
        for (ItemStack bag : Slots.equipped(p)) indexBag(index, bag, rules);
        return index;
    }

    // Work only with physically returned stacks. Never recreate loot from a receipt.
    public static void recover(ServerPlayer p) {
        var inv = p.getInventory();
        int size = Math.min(41, inv.getContainerSize());
        Map<String, ItemStack> index = null;
        Rules rules = null;
        for (int i = 0; i < size; i++) {
            ItemStack cargo = inv.getItem(i);
            if (cargo.isEmpty()) continue;
            String route = BagStorage.read(cargo, ROUTE);
            if (route.isEmpty()) continue;
            if (rules == null) rules = Rules.get(p.getServer());

            ItemStack target = null;
            int slot = -1;
            // A route contains a UUID, a colon and a slot number from 0 to 4095.
            if (rules != null
                    && rules.enabled
                    && !rules.portable(cargo)
                    && route.length() >= ID_LENGTH + 2
                    && route.length() <= ID_LENGTH + 5
                    && route.charAt(ID_LENGTH) == ':') {
                try {
                    UUID.fromString(route.substring(0, ID_LENGTH));
                    slot = Integer.parseInt(route, ID_LENGTH + 1, route.length(), 10);
                } catch (IllegalArgumentException malformed) {
                    // Invalid receipts are cleared below, leaving the item in the player's
                    // inventory.
                }
                if (slot >= 0 && slot < MAX_BAG_SLOTS) {
                    if (index == null) index = destinations(p, rules, size);
                    target = index.get(route.substring(0, ID_LENGTH));
                    if (target == null) {
                        // Clear the route before dropping so picking it up cannot start a loop.
                        BagStorage.mark(cargo, ROUTE, "");
                        inv.removeItemNoUpdate(i);
                        if (p.drop(cargo, false) == null) inv.setItem(i, cargo);
                        inv.setChanged();
                        continue;
                    }
                    if (!rules.refillBags) target = null;
                }
            }
            transfer(p, i, target, slot, true);
        }
    }
}
