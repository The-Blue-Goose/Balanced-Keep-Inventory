package dev.balanced;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static dev.balanced.Policy.*;

public final class Rules {
    private static java.lang.ref.WeakReference<MinecraftServer> current = new java.lang.ref.WeakReference<>(null);
    private static Rules active;
    static final String DEFAULTS = """
        # Copied once to each world's balancedkeep.properties
        enabled=true
        # Global only. Set in config/balancedkeep.properties before starting the server.
        commandsEnabled=true
        # ALL, DURABILITY, TOOLS_ARMOR, TOOLS, ARMOR, SPECIFIC, NONE
        mode=DURABILITY
        # FULL, PARTIAL (vanilla recoverable points), NONE (normal drops), CUSTOM
        experience=PARTIAL
        percent=50
        # Split only otherwise droppable items. Off keeps ordinary protections unchanged.
        splitEnabled=false
        # Min/max percent kept, 0-100 inclusive. Set both equal for a fixed rate.
        minKeepPercent=50
        maxKeepPercent=50
        # EVEN shares proportionally by stack. RANDOM draws individual items without replacement.
        splitMode=EVEN
        # Round the total kept by the player UP, DOWN or RANDOM (weighted by the fraction).
        splitRounding=RANDOM
        # NONE, KEEP, DROP
        # Drop portable containers with everything inside. Turn off for custom rules.
        dropContainersIntact=true
        backpackRule=NONE
        bundleRule=NONE
        shulkerRule=NONE
        # When intact drops are off, a positive rate keeps the container. Use 50 or 40-60.
        backpackDropPercent=50
        bundleDropPercent=50
        shulkerDropPercent=50
        refillBags=true
        backpackItems=#c:backpacks,#forge:backpacks,#travelersbackpack:custom_travelers_backpack,#usefulbackpacks:backpack
        keepAccessories=true
        # Preset protections and additive item whitelist. Comma-separated IDs, namespace:* or #tags
        alwaysKeep=
        itemWhitelist=
        alwaysDrop=
        toolItems=
        armorItems=
        keepHotbar=false
        keepOffhand=false
        keepWornArmor=false
        respectVanishing=true
        # Applied enchantments handled by their owning mod. Blank disables delegation.
        soulboundEnchantments=*:soulbound,*:soul_bound
        # Percent of maximum durability lost on retained damageable inventory items.
        wearPercent=0
        # Share of retained damageable items selected for the tax
        wearCoveragePercent=100
        protectFromBreaking=true
        # Remaining uses when protection is on. Never repairs gear.
        minimumDurability=2
        # Use normal vanilla death for direct player kills
        vanillaPvp=false
        """;
    enum Backpack { NONE, KEEP, DROP }
    final Backpack backpackRule, bundleRule, shulkerRule;
    // Bags have independent loss rates. A single value keeps existing configs valid.
    record DropRange(int low, int high) {
        DropRange {
            if (low < 0 || high > 100 || low > high) throw new IllegalArgumentException("Expected a bag drop rate or range from 0 to 100");
        }
        static DropRange parse(String value) {
            int dash = value.indexOf('-');
            int low = Integer.parseInt(dash < 0 ? value : value.substring(0,dash));
            return new DropRange(low, dash < 0 ? low : Integer.parseInt(value.substring(dash+1)));
        }
        int roll() {
            return low == high ? low : java.util.concurrent.ThreadLocalRandom.current().nextInt(low,high+1);
        }
    }
    final DropRange backpackDrop, bundleDrop, shulkerDrop;
    final boolean dropContainersIntact, refillBags;
    final Set<String> backpacks;
    public final ItemSplit split;
    final Path file;
    final Properties props = new Properties();
    final Mode mode;
    public final XP xp;
    public final int percent, wear, wearCoverage, wearFloor;
    final boolean enabled, accessories, hotbar, offhand, worn, vanishing, pvp;
    final Set<String> soulbound, keep, whitelist, drop, tools, armor;

