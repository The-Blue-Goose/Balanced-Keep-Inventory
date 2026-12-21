package dev.balanced;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import java.util.*;
import static net.minecraft.commands.Commands.*;

public class Admin {
    private static List<String> options(String key) {
        return switch(key) {
            case "mode" -> Arrays.stream(Policy.Mode.values()).map(Enum::name).toList();
            case "experience" -> Arrays.stream(Policy.XP.values()).map(Enum::name).toList();
            case "backpackRule" -> List.of("NONE","KEEP","DROP");
            case "percent","extraKeepPercent","wearPercent" -> List.of("0","10","25","50","75","100");
            default -> List.of("true","false");
        };
    }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = literal("bki").requires(s -> s.hasPermission(2))
            .executes(c -> run(c.getSource(),"status",""))
            .then(literal("reload").executes(c -> run(c.getSource(),"reload","")));
        for (String op : List.of("keep","drop","reset")) {
            root.then(literal(op).then(argument("id",StringArgumentType.greedyString())
                .suggests((c,b)->SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(),b))
                .executes(c->run(c.getSource(),op,StringArgumentType.getString(c,"id")))));
        }
        var set = literal("set");
        for (String key : Rules.defaults().stringPropertyNames()) {
            boolean list = key.endsWith("Items") || key.startsWith("always");
            set.then(literal(key).then(argument("value",StringArgumentType.greedyString())
                .suggests((c,b)->list ? SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(),b)
                                      : SharedSuggestionProvider.suggest(options(key),b))
                .executes(c->run(c.getSource(),key,StringArgumentType.getString(c,"value").trim()))));
        }
        dispatcher.register(root.then(set));
    }
    static int run(CommandSourceStack source,String op,String value) {
        try {
            var server = source.getServer();
            if (!op.equals("status")) Rules.reload(server);
            var r = Rules.get(server);
            if (r == null) throw new IllegalStateException("Check balancedkeep.properties and run /bki reload");
            if (!value.isEmpty()) {
                Properties next = (Properties)r.props.clone();
                if (Set.of("keep","drop","reset").contains(op)) {
                    if (BuiltInRegistries.ITEM.keySet().stream().noneMatch(k->k.toString().equals(value)))
                        throw new IllegalArgumentException("Unknown item "+value);
                    for (String key : List.of("alwaysKeep","alwaysDrop")) {
                        Set<String> ids = new TreeSet<>(key.equals("alwaysKeep") ? r.keep : r.drop);
                        ids.remove(value);
                        if (key.equals("alwaysKeep") ? op.equals("keep") : op.equals("drop")) ids.add(value);
                        next.setProperty(key,String.join(",",ids));
                    }
                } else next.setProperty(op,value.equals("-") ? "" : value);
                Rules.save(r.file,next);
                Rules.reload(server);
            }
            var active = Rules.get(server);
            boolean vanilla = server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);
            source.sendSuccess(()->Component.literal("Balanced Keep Inventory "+op+" "+value+
                " | enabled="+active.enabled+" | "+active.mode+" + "+active.extra+"% | XP "+active.xp+
                " | backpacks="+active.backpackRule+" | accessories="+active.accessories+
                (vanilla ? " | Overridden by vanilla keepInventory" : "")),false);
            return 1;
        } catch (Exception ex) { source.sendFailure(Component.literal(ex.toString())); return 0; }
    }
}
