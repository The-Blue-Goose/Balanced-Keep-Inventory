package dev.balanced;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.server.level.ServerPlayer;
@Mod("balancedkeep")
public class Balanced {
    private static class Client {
        static void register() {
            net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(
                net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory(
                    (mc,parent) -> new Editor(parent)));
        }
    }
    public Balanced() {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) Client.register();
        try {
            var type = Class.forName("top.theillusivec4.curios.api.event.DropRulesEvent",false,
                Balanced.class.getClassLoader()).asSubclass(LivingEvent.class);
            MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGH, false, type, event -> {
                if (event.getEntity() instanceof ServerPlayer player) Slots.curios(event,player);
            });
        } catch (ClassNotFoundException absent) {
            // Curios is optional.
        } catch (LinkageError | RuntimeException ex) {
            System.err.println("[BalancedKeep] Curios integration unavailable: "+ex);
        }
    }
}