    static Path path(MinecraftServer server) throws IOException {
        Path template = Path.of("config","balancedkeep.properties");
        Files.createDirectories(template.getParent());
        if (Files.notExists(template)) Files.writeString(template, DEFAULTS);
        if (server == null) return template;
        Path world = server.getWorldPath(LevelResource.ROOT).resolve("balancedkeep.properties");
        if (Files.notExists(world)) {
            String text = Files.readString(template);
            Files.writeString(world,text.replaceAll("(?m)^# Global only[.] Set in config/.*\\R?", "")
                .replaceAll("(?m)^commandsEnabled=.*\\R?", ""),StandardOpenOption.CREATE_NEW);
        }
        return world;
    }
    static Properties defaults() {
        Properties props = new Properties();
        try { props.load(new StringReader(DEFAULTS)); }
        catch (IOException impossible) { throw new AssertionError(impossible); }
        props.remove("commandsEnabled");
        return props;
    }
    static Properties read(Path file) throws IOException {
        Properties p = defaults();
        Properties saved = new Properties();
        try (Reader r = Files.newBufferedReader(file)) { saved.load(r); }
        ItemSplit.migrate(saved);
        // Files written before 0.2.11 used independent rules and zero for omitted rates.
        if (!saved.containsKey("dropContainersIntact")) {
            saved.setProperty("dropContainersIntact","false");
            for (String key : List.of("backpackDropPercent","bundleDropPercent","shulkerDropPercent"))
                saved.putIfAbsent(key,"0");
        }
        p.putAll(saved);
        if (file.equals(Path.of("config","balancedkeep.properties"))) p.putIfAbsent("commandsEnabled","true");
        return p;
    }
    static Rules save(Path file, Properties props) throws IOException {
        Rules validated = new Rules(file,props);
        Path tmp = Files.createTempFile(file.getParent(),"balancedkeep",".tmp");
        try {
            try (Writer out = Files.newBufferedWriter(tmp)) {
                props.store(out,"Balanced Keep Inventory | percentages 0-100 | lists: IDs, namespace:* or #tags");
            }
            try { Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
        return validated;
    }
    private Rules(Path file, Properties values) {
        this.file = file;
        props.putAll(values);
        split = new ItemSplit(props);
        dropContainersIntact = flag("dropContainersIntact");
        // Keep the saved custom settings in props so toggling never resets a pack's choices.
        backpackRule = containerRule("backpackRule");
        bundleRule = containerRule("bundleRule");
        shulkerRule = containerRule("shulkerRule");
        backpackDrop = contentsLoss("backpackDropPercent");
        bundleDrop = contentsLoss("bundleDropPercent");
        shulkerDrop = contentsLoss("shulkerDropPercent");
        refillBags = flag("refillBags");
        backpacks = entries("backpackItems");
        mode = Mode.valueOf(value("mode").toUpperCase(Locale.ROOT));
        xp = XP.valueOf(value("experience").toUpperCase(Locale.ROOT));
        percent = number("percent"); wear = number("wearPercent");
        wearCoverage = number("wearCoveragePercent");
        int floor = Integer.parseInt(value("minimumDurability"));
        if (floor < 1) throw new IllegalArgumentException("minimumDurability");
        wearFloor = flag("protectFromBreaking") ? floor : 0;
        enabled = flag("enabled"); accessories = flag("keepAccessories");
        hotbar = flag("keepHotbar"); offhand = flag("keepOffhand");
        worn = flag("keepWornArmor"); vanishing = flag("respectVanishing"); pvp = flag("vanillaPvp");
        soulbound = entries("soulboundEnchantments");
        whitelist = entries("itemWhitelist");
        keep = entries("alwaysKeep"); drop = entries("alwaysDrop");
        tools = entries("toolItems"); armor = entries("armorItems");
    }

    private Backpack containerRule(String key) {
        Backpack configured = Backpack.valueOf(value(key).toUpperCase(Locale.ROOT));
        return dropContainersIntact ? Backpack.DROP : configured;
    }
    private DropRange contentsLoss(String key) {
        DropRange configured = DropRange.parse(value(key));
        return dropContainersIntact ? new DropRange(0,0) : configured;
    }
    private String value(String key) { return props.getProperty(key).trim(); }
    private int number(String key) {
        int n = Integer.parseInt(value(key));
        if (n < 0 || n > 100) throw new IllegalArgumentException(key);
        return n;
    }
    private boolean flag(String key) {
        if (!Set.of("true","false").contains(value(key))) throw new IllegalArgumentException(key);
        return Boolean.parseBoolean(value(key));
    }
    private Set<String> entries(String key) {
        Set<String> ids = new TreeSet<>();
        for (String id : value(key).split(",")) if (!id.isBlank()) ids.add(id.trim());
        return ids;
    }
    public static void reload(MinecraftServer server) throws IOException {
        Path file = path(server);
        Rules next = new Rules(file,read(file));
        active = next;
        current = new java.lang.ref.WeakReference<>(server);
    }
    public static void start(MinecraftServer server) {
        current = new java.lang.ref.WeakReference<>(server);
        active = null;
        try { reload(server); }
        catch (Exception ex) { System.err.println("[BalancedKeep] Disabled. Check config: " + ex); }
        Slots.init();
    }
    public static Rules get(MinecraftServer server) {
        if (server != current.get()) start(server);
        return active;
    }
    public static Rules forPlayer(ServerPlayer player) {
        if (player.isSpectator() || player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return null;
        Rules r = get(player.getServer());
        if (r == null || !r.enabled) return null;
        if (r.pvp && player.getLastDamageSource() != null &&
            player.getLastDamageSource().getEntity() instanceof ServerPlayer attacker && attacker != player) return null;
        return r;
    }
    private static boolean matches(Set<String> ids, ItemStack stack) {
        if (ids.isEmpty()) return false;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return ids.contains(id.toString()) || ids.contains(id.getNamespace()+":*")
            || stack.getTags().anyMatch(tag -> ids.contains("#"+tag.location()));
    }
    static boolean packName(String path) {
        return path.equals("backpack") || path.endsWith("_backpack") || path.endsWith("/backpack")
            || path.equals("rucksack") || path.endsWith("_rucksack");
    }
    boolean backpack(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return PortableItems.known(id.getNamespace(),id.getPath()) || packName(id.getPath()) || matches(backpacks,s)
            || id.getNamespace().equals("usefulbackpacks") && id.getPath().startsWith("backpack_")
            || id.getNamespace().equals("travelersbackpack") && s.getItem().getClass().getSimpleName().contains("BackpackItem");
    }
    static boolean bundle(ItemStack s) {
        return s.getItem() instanceof BundleItem;
    }
    static boolean shulker(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals("minecraft") && (id.getPath().equals("shulker_box")
            || id.getPath().endsWith("_shulker_box"));
    }
    public boolean portable(ItemStack s) {
        return bundle(s) || shulker(s) || backpack(s);
    }
    DropRange cargoRate(ItemStack bag) {
        return bundle(bag) ? bundleDrop : shulker(bag) ? shulkerDrop : backpackDrop;
    }
    // A contents penalty replaces the shell penalty, even when this death rolls zero.
    private boolean protectedContainer(ItemStack s) {
        if (bundleDrop.high()==0 && shulkerDrop.high()==0 && backpackDrop.high()==0) return false;
        if (bundle(s)) return bundleDrop.high()>0;
        if (shulker(s)) return shulkerDrop.high()>0;
        return backpackDrop.high()>0 && backpack(s);
    }
    Backpack shell(ItemStack s) {
        if (bundleRule==Backpack.NONE && shulkerRule==Backpack.NONE && backpackRule==Backpack.NONE) return Backpack.NONE;
        if (bundle(s)) return bundleRule;
        if (shulker(s)) return shulkerRule;
        return backpackRule != Backpack.NONE && backpack(s) ? backpackRule : Backpack.NONE;
    }
    boolean delegated(ItemStack stack) {
        return !soulbound.isEmpty() && Version.soulbound(stack,soulbound);
    }
    boolean forcedDrop(ItemStack s) {
        return !protectedContainer(s) && (matches(drop,s) || shell(s) == Backpack.DROP);
    }
    // -1 excludes the stack from percentage retention, 0 is eligible, 1 keeps it.
    public int decision(ItemStack stack, int slot) {
        if (stack.isEmpty() || delegated(stack)) return -1;
        if (protectedContainer(stack)) return 1;
        if ((vanishing && Version.vanishes(stack)) || matches(drop, stack)) return -1;
        Backpack rule = shell(stack);
        if (rule == Backpack.DROP) return -1;
        if (rule == Backpack.KEEP) return 1;
        if (matches(keep,stack) || matches(whitelist,stack) || (slot < 0 && accessories) || (slot >= 0 && slot < 9 && hotbar)
                || (slot == 40 && offhand) || (slot >= 36 && slot <= 39 && worn)) return 1;
        if (mode == Mode.ALL) return 1;
        if (mode == Mode.DURABILITY) return stack.isDamageableItem() ? 1 : 0;
        if (mode == Mode.NONE || mode == Mode.SPECIFIC) return 0;
        Item item = stack.getItem();
        boolean isArmor = item instanceof ArmorItem || item instanceof ElytraItem || matches(armor,stack);
        boolean tool = item instanceof TieredItem || item instanceof ProjectileWeaponItem ||
            item instanceof TridentItem || item instanceof FishingRodItem || item instanceof ShearsItem ||
            item instanceof FlintAndSteelItem || item instanceof ShieldItem || matches(tools,stack);
        return Policy.keep(mode,stack.isDamageableItem(),tool,isArmor) ? 1 : 0;
    }
}
