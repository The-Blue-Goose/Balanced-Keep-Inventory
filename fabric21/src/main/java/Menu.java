package dev.balanced;
import com.terraformersmc.modmenu.api.*;
public class Menu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return Editor::new; }
}
