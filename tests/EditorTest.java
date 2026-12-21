package dev.balanced;
import java.nio.file.*;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class EditorTest {
    static void click(Screen screen,String label) {
        screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
            .filter(b->b.getMessage().getString().equals(label)).findFirst().orElseThrow().onPress();
    }
    @Test void editDefaults() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Minecraft mc=mock(Minecraft.class);
        Editor screen=new Editor(null);
        var field=Screen.class.getDeclaredField("minecraft");
        field.setAccessible(true);
        field.set(screen,mc);
        screen.width=320; screen.height=240;
        Path file=Rules.path(null);
        Files.writeString(file,Rules.DEFAULTS);
        screen.init();
        EditBox pct=screen.children().stream().filter(EditBox.class::isInstance)
            .map(EditBox.class::cast).findFirst().orElseThrow();
        pct.setValue("101");
        click(screen,"Save");
        assertEquals("0",Rules.read(file).getProperty("extraKeepPercent"));
        pct.setValue("50");
        click(screen,"Slots");
        click(screen,"None");
        click(screen,"Items");
        click(screen,"On");
        click(screen,"Pick");
        var destination=org.mockito.ArgumentCaptor.forClass(Screen.class);
        verify(mc).setScreen(destination.capture());
        Picker picker=(Picker)destination.getValue();
        field.set(picker,mc);
        picker.width=320; picker.height=240;
        picker.init();
        EditBox search=picker.children().stream().filter(EditBox.class::isInstance)
            .map(EditBox.class::cast).findFirst().orElseThrow();
        search.setValue("minecraft:apple");
        click(picker,"[ ]  minecraft:apple");
        click(picker,"Apply");
        click(screen,"Gear");
        click(screen,"Death");
        click(screen,"Save");
        assertEquals("minecraft:apple",Rules.read(file).getProperty("alwaysKeep"));
        assertEquals("false",Rules.read(file).getProperty("commandsEnabled"));
        assertEquals("50",Rules.read(file).getProperty("extraKeepPercent"));
        assertEquals("KEEP",Rules.read(file).getProperty("backpackRule"));
        Files.writeString(file,Rules.DEFAULTS);
    }
}
