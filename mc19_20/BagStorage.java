package dev.balanced;

import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class BagStorage {
    static String read(ItemStack s, String key) {
        return s.hasTag() ? s.getTag().getString(key) : "";
    }

    static void mark(ItemStack s, String key, String value) {
        if (value.isEmpty()) s.removeTagKey(key);
        else s.getOrCreateTag().putString(key, value);
    }

    static boolean same(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameTags(a, b);
    }

    static Bags.Storage open(ServerPlayer p, ItemStack bag) throws ReflectiveOperationException {
        if (!Rules.bundle(bag)) return PackAdapters.open(p, bag);
        return new Bags.Storage() {
            final ListTag items = bag.getOrCreateTag().getList("Items", 10);

            public int size() {
                return items.size();
            }

            public ItemStack get(int i) {
                return ItemStack.of(items.getCompound(i));
            }

            public ItemStack take(int i, int n) {
                ItemStack s = get(i), cargo = s.split(n);
                if (s.isEmpty()) items.remove(i);
                else items.set(i, s.save(new CompoundTag()));
                return cargo;
            }

            int weight(ItemStack s) {
                // Refuse ambiguous weights (nested bundles, occupied hives or modded stacks).
                if (s.isEmpty()
                        || Rules.bundle(s)
                        || s.getTagElement("BlockEntityTag") != null
                        || s.getMaxStackSize() < 1
                        || s.getMaxStackSize() > 64) return 65;
                return s.getCount() * (64 / s.getMaxStackSize());
            }

            public ItemStack put(int i, ItemStack s) {
                if (!s.getItem().canFitInsideContainerItems()) return s;
                int total = weight(s);
                for (int j = 0; j < size(); j++) total += weight(get(j));
                if (total > 64) return s;
                for (int j = 0; j < size(); j++) {
                    ItemStack old = get(j);
                    if (same(old, s) && old.getCount() + s.getCount() <= s.getMaxStackSize()) {
                        old.grow(s.getCount());
                        items.set(j, old.save(new CompoundTag()));
                        return ItemStack.EMPTY;
                    }
                }
                items.add(Math.min(i, size()), s.save(new CompoundTag()));
                bag.getOrCreateTag().put("Items", items);
                return ItemStack.EMPTY;
            }
        };
    }
}
