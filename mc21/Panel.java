package dev.balanced;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
abstract class Panel extends Screen {
    Panel(Component title) { super(title); }
    // 1.21 renders its default background inside Screen.render, over our panel.
    @Override public void renderBackground(net.minecraft.client.gui.GuiGraphics g,int x,int y,float delta) {}
}
