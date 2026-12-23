package dev.balanced;

import net.minecraft.core.component.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.*;

import java.util.*;

final class BagStorage {
    static String read(ItemStack s, String key) {
        var data = s.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getString(key);
    }

    static void mark(ItemStack s, String key, String value) {
        CustomData.update(
                DataComponents.CUSTOM_DATA,
                s,
                t -> {
                    if (value.isEmpty()) t.remove(key);
                    else t.putString(key, value);
                });
    }

    static boolean same(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameComponents(a, b);
    }

    @SuppressWarnings("unchecked")
    static Bags.Storage open(ServerPlayer p, ItemStack bag) throws ReflectiveOperationException {
        if (Rules.shulker(bag)) {
            // Preserve sparse slot numbers. Never flatten modded boxes into 27 slots.
            if (bag.has(DataComponents.CONTAINER_LOOT)) return null;
            var contents = bag.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            var items = net.minecraft.core.NonNullList.withSize(256, ItemStack.EMPTY);
            contents.copyInto(items);
            for (int i = 27; i < items.size(); i++) if (!items.get(i).isEmpty()) return null;
            var inventory = new SimpleContainer(27);
            for (int i = 0; i < 27; i++) {
                ItemStack stack = items.get(i);
                if (stack.getCount() > inventory.getMaxStackSize() || stack.getCount() > stack.getMaxStackSize()) return null;
                inventory.setItem(i, stack);
            }
            return new PackAdapters.Local(inventory) {
                void save() {
                    for (int i = 0; i < size(); i++) items.set(i, get(i));
                    bag.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items.subList(0, 27)));
                }
            };
        }
        if (Rules.bundle(bag))
            return new Bags.Storage() {
                List<ItemStack> items =
                        new ArrayList<>(
                                bag.getOrDefault(
                                                DataComponents.BUNDLE_CONTENTS,
                                                BundleContents.EMPTY)
                                        .itemCopyStream()
                                        .toList());

                public int size() {
                    return items.size();
                }

                public ItemStack get(int i) {
                    return items.get(i);
                }

                private boolean commit(List<ItemStack> next) {
                    var builder = new BundleContents.Mutable(BundleContents.EMPTY);
                    for (int j = next.size() - 1; j >= 0; j--) {
                        ItemStack s = next.get(j);
                        if (!s.isEmpty() && builder.tryInsert(s.copy()) != s.getCount())
                            return false;
                    }
                    bag.set(DataComponents.BUNDLE_CONTENTS, builder.toImmutable());
                    items = next;
                    return true;
                }

                public ItemStack take(int i, int n) {
                    var next = new ArrayList<>(items);
                    ItemStack rest = get(i).copy(), cargo = rest.split(n);
                    next.set(i, rest);
                    return commit(next) ? cargo : ItemStack.EMPTY;
                }

                public ItemStack put(int i, ItemStack s) {
                    var next = new ArrayList<>(items);
                    next.add(Math.min(i, size()), s.copy());
                    return commit(next) ? ItemStack.EMPTY : s;
                }
            };
        if (Bags.namespace(bag).equals("inmis")) {
            var type =
                    (DataComponentType<Object>)
                            Class.forName("draylar.inmis.Inmis")
                                    .getField("BACKPACK_COMPONENT")
                                    .get(null);
            Object data = bag.get(type);
            if (data == null) return null;
            var ctor = data.getClass().getConstructor(SimpleContainer.class);
            var inventory =
                    (SimpleContainer) data.getClass().getMethod("getSimpleInventory").invoke(data);
            return new PackAdapters.Local(inventory) {
                void save() throws ReflectiveOperationException {
                    bag.set(type, ctor.newInstance(inv));
                }
            };
        }
        return PackAdapters.open(p, bag);
    }
}
