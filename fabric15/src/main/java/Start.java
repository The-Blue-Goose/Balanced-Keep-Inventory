package dev.balanced;
public final class Start implements net.fabricmc.api.ModInitializer {
    @Override public void onInitialize() {
        if (!Legacy.INSTANCE.enabled) System.out.println("[BalancedKeep] Disabled");
    }
}
