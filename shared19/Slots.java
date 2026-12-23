package dev.balanced;

import java.lang.reflect.*;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class Slots {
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
            if (r.backpackRule == Rules.Backpack.DROP || !r.drop.isEmpty())
                add.invoke(event,(Predicate<ItemStack>)(s -> !s.isEmpty() && r.forcedDrop(s) && !r.delegated(s)
                    && !(r.vanishing && Version.vanishes(s))),rule.getField("ALWAYS_DROP").get(null));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { System.err.println("[BalancedKeep] "+ex); }
    }
}
