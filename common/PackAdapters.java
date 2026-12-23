package dev.balanced;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.*;

/** Only the mod's cargo handler, never its upgrade, crafting, cosmetic or tank slots. */
final class PackAdapters {
    static Bags.Storage open(ServerPlayer p, ItemStack bag) throws ReflectiveOperationException {
        String ns = Bags.namespace(bag);
        if (ns.equals("usefulbackpacks")) {
            var type = bag.getItem().getClass();
            var save = type.getMethod("saveInventory", SimpleContainer.class, ItemStack.class);
            var inv =
                    (SimpleContainer)
                            type.getMethod("getInventory", ServerPlayer.class, ItemStack.class)
                                    .invoke(bag.getItem(), p, bag);
            return new Local(inv) {
                void save() throws ReflectiveOperationException {
                    save.invoke(bag.getItem(), inv, bag);
                }
            };
        }
        boolean soph = ns.equals("sophisticatedbackpacks");
        if (!soph && !ns.equals("travelersbackpack")) return null;
        Class<?> type =
                Class.forName(
                        soph
                                ? "net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper"
                                : "com.tiviacz.travelersbackpack.inventory.BackpackWrapper");
        Object wrapper;
        try {
            wrapper = type.getMethod("fromStack", ItemStack.class).invoke(null, bag);
        } catch (NoSuchMethodException older) {
            wrapper = type.getConstructor(ItemStack.class).newInstance(bag);
        }
        Object h = type.getMethod(soph ? "getInventoryHandler" : "getStorage").invoke(wrapper);
        if (h == null) return null;
        Class<?> api = h.getClass();
        while (!Modifier.isPublic(api.getModifiers())) api = api.getSuperclass();
        int size = (int) api.getMethod("getSlots").invoke(h);
        Method read = api.getMethod("getStackInSlot", int.class);
        Method extract = api.getMethod("extractItem", int.class, int.class, boolean.class);
        Method insert = api.getMethod("insertItem", int.class, ItemStack.class, boolean.class);
        return new Bags.Storage() {
            public int size() {
                return size;
            }

            public ItemStack get(int i) throws ReflectiveOperationException {
                return (ItemStack) read.invoke(h, i);
            }

            public ItemStack take(int i, int n) throws ReflectiveOperationException {
                return (ItemStack) extract.invoke(h, i, n, false);
            }

            public ItemStack put(int i, ItemStack s) throws ReflectiveOperationException {
                if (i >= size || !((ItemStack) insert.invoke(h, i, s.copy(), true)).isEmpty())
                    return s;
                return (ItemStack) insert.invoke(h, i, s.copy(), false);
            }
        };
    }

    abstract static class Local implements Bags.Storage {
        final SimpleContainer inv;

        Local(SimpleContainer inv) {
            this.inv = inv;
        }

        abstract void save() throws ReflectiveOperationException;

        public int size() {
            return inv.getContainerSize();
        }

        public ItemStack get(int i) {
            return inv.getItem(i);
        }

        public ItemStack take(int i, int n) throws ReflectiveOperationException {
            ItemStack s = inv.removeItem(i, n);
            if (!s.isEmpty()) save();
            return s;
        }

        public ItemStack put(int i, ItemStack s) throws ReflectiveOperationException {
            if (i >= size() || !inv.canPlaceItem(i, s)) return s;
            ItemStack old = get(i);
            if (!old.isEmpty() && !BagStorage.same(old, s)
                    || old.getCount() + s.getCount() > s.getMaxStackSize()) return s;
            ItemStack next = s.copy();
            next.grow(old.getCount());
            inv.setItem(i, next);
            save();
            return ItemStack.EMPTY;
        }
    }
}
