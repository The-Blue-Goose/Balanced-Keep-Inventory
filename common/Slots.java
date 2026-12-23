package dev.balanced;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Predicate;

public final class Slots {
    // Resolve each optional API once, only when cargo rules actually require a slot lookup.
    private static class Equipment {
        static final Method CURIOS =
                lookup("top.theillusivec4.curios.api.CuriosApi", "getCuriosInventory");
        static final Method TRINKETS =
                lookup("dev.emi.trinkets.api.TrinketsApi", "getTrinketComponent");
        static final Method ACCESSORIES =
                lookup("io.wispforest.accessories.api.AccessoriesCapability", "get");

        private static Method lookup(String api, String method) {
            try {
                return Class.forName(api, false, Slots.class.getClassLoader())
                        .getMethod(method, LivingEntity.class);
            } catch (ReflectiveOperationException | LinkageError | SecurityException unavailable) {
                return null;
            }
        }
    }

    // Bridges can expose a single live stack through multiple APIs.
    static Set<ItemStack> equipped(ServerPlayer player) {
        if (Equipment.CURIOS == null
                && Equipment.TRINKETS == null
                && Equipment.ACCESSORIES == null) {
            return Collections.emptySet();
        }
        Set<ItemStack> items = Collections.newSetFromMap(new IdentityHashMap<>());
        collect(Equipment.CURIOS, player, items);
        collect(Equipment.TRINKETS, player, items);
        collect(Equipment.ACCESSORIES, player, items);
        items.remove(null);
        items.remove(ItemStack.EMPTY);
        return items;
    }

    private static void collect(Method api, ServerPlayer player, Set<ItemStack> items) {
        if (api == null) return;
        try {
            Object cap = api.invoke(null, player);
            if (cap == null) return;
            if (api == Equipment.CURIOS) {
                // Older Forge releases return LazyOptional.
                Optional<?> owner =
                        cap instanceof Optional<?> o
                                ? o
                                : (Optional<?>) cap.getClass().getMethod("resolve").invoke(cap);
                if (owner.isPresent()) collectCurios(owner.get(), items);
            } else if (api == Equipment.TRINKETS) {
                Optional<?> owner = (Optional<?>) cap;
                if (owner.isPresent()) collectTrinkets(owner.get(), items);
            } else {
                Method all = api.getDeclaringClass().getMethod("getAllEquipped");
                for (Object entry : (Iterable<?>) all.invoke(cap)) {
                    items.add((ItemStack) entry.getClass().getMethod("stack").invoke(entry));
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            // Leave inaccessible equipment to its owner and continue with the other APIs.
        }
    }

    private static void collectCurios(Object owner, Set<ItemStack> items)
            throws ReflectiveOperationException {
        Object handler = owner.getClass().getMethod("getEquippedCurios").invoke(owner);
        Class<?> type = handler.getClass();
        while (!Modifier.isPublic(type.getModifiers())) type = type.getSuperclass();
        int size = (int) type.getMethod("getSlots").invoke(handler);
        Method get = type.getMethod("getStackInSlot", int.class);
        for (int i = 0; i < size; i++) items.add((ItemStack) get.invoke(handler, i));
    }

    private static void collectTrinkets(Object owner, Set<ItemStack> items)
            throws ReflectiveOperationException {
        var groups = (Map<?, ?>) owner.getClass().getMethod("getInventory").invoke(owner);
        for (Object group : groups.values()) {
            for (Object entry : ((Map<?, ?>) group).values()) {
                if (entry instanceof Container c) {
                    for (int i = 0; i < c.getContainerSize(); i++) items.add(c.getItem(i));
                }
            }
        }
    }

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        register("dev.emi.trinkets.api.event.TrinketDropCallback", false);
        register("io.wispforest.accessories.api.events.OnDropCallback", true);
    }

    private static void register(String name, boolean accessory) {
        try {
            Class<?> api = Class.forName(name);
            Object event = api.getField("EVENT").get(null);
            Method entity =
                    accessory
                            ? Class.forName("io.wispforest.accessories.api.slot.SlotReference")
                                    .getMethod("entity")
                            : null;
            Method callback =
                    java.util.Arrays.stream(api.getMethods())
                            .filter(
                                    m ->
                                            Modifier.isAbstract(m.getModifiers())
                                                    && m.getParameterCount() == 4
                                                    && m.getParameterTypes()[1] == ItemStack.class
                                                    && m.getReturnType()
                                                            == m.getParameterTypes()[0])
                            .findFirst()
                            .orElseThrow(() -> new NoSuchMethodException(name));
            Object keep = callback.getReturnType().getField("KEEP").get(null);
            Object drop = callback.getReturnType().getField("DROP").get(null);
            Object listener =
                    Proxy.newProxyInstance(
                            api.getClassLoader(),
                            new Class[] {api},
                            (proxy, m, args) -> {
                                if (m.getDeclaringClass() == Object.class)
                                    return switch (m.getName()) {
                                        case "equals" -> proxy == args[0];
                                        case "hashCode" -> System.identityHashCode(proxy);
                                        default -> "BalancedKeep " + name;
                                    };
                                if (!callback.equals(m)) {
                                    if (m.isDefault())
                                        return InvocationHandler.invokeDefault(proxy, m, args);
                                    return null;
                                }
                                Object wearer;
                                try {
                                    wearer = accessory ? entity.invoke(args[2]) : args[3];
                                } catch (ReflectiveOperationException
                                        | RuntimeException
                                        | LinkageError e) {
                                    return args[0];
                                }
                                if (wearer instanceof ServerPlayer p
                                        && args[1] instanceof ItemStack stack) {
                                    Rules r = Rules.forPlayer(p);
                                    if (r != null && !stack.isEmpty()) {
                                        if (r.decision(stack, -1) == 1) return keep;
                                        if (r.forcedDrop(stack)
                                                && !r.delegated(stack)
                                                && !(r.vanishing && Version.vanishes(stack)))
                                            return drop;
                                    }
                                }
                                return args[0];
                            });
            api.getField("EVENT")
                    .getType()
                    .getMethod("register", Object.class)
                    .invoke(event, listener);
            System.out.println("[BalancedKeep] Registered " + name);
        } catch (ClassNotFoundException absent) {
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            System.err.println("[BalancedKeep] " + ex);
        }
    }

    public static void curios(Object event, ServerPlayer p) {
        try {
            Rules r = Rules.forPlayer(p);
            if (r == null) return;
            Class<?> rule =
                    Class.forName("top.theillusivec4.curios.api.type.capability.ICurio$DropRule");
            Method add = event.getClass().getMethod("addOverride", Predicate.class, rule);
            add.invoke(
                    event,
                    (Predicate<ItemStack>) (s -> r.decision(s, -1) == 1),
                    rule.getField("ALWAYS_KEEP").get(null));
            if (r.shulkerRule == Rules.Backpack.DROP || r.bundleRule == Rules.Backpack.DROP
                    || r.backpackRule == Rules.Backpack.DROP
                    || !r.drop.isEmpty())
                add.invoke(
                        event,
                        (Predicate<ItemStack>)
                                (s ->
                                        !s.isEmpty()
                                                && r.forcedDrop(s)
                                                && !r.delegated(s)
                                                && !(r.vanishing && Version.vanishes(s))),
                        rule.getField("ALWAYS_DROP").get(null));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            System.err.println("[BalancedKeep] " + ex);
        }
    }
}
