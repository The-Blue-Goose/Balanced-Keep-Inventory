package dev.balanced;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Java 8 policy shared by the historic loaders. Initialized once per process. */
public final class Legacy {
    static final Path FILE=Paths.get("config","balancedkeep.properties");
    private Properties config;
    public static final Legacy INSTANCE = new Legacy();
    public boolean enabled;
    public String mode,xp,pack;
    public ItemSplit split;
    public int percent,wear,wearCoverage,wearFloor;
    public boolean pvp,vanishing,hotbar,worn,hand;
    public Set<String> soulbound;
    private Set<String> keep,whitelist,drop,tools,armor,packs;
    static Properties read() throws IOException {
        Files.createDirectories(FILE.getParent());
        Properties defaults=new Properties();
        try(InputStream in=Legacy.class.getResourceAsStream("/balancedkeep-defaults.properties")) {
            defaults.load(in);
        }
        if (Files.notExists(FILE)) try(InputStream in=Legacy.class.getResourceAsStream("/balancedkeep-defaults.properties")) {
            Files.copy(in,FILE);
        }
        Properties saved=new Properties();
        try(Reader reader=Files.newBufferedReader(FILE)) { saved.load(reader); }
        ItemSplit.migrate(saved);
        saved.putIfAbsent("dropContainersIntact","false");
        defaults.putAll(saved);
        return defaults;
    }
    private Legacy() {
        try { parse(read()); }
        catch(Exception e) {
            enabled=false;
            System.err.println("[BalancedKeep] Disabled, invalid configuration: "+e);
        }
    }
    Legacy(Properties values) { parse(values); }
    private void parse(Properties values) {
        config=values;
        split = new ItemSplit(config);
        mode=option("mode","ALL DURABILITY TOOLS_ARMOR TOOLS ARMOR SPECIFIC NONE");
        xp=option("experience","PARTIAL FULL NONE CUSTOM");
        pack=option("backpackRule","KEEP DROP NONE");
        if(flag("dropContainersIntact")) pack="DROP";
        percent=num("percent"); wear=num("wearPercent");
        wearCoverage = num("wearCoveragePercent");
        int floor = Integer.parseInt(config.getProperty("minimumDurability").trim());
        if (floor < 1) throw new IllegalArgumentException("minimumDurability");
        wearFloor = flag("protectFromBreaking") ? floor : 0;
        pvp=flag("vanillaPvp");vanishing=flag("respectVanishing");hotbar=flag("keepHotbar");
        hand=flag("keepOffhand");worn=flag("keepWornArmor");
        soulbound=list("soulboundEnchantments");
        whitelist=list("itemWhitelist");
        keep=list("alwaysKeep");drop=list("alwaysDrop");tools=list("toolItems");
        armor=list("armorItems");packs=list("backpackItems");
        enabled=flag("enabled");
    }
    private String option(String key,String choices) {
        String value=config.getProperty(key).trim().toUpperCase(Locale.ROOT);
        if (!Arrays.asList(choices.split(" ")).contains(value)) throw new IllegalArgumentException(key);
        return value;
    }
    private Set<String> list(String key) {
        Set<String> ids=new HashSet<String>();
        for(String id:config.getProperty(key).split(",")) if(!id.trim().isEmpty()) ids.add(id.trim());
        return ids;
    }
    private boolean flag(String key) { return "TRUE".equals(option(key,"TRUE FALSE")); }
    private int num(String key) {
        int value=Integer.parseInt(config.getProperty(key).trim());
        if(value<0 || value>100)throw new IllegalArgumentException(key);
        return value;
    }
    private static boolean matches(Set<String> items,String id) {
        return items.contains(id) || items.contains(id.substring(0,id.indexOf(':')+1)+"*");
    }
    public boolean portable(String id) {
        String name=id.substring(id.indexOf(':')+1);
        return id.startsWith("minecraft:") && (name.equals("shulker_box") || name.endsWith("_shulker_box"))
            || name.equals("backpack") || name.endsWith("_backpack") || name.startsWith("backpack_small")
            || name.equals("backpack_medium") || name.equals("backpack_large") || name.equals("rucksack")
            || name.endsWith("_rucksack") || id.startsWith("travelersbackpack:") && name.startsWith("travelers_backpack")
            || PortableItems.legacy(id) || matches(packs,id);
    }
    public int decision(String id,boolean durable,boolean tool,boolean equipped,int slot) {
        boolean backpack=portable(id);
        if(matches(drop,id) || backpack && pack.equals("DROP")) return -1;
        if(matches(keep,id) || matches(whitelist,id) || backpack && pack.equals("KEEP") || slot>=0 && slot<9 && hotbar ||
            slot==40 && hand || slot>=36 && slot<40 && worn) return 1;
        boolean isArmor=equipped || matches(armor,id);
        boolean isTool=tool || matches(tools,id);
        if(mode.equals("ALL") || mode.equals("DURABILITY") && durable ||
            mode.equals("TOOLS_ARMOR") && (isArmor || isTool) ||
            mode.equals("ARMOR") && isArmor || mode.equals("TOOLS") && isTool) return 1;
        return 0;
    }
    public int retained(int level,float progress,int next) {
        if (xp.equals("NONE")) return 0;
        int points=(int)(base(level)+Math.round(progress*next));
        if (xp.equals("FULL")) return points;
        if (xp.equals("CUSTOM")) return (int)((long)points*percent/100);
        return Math.min(points,Math.min(100,7*level));
    }
    private double base(int l) {
        return l<17?l*(l+6d):l<32?2.5*l*l-40.5*l+360:4.5*l*l-162.5*l+2220;
    }
    public void allocate(int[] counts) {
        Random rng = java.util.concurrent.ThreadLocalRandom.current();
        split.allocate(counts, split.roll(rng), false, rng);
    }
}
