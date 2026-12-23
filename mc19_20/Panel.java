package dev.balanced;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class Panel extends Screen {
    Panel(Component title) {
        super(title);
    }
}
