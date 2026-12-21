package dev.balanced;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.minecraft.server.level.ServerPlayer;
@Mod("balancedkeep")
public class Balanced {
    private static class Client {
        static void register(net.neoforged.fml.ModContainer container) {
            container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                (net.neoforged.neoforge.client.gui.IConfigScreenFactory) (mod, parent) -> new Editor(parent));
        }
    }
    public Balanced(net.neoforged.fml.ModContainer container) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) Client.register(container);
        try {
            var type = Class.forName("top.theillusivec4.curios.api.event.DropRulesEvent",false,
                Balanced.class.getClassLoader()).asSubclass(LivingEvent.class);
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, false, type, event -> {
                if (event.getEntity() instanceof ServerPlayer player) Slots.curios(event,player);
            });
        } catch (ClassNotFoundException absent) {
            // Curios is optional.
        } catch (LinkageError | RuntimeException ex) {
            System.err.println("[BalancedKeep] Curios integration unavailable: "+ex);
        }
    }
}
