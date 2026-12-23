package dev.balanced;

import java.lang.reflect.*;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class Slots {
    // Read live equipped stacks only. Optional bridges can expose the same stack twice.
    static java.util.Set<ItemStack> equipped(ServerPlayer player) {
        var items=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<ItemStack,Boolean>());
        try {
            var api=Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Object cap=api.getMethod("getCuriosInventory",net.minecraft.world.entity.LivingEntity.class).invoke(null,player);
            Object owner=cap instanceof java.util.Optional<?> o ? o.orElse(null)
                : ((java.util.Optional<?>)cap.getClass().getMethod("resolve").invoke(cap)).orElse(null);
            if(owner!=null) {
                Object h=owner.getClass().getMethod("getEquippedCurios").invoke(owner);
                var type=h.getClass();
                while(!Modifier.isPublic(type.getModifiers())) type=type.getSuperclass();
                int size=(int)type.getMethod("getSlots").invoke(h);
                Method get=type.getMethod("getStackInSlot",int.class);
                for(int i=0;i<size;i++) items.add((ItemStack)get.invoke(h,i));
            }
        } catch(ReflectiveOperationException | RuntimeException | LinkageError unavailable) {}
        try {
            var api=Class.forName("dev.emi.trinkets.api.TrinketsApi");
            var cap=(java.util.Optional<?>)api.getMethod("getTrinketComponent",net.minecraft.world.entity.LivingEntity.class).invoke(null,player);
            if(cap.isPresent()) {
                var groups=(java.util.Map<?,?>)cap.get().getClass().getMethod("getInventory").invoke(cap.get());
                for(Object group:groups.values()) for(Object entry:((java.util.Map<?,?>)group).values())
                    if(entry instanceof net.minecraft.world.Container c)
                        for(int i=0;i<c.getContainerSize();i++) items.add(c.getItem(i));
            }
        } catch(ReflectiveOperationException | RuntimeException | LinkageError unavailable) {}
        try {
            var api=Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Object cap=api.getMethod("get",net.minecraft.world.entity.LivingEntity.class).invoke(null,player);
            if(cap!=null) for(Object entry:(Iterable<?>)api.getMethod("getAllEquipped").invoke(cap))
                items.add((ItemStack)entry.getClass().getMethod("stack").invoke(entry));
        } catch(ReflectiveOperationException | RuntimeException | LinkageError unavailable) {}
        items.remove(null);
        items.remove(ItemStack.EMPTY);
        return items;
    }
    private static boolean started;
    public static synchronized void init() {
        if (started) return;
        started = true;
        register("dev.emi.trinkets.api.event.TrinketDropCallback",false);
        register("io.wispforest.accessories.api.events.OnDropCallback",true);
    }
    private static void register(String name, boolean accessory) {
        try {
            Class<?> api = Class.forName(name);
            Object event = api.getField("EVENT").get(null);
            Method entity = accessory ? Class.forName("io.wispforest.accessories.api.slot.SlotReference").getMethod("entity") : null;
            Method callback = java.util.Arrays.stream(api.getMethods())
                .filter(m -> Modifier.isAbstract(m.getModifiers()) && m.getParameterCount()==4
                        && m.getParameterTypes()[1]==ItemStack.class && m.getReturnType()==m.getParameterTypes()[0])
                .findFirst().orElseThrow(()->new NoSuchMethodException(name));
            Object keep = callback.getReturnType().getField("KEEP").get(null);
            Object drop = callback.getReturnType().getField("DROP").get(null);
            Object listener = Proxy.newProxyInstance(api.getClassLoader(),new Class[]{api},(proxy,m,args)-> {
                if (m.getDeclaringClass()==Object.class) return switch(m.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> "BalancedKeep " + name;
                };
                if (!callback.equals(m)) {
                    if (m.isDefault()) return InvocationHandler.invokeDefault(proxy,m,args);
                    return null;
                }
                Object wearer;
                try { wearer = accessory ? entity.invoke(args[2]) : args[3]; }
                catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return args[0]; }
                if (wearer instanceof ServerPlayer p && args[1] instanceof ItemStack stack) {
                    Rules r = Rules.forPlayer(p);
                    if (r != null && !stack.isEmpty()) {
                        if (r.decision(stack,-1) == 1) return keep;
                        if (r.forcedDrop(stack) && !r.delegated(stack) && !(r.vanishing && Version.vanishes(stack)))
                            return drop;
                    }
                }
                return args[0];
            });
            api.getField("EVENT").getType().getMethod("register",Object.class).invoke(event,listener);
            System.out.println("[BalancedKeep] Registered "+name);
        } catch (ClassNotFoundException absent) {
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { System.err.println("[BalancedKeep] "+ex); }
    }
    public static void curios(Object event, ServerPlayer p) {
        try {
            Rules r = Rules.forPlayer(p);
            if (r == null) return;
            Class<?> rule = Class.forName("top.theillusivec4.curios.api.type.capability.ICurio$DropRule");
            Method add = event.getClass().getMethod("addOverride",Predicate.class,rule);
            add.invoke(event,(Predicate<ItemStack>)(s -> r.decision(s,-1) == 1),rule.getField("ALWAYS_KEEP").get(null));
            if (r.bundleRule == Rules.Backpack.DROP || r.backpackRule == Rules.Backpack.DROP || !r.drop.isEmpty())
                add.invoke(event,(Predicate<ItemStack>)(s -> !s.isEmpty() && r.forcedDrop(s) && !r.delegated(s)
                    && !(r.vanishing && Version.vanishes(s))),rule.getField("ALWAYS_DROP").get(null));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { System.err.println("[BalancedKeep] "+ex); }
    }
}
