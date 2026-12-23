package dev.balanced;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminTest {
    @Test void registration(@TempDir Path world) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Path file=Rules.path(null);
        String previous=Files.readString(file);
        try {
            Files.writeString(file,"enabled=true\n");
            var server=mock(MinecraftServer.class);
            when(server.getWorldPath(any())).thenReturn(world);
            when(server.getGameRules()).thenReturn(new GameRules());
            var op=mock(CommandSourceStack.class);
            when(op.getServer()).thenReturn(server);
            when(op.hasPermission(2)).thenReturn(true);
            var user=mock(CommandSourceStack.class);
            var d=new CommandDispatcher<CommandSourceStack>();
            Admin.register(d);
            var names=List.of("keepinv","KeepInv","betterkeepinv","betterkeepinventory","bki");
            var suggestions=d.getCompletionSuggestions(d.parse("",op)).join().getList();
            assertEquals(List.of("keepinv"),suggestions.stream().map(x->x.getText()).toList());
            assertNull(d.getRoot().getChild("keepinv").getChild("set").getChild("commandsEnabled"));
            for (String name:names) {
                assertEquals(1,d.execute(name,op));
                assertEquals(1,d.execute(name+" set extraKeepPercent 50",op));
                assertThrows(CommandSyntaxException.class,()->d.execute(name+" reload",user));
                Admin.beginSync();
                try { assertEquals(name.equals("keepinv"),d.getRoot().getChild(name).canUse(op)); }
                finally { Admin.endSync(); }
            }
            Files.writeString(file,"commandsEnabled=false\n");
            var disabled=new CommandDispatcher<CommandSourceStack>();
            Admin.register(disabled);
            assertTrue(disabled.getRoot().getChildren().isEmpty());
            assertTrue(disabled.getCompletionSuggestions(disabled.parse("",op)).join().isEmpty());
            for (String name:names)
                assertThrows(CommandSyntaxException.class,()->disabled.execute(name+" reload",op));
            assertEquals(50,Rules.get(server).split.roll(new java.util.Random()));
            assertEquals(1,d.execute("keepinv set minKeepPercent 40",op));
            assertEquals(1,d.execute("keepinv set maxKeepPercent 60",op));
            assertEquals(1,d.execute("keepinv set splitMode RANDOM",op));
            assertEquals(1,d.execute("keepinv set splitRounding DOWN",op));
            assertEquals("40-60% RANDOM DOWN",Rules.get(server).split.description());
            assertEquals(0,d.execute("keepinv set minKeepPercent 61",op));
            assertEquals("40-60% RANDOM DOWN",Rules.get(server).split.description());
        } finally { Files.writeString(file,previous); }
    }
}
