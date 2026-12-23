package dev.balanced;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import java.util.*;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.suggestion.*;
import com.mojang.brigadier.context.CommandContext;
import java.util.concurrent.CompletableFuture;
import static net.minecraft.commands.Commands.*;

public class Admin {
    private static List<String> options(String key) {
        return switch(key) {
            case "soulboundEnchantments" -> List.of("*:soulbound,*:soul_bound","-");
            case "mode" -> Arrays.stream(Policy.Mode.values()).map(Enum::name).toList();
            case "experience" -> Arrays.stream(Policy.XP.values()).map(Enum::name).toList();
            case "splitMode" -> List.of("EVEN","RANDOM");
            case "splitRounding" -> List.of("RANDOM","UP","DOWN");
            case "backpackRule","bundleRule","shulkerRule" -> List.of("NONE","KEEP","DROP");
            case "minimumDurability" -> List.of("1","2","5","10","25","50");
            case "backpackDropPercent","bundleDropPercent","shulkerDropPercent" -> List.of("0","25","40-60","50","75","100");
            case "percent","minKeepPercent","maxKeepPercent","extraKeepPercent","wearPercent","wearCoveragePercent" -> List.of("0","10","25","50","75","100");
            default -> List.of("true","false");
        };
    }
    private static final com.mojang.brigadier.Command<CommandSourceStack> STATUS =
        c -> run(c.getSource(),"status","");
    private static final ThreadLocal<Boolean> SYNCING = new ThreadLocal<>();
    public static void beginSync() { SYNCING.set(true); }
    public static void endSync() { SYNCING.remove(); }

    public static void aliases(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = dispatcher.getRoot().getChild("keepinv");
        if (root == null || root.getCommand() != STATUS) return;
        for (String name : List.of("KeepInv","betterkeepinv","betterkeepinventory","bki")) {
            if (dispatcher.getRoot().getChild(name) != null) continue;
            // Exclude aliases from both the client tree and direct Brigadier completions.
            dispatcher.getRoot().addChild(new LiteralCommandNode<CommandSourceStack>(
                name, STATUS, s -> SYNCING.get() == null && root.canUse(s), root, null, false) {
                @Override public CompletableFuture<Suggestions> listSuggestions(
                        CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
                    return Suggestions.empty();
                }
            });
        }
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        try {
            if (!Boolean.parseBoolean(Rules.read(Rules.path(null)).getProperty("commandsEnabled").trim())) return;
        } catch (Exception e) {
            System.err.println("[BalancedKeep] Commands unavailable: "+e);
            return;
        }
        if (dispatcher.getRoot().getChild("keepinv") != null) return;
        var root = literal("keepinv").requires(s -> s.hasPermission(2))
            .executes(STATUS)
            .then(literal("reload").executes(c -> run(c.getSource(),"reload","")));
        for (String op : List.of("keep","drop","reset")) {
            root.then(literal(op).then(argument("id",StringArgumentType.greedyString())
                .suggests((c,b)->SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(),b))
                .executes(c->run(c.getSource(),op,StringArgumentType.getString(c,"id")))));
        }
        var set = literal("set");
        var keys = new TreeSet<>(Rules.defaults().stringPropertyNames());
        keys.add("extraKeepPercent"); // Compatibility with existing pack scripts.
        for (String key : keys) {
            boolean list = key.endsWith("Items") || key.startsWith("always") || key.equals("itemWhitelist");
            set.then(literal(key).then(argument("value",StringArgumentType.greedyString())
                .suggests((c,b)->list ? SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(),b)
                                      : SharedSuggestionProvider.suggest(options(key),b))
                .executes(c->run(c.getSource(),key,StringArgumentType.getString(c,"value").trim()))));
        }
        dispatcher.register(root.then(set));
        aliases(dispatcher);
    }
    static int run(CommandSourceStack source,String op,String value) {
        try {
            var server = source.getServer();
            if (!op.equals("status")) Rules.reload(server);
            var r = Rules.get(server);
            if (r == null) throw new IllegalStateException("Check balancedkeep.properties and run /keepinv reload");
            if (!value.isEmpty()) {
                Properties next = (Properties)r.props.clone();
                if (Set.of("keep","drop","reset").contains(op)) {
                    if (BuiltInRegistries.ITEM.keySet().stream().noneMatch(k->k.toString().equals(value)))
                        throw new IllegalArgumentException("Unknown item "+value);
                    if (op.equals("reset") && r.whitelist.contains(value)) {
                        Set<String> ids = new TreeSet<>(r.whitelist);
                        ids.remove(value);
                        next.setProperty("itemWhitelist",String.join(",",ids));
                    }
                    for (String key : List.of("alwaysKeep","alwaysDrop")) {
                        Set<String> ids = new TreeSet<>(key.equals("alwaysKeep") ? r.keep : r.drop);
                        ids.remove(value);
                        if (key.equals("alwaysKeep") ? op.equals("keep") : op.equals("drop")) ids.add(value);
                        next.setProperty(key,String.join(",",ids));
                    }
                } else if (op.equals("extraKeepPercent")) {
                    int fixed = Integer.parseInt(value);
                    if (fixed < 0 || fixed > 100) throw new IllegalArgumentException("Expected 0–100");
                    next.setProperty("splitEnabled", Boolean.toString(fixed > 0));
                    if (fixed > 0) {
                        next.setProperty("minKeepPercent", value);
                        next.setProperty("maxKeepPercent", value);
                    }
                } else next.setProperty(op,value.equals("-") ? "" : value);
                Rules.save(r.file,next);
                Rules.reload(server);
            }
            var active = Rules.get(server);
            boolean vanilla = server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);
            source.sendSuccess(()->Component.literal("Balanced Keep Inventory "+op+" "+value+
                " | enabled="+active.enabled+" | "+active.mode+" | split="+active.split.description()+" | XP "+active.xp+
                " | backpacks="+active.backpackRule+" | accessories="+active.accessories+
                (vanilla ? " | Overridden by vanilla keepInventory" : "")),false);
            return 1;
        } catch (Exception ex) { source.sendFailure(Component.literal(ex.toString())); return 0; }
    }
}
