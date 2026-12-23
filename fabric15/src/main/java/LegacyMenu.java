package dev.balanced;

import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;

/** Loaded exclusively by Mod Menu's optional client entrypoint. */
public final class LegacyMenu implements ModMenuApi {
    @Override public String getModId() { return "balancedkeep"; }
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return LegacyScreen::new;
    }
}
