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
        click(screen,"Split");
        assertFalse(screen.children().stream().anyMatch(EditBox.class::isInstance));
        click(screen,"Off");
        EditBox pct=screen.children().stream().filter(EditBox.class::isInstance)
            .map(EditBox.class::cast).findFirst().orElseThrow();
        pct.setValue("101");
        click(screen,"Save");
        assertEquals("false",Rules.read(file).getProperty("splitEnabled"));
        pct.setValue("51");
        click(screen,"Save");
        assertEquals("false",Rules.read(file).getProperty("splitEnabled"));
        pct.setValue("40");
        click(screen,"Even");
        click(screen,"Bags");
        click(screen,"On");
        click(screen,"Cargo");
        var rates=screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).toList();
        assertEquals(3,rates.size());
        for(var rate:rates) { assertEquals("50",rate.getValue()); rate.setValue("0"); }
        click(screen,"Bags");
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
        click(screen,"Tax");
        var fields=screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).toList();
        assertEquals(3,fields.size());
        assertFalse(fields.get(1).visible);
        assertFalse(fields.get(2).visible);
        fields.get(0).setValue("4");
        assertTrue(fields.get(1).visible);
        assertTrue(fields.get(2).visible);
        fields.get(2).setValue("1500");
        click(screen,"On");
        assertFalse(fields.get(2).visible);
        click(screen,"Off");
        assertTrue(fields.get(2).visible);
        fields.get(1).setValue("0");
        assertFalse(fields.get(2).visible);
        fields.get(1).setValue("50");
        assertTrue(fields.get(2).visible);
        click(screen,"Death");
        click(screen,"Save");
        assertEquals("1500",Rules.read(file).getProperty("minimumDurability"));
        assertEquals("50",Rules.read(file).getProperty("wearCoveragePercent"));
        assertEquals("minecraft:apple",Rules.read(file).getProperty("alwaysKeep"));
        assertEquals("false",Rules.read(file).getProperty("commandsEnabled"));
        assertEquals("40",Rules.read(file).getProperty("minKeepPercent"));
        assertEquals("50",Rules.read(file).getProperty("maxKeepPercent"));
        assertEquals("RANDOM",Rules.read(file).getProperty("splitMode"));
        assertEquals("KEEP",Rules.read(file).getProperty("backpackRule"));
        Files.writeString(file,Rules.DEFAULTS);
    }

    @Test void dependencies() {
        var p=Rules.defaults();
        for(String k:java.util.List.of("percent","toolItems","armorItems","backpackItems","minimumDurability"))
            assertFalse(Editor.visible(p,k,true));
        assertTrue(Editor.visible(p,"dropContainersIntact",true));
        for(String k:java.util.List.of("backpackRule","shulkerRule","bundleRule","refillBags","bundleDropPercent","backpackDropPercent","shulkerDropPercent"))
            assertFalse(Editor.visible(p,k,true));
        p.setProperty("dropContainersIntact","false");
        assertTrue(Editor.visible(p,"refillBags",true));
        for(String k:java.util.List.of("bundleDropPercent","backpackDropPercent","shulkerDropPercent")) p.setProperty(k,"0");
        p.setProperty("experience","CUSTOM");
        p.setProperty("mode","TOOLS_ARMOR");
        p.setProperty("backpackRule","DROP");
        for(String k:java.util.List.of("percent","toolItems","armorItems","backpackItems"))
            assertTrue(Editor.visible(p,k,true));
        p.setProperty("mode","ALL");
        assertFalse(Editor.visible(p,"splitEnabled",true));
        assertFalse(Editor.visible(p,"splitMode",true));
        p.setProperty("bundleDropPercent","40-60");
        assertTrue(Editor.visible(p,"splitRounding",true));
        p.setProperty("bundleRule","DROP");
        assertFalse(Editor.visible(p,"bundleRule",true));
        assertTrue(Editor.visible(p,"splitRounding",true));
        p.setProperty("bundleDropPercent","0");
        assertTrue(Editor.visible(p,"bundleRule",true));
        assertFalse(Editor.visible(p,"splitRounding",true));
        p.setProperty("mode","DURABILITY");
        assertFalse(Editor.visible(p,"minKeepPercent",true));
        p.setProperty("splitEnabled","true");
        assertTrue(Editor.visible(p,"minKeepPercent",true));
        assertTrue(Editor.visible(p,"splitMode",true));
        p.setProperty("minKeepPercent","100");
        p.setProperty("maxKeepPercent","100");
        assertFalse(Editor.visible(p,"splitMode",true));
        p.setProperty("enabled","false");
        for(String k:p.stringPropertyNames()) assertEquals(k.equals("enabled"),Editor.visible(p,k,false));
        assertTrue(Editor.visible(p,"commandsEnabled",true));
    }
}
