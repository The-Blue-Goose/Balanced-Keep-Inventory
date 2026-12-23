package dev.balanced;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeathTest {
    @BeforeAll static void boot() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Class.forName("net.minecraft.commands.Commands");
    }
    @Test void rules() {
        assertEquals(352,Policy.points(16,0,42));
        assertEquals(394,Policy.points(17,0,47));
        assertEquals(1507,Policy.points(31,0,121));
        assertEquals(1628,Policy.points(32,0,130));
        assertEquals(100,Policy.retained(Policy.XP.PARTIAL,30,1395,50));
        assertEquals(49,Policy.retained(Policy.XP.PARTIAL,7,91,50));
        assertEquals(0,Policy.retained(Policy.XP.NONE,7,91,50));
        assertEquals(45,Policy.retained(Policy.XP.CUSTOM,7,91,50));
        assertEquals(91,Policy.retained(Policy.XP.FULL,7,91,50));
        for (var mode : Policy.Mode.values()) {
            assertEquals(Set.of("ALL","DURABILITY","TOOLS_ARMOR","TOOLS").contains(mode.name()),Policy.keep(mode,true,true,false));
            assertEquals(Set.of("ALL","DURABILITY","TOOLS_ARMOR","ARMOR").contains(mode.name()),Policy.keep(mode,true,false,true));
        }
    }
    static void invoke(ServerPlayer p,String suffix,Object...args) throws Exception {
        var m = Arrays.stream(ServerPlayer.class.getDeclaredMethods()).filter(x -> x.getName().endsWith("balanced$"+suffix)).findFirst().orElseThrow();
        m.setAccessible(true);
        m.invoke(p,args);
    }
    @Test void death(@TempDir Path dir) throws Exception {
        MinecraftServer server = mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerLevel level = mock(ServerLevel.class);
        when(level.getGameRules()).thenReturn(new GameRules());
        ServerPlayer old = mock(ServerPlayer.class), fresh = mock(ServerPlayer.class);
        for (var p : List.of(old,fresh)) {
            when(p.getServer()).thenReturn(server);
            when(p.level()).thenReturn(level);
            when(p.getInventory()).thenReturn(new Inventory(p));
        }
        Files.writeString(dir.resolve("balancedkeep.properties"),"wearPercent=2\nalwaysKeep=minecraft:apple\n");
        Rules.reload(server);
        Inventory inv = old.getInventory();
        inv.setItem(1,new ItemStack(Items.IRON_PICKAXE));
        inv.setItem(2,new ItemStack(Items.DIRT,64));
        inv.setItem(3,new ItemStack(Items.APPLE,3));
        inv.setItem(39,new ItemStack(Items.DIAMOND_HELMET));
        inv.setItem(40,new ItemStack(Items.SHIELD));
        old.experienceLevel = 30;
        invoke(old,"begin",null,null);
        assertEquals(0,old.experienceLevel);
        assertEquals(64,inv.getItem(2).getCount());
        for (int i : new int[]{1,3,39,40}) assertTrue(inv.getItem(i).isEmpty());
        inv.clearContent();
        invoke(old,"finish",null,null);
        invoke(fresh,"restore",old,false,null);
        verify(fresh).giveExperiencePoints(100);
        assertEquals(5,fresh.getInventory().getItem(1).getDamageValue());
        assertEquals(3,fresh.getInventory().getItem(3).getCount());
        for (int i : new int[]{1,3,39,40}) assertFalse(fresh.getInventory().getItem(i).isEmpty());
        assertTrue(inv.isEmpty());
        invoke(fresh,"restore",old,false,null);
        verify(fresh,times(1)).giveExperiencePoints(100);
    }
    @Test void allocation() {
        ItemSplit split = new ItemSplit(Rules.defaults());
        Random rng = new Random(234);
        for (int pct=0;pct<=100;pct++) {
            for (int trial=0;trial<100;trial++) {
                int[] base=rng.ints(rng.nextInt(42),0,65).toArray();
                int[] kept=base.clone();
                split.allocate(kept,pct,false,rng);
                int target=Arrays.stream(base).sum()*pct;
                int total=Arrays.stream(kept).sum();
                assertTrue(total==target/100 || total==(target+99)/100);
                for(int i=0;i<base.length;i++) assertTrue(kept[i]>=0 && kept[i]<=base[i]);
            }
        }
        int[] singles=new int[40]; Arrays.fill(singles,1);
        split.allocate(singles,50,false,rng);
        assertEquals(20,Arrays.stream(singles).sum());
        int[] huge={Integer.MAX_VALUE};
        split.allocate(huge,50,false,rng);
        assertTrue(huge[0]==1073741823 || huge[0]==1073741824);
    }

    @Test void intactContainersOverrideKeepAndPreserveCustomRates(@TempDir Path dir) throws Exception {
        var path=dir.resolve("balancedkeep.properties");
        var config=Rules.defaults();
        config.setProperty("mode","ALL");
        config.setProperty("keepHotbar","true");
        config.setProperty("backpackRule","KEEP");
        config.setProperty("backpackItems","minecraft:chest");
        config.setProperty("splitEnabled","true");
        config.setProperty("minKeepPercent","100");
        config.setProperty("maxKeepPercent","100");
        var intact=Rules.save(path,config);
        assertTrue(intact.dropContainersIntact);
        assertNull(Bags.stage(null,intact,null));
        var items=List.of(Items.CHEST,Items.BUNDLE,Items.PURPLE_SHULKER_BOX);
        for (var type:items) {
            var bag=new ItemStack(type);
            assertTrue(intact.forcedDrop(bag));
            assertEquals(-1,intact.decision(bag,0));
            assertEquals(-1,intact.decision(bag,-1));
        }
        assertEquals(1,intact.decision(new ItemStack(Items.IRON_SWORD),0));
        config=Rules.read(path);
        config.setProperty("dropContainersIntact","false");
        var custom=Rules.save(path,config);
        for(var type:items) {
            var bag=new ItemStack(type);
            assertEquals(1,custom.decision(bag,0));
            assertEquals(50,custom.cargoRate(bag).roll());
        }
        Files.writeString(path,"backpackRule=KEEP\nbundleDropPercent=30-40\n");
        var previous=Rules.save(path,Rules.read(path));
        assertFalse(previous.dropContainersIntact);
        assertEquals(0,previous.shulkerDrop.high());
        assertEquals(0,previous.backpackDrop.high());
        assertEquals(30,previous.bundleDrop.low());
        assertEquals(40,previous.bundleDrop.high());
    }

    @Test void backpacksAndValidation(@TempDir Path dir) throws Exception {
        Path config=dir.resolve("world.properties");
        Properties p=Rules.defaults();
        assertEquals("false",p.getProperty("splitEnabled"));
        assertEquals("NONE",p.getProperty("backpackRule"));
        assertTrue(Rules.packName("netherite_backpack"));
        assertFalse(Rules.packName("backpack_upgrade"));
        ItemStack bag=new ItemStack(Items.CHEST);
        p.setProperty("dropContainersIntact","false");
        p.setProperty("backpackDropPercent","0");
        p.setProperty("backpackItems","minecraft:chest");
        Rules r=Rules.save(config,p);
        assertEquals(0,r.decision(bag,0));
        assertEquals(1,r.decision(bag,-1));
        p.setProperty("backpackRule","KEEP");
        assertEquals(1,Rules.save(config,p).decision(bag,0));
        p.setProperty("backpackRule","DROP");
        p.setProperty("splitEnabled","true");
        p.setProperty("maxKeepPercent","100");
        p.setProperty("mode","ALL");
        r=Rules.save(config,p);
        assertEquals(-1,r.decision(bag,-1));
        assertEquals(-1,r.decision(bag,0));
        String previous=Files.readString(config);
        for (String bad:List.of("-1","101","12.5","","x")) {
            p.setProperty("maxKeepPercent",bad);
            assertThrows(IllegalArgumentException.class,()->Rules.save(config,p));
            assertEquals(previous,Files.readString(config));
        }
        assertEquals("DROP",Rules.read(config).getProperty("backpackRule"));
    }

    @Test void migrateExistingSplits(@TempDir Path dir) throws Exception {
        var file=dir.resolve("balancedkeep.properties");
        for (int pct:List.of(0,1,40,50,99,100)) {
            Files.writeString(file,"extraKeepPercent="+pct+"\n");
            var settings=Rules.read(file);
            assertFalse(settings.containsKey("extraKeepPercent"));
            var config=Rules.save(file,settings);
            assertEquals(pct,config.split.roll(new Random(2)));
            assertEquals(pct==0?"50":Integer.toString(pct),settings.getProperty("minKeepPercent"));
        }
    }

    @Test void splitCancelAndRespawn(@TempDir Path dir) throws Exception {
        MinecraftServer server=mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerLevel level=mock(ServerLevel.class);
        GameRules rules=new GameRules();
        when(level.getGameRules()).thenReturn(rules);
        ServerPlayer old=mock(ServerPlayer.class), fresh=mock(ServerPlayer.class);
        for(var p:List.of(old,fresh)) {
            when(p.getServer()).thenReturn(server);
            when(p.level()).thenReturn(level);
            when(p.getInventory()).thenReturn(new Inventory(p));
        }
        Files.writeString(dir.resolve("balancedkeep.properties"),"extraKeepPercent=50\nalwaysDrop=minecraft:apple\n");
        Rules.reload(server);
        Inventory inv=old.getInventory();
        inv.setItem(1,new ItemStack(Items.DIRT,64));
        inv.setItem(2,new ItemStack(Items.APPLE,8));
        inv.setItem(3,new ItemStack(Items.IRON_PICKAXE));
        invoke(old,"begin",null,null);
        assertEquals(32,inv.getItem(1).getCount());
        assertEquals(8,inv.getItem(2).getCount());
        invoke(old,"finish",null,null);
        assertEquals(64,inv.getItem(1).getCount());
        verify(old,never()).drop(any(ItemStack.class),anyBoolean());
        invoke(old,"begin",null,null);
        inv.clearContent();
        invoke(old,"finish",null,null);
        invoke(fresh,"restore",old,false,null);
        assertEquals(32,fresh.getInventory().getItem(1).getCount());
        assertTrue(fresh.getInventory().getItem(2).isEmpty());
        assertTrue(fresh.getInventory().getItem(3).is(Items.IRON_PICKAXE));
    }

    @Test void whitelistAndTax(@TempDir Path dir) throws Exception {
        MinecraftServer server=mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerLevel level=mock(ServerLevel.class);
        when(level.getGameRules()).thenReturn(new GameRules());
        for (int scenario=0;scenario<3;scenario++) {
            ServerPlayer old=mock(ServerPlayer.class), fresh=mock(ServerPlayer.class);
            for (var p:List.of(old,fresh)) {
                when(p.getServer()).thenReturn(server);
                when(p.level()).thenReturn(level);
                when(p.getInventory()).thenReturn(new Inventory(p));
            }
            Files.writeString(dir.resolve("balancedkeep.properties"),
                "alwaysKeep=minecraft:apple\nitemWhitelist=minecraft:dirt,minecraft:stone\nalwaysDrop=minecraft:stone\n"+
                "wearPercent=100\nwearCoveragePercent="+(scenario==0?50:100)+"\nprotectFromBreaking="+(scenario!=2)+"\n");
            Rules.reload(server);
            var inv=old.getInventory();
            for(int i=0;i<4;i++) inv.setItem(i,new ItemStack(Items.IRON_PICKAXE));
            if(scenario>0) inv.getItem(0).setDamageValue(249);
            inv.setItem(4,new ItemStack(Items.APPLE));
            inv.setItem(5,new ItemStack(Items.DIRT));
            inv.setItem(6,new ItemStack(Items.STONE));
            invoke(old,"begin",null,null);
            assertFalse(inv.getItem(6).isEmpty());
            inv.clearContent();
            invoke(old,"finish",null,null);
            invoke(fresh,"restore",old,false,null);
            var result=fresh.getInventory();
            assertTrue(result.getItem(4).is(Items.APPLE));
            assertTrue(result.getItem(5).is(Items.DIRT));
            int taxed=0;
            for(int i=0;i<4;i++) {
                ItemStack s=result.getItem(i);
                if(scenario==2) { assertTrue(s.isEmpty()); continue; }
                assertFalse(s.isEmpty());
                if(scenario==1 && i==0) assertEquals(249,s.getDamageValue());
                else if(s.getDamageValue()==248) taxed++;
                else assertEquals(0,s.getDamageValue());
            }
            assertEquals(scenario==0?2:scenario==1?3:0,taxed);
        }
    }

    @Test void idleInventoryChecksAndFallback(@TempDir Path dir) throws Exception {
        ServerPlayer p = mock(ServerPlayer.class);
        MinecraftServer server = mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        when(p.getServer()).thenReturn(server);
        Rules.reload(server);
        Inventory inv = spy(new Inventory(p));
        when(p.getInventory()).thenReturn(inv);
        when(p.isAlive()).thenReturn(true);
        for (int tick = 20; tick <= 1000; tick += 20) {
            p.tickCount = tick;
            invoke(p, "recover", (Object) null);
        }
        // First check plus ten fallback scans, compared with 50 unconditional scans.
        verify(inv, times(11)).getItem(0);
        inv.setChanged();
        p.tickCount = 1020;
        invoke(p, "recover", (Object) null);
        verify(inv, times(12)).getItem(0);

        // Direct writes from mods that don't increment the inventory revision still recover.
        ItemStack cargo = new ItemStack(Items.APPLE, 3);
        BagStorage.mark(cargo, Bags.ROUTE, "bad receipt");
        inv.setItem(0, cargo);
        p.tickCount = 1100;
        invoke(p, "recover", (Object) null);
        assertEquals("", BagStorage.read(cargo, Bags.ROUTE));
        assertEquals(3, inv.getItem(0).getCount());
    }

    @Test void cargoProtectsEveryShulkerAndPreservesSlots(@TempDir Path dir) throws Exception {
        MinecraftServer server=mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerPlayer p=mock(ServerPlayer.class);
        when(p.getServer()).thenReturn(server);
        Inventory inv=new Inventory(p);
        when(p.getInventory()).thenReturn(inv);
        var props=Rules.defaults();
        props.setProperty("mode","NONE");
        props.setProperty("keepAccessories","false");
        props.setProperty("dropContainersIntact","false");
        props.setProperty("shulkerDropPercent","0");
        props.setProperty("shulkerRule","DROP");
        props.setProperty("backpackRule","DROP");
        props.setProperty("backpackItems","minecraft:chest");
        props.setProperty("backpackDropPercent","0-50");
        props.setProperty("alwaysDrop","minecraft:red_shulker_box,minecraft:chest");
        Path file=dir.resolve("balancedkeep.properties");
        var box=new ItemStack(Items.RED_SHULKER_BOX);
        assertEquals(-1,Rules.save(file,props).decision(box,0));
        props.setProperty("shulkerDropPercent","50");
        Rules r=Rules.save(file,props);
        Rules.reload(server);
        for (int slot:new int[]{-1,0,35}) {
            assertEquals(1,r.decision(new ItemStack(Items.CHEST),slot));
            assertFalse(r.forcedDrop(new ItemStack(Items.CHEST)));
            assertEquals(1,r.decision(box,slot));
            assertFalse(r.forcedDrop(box));
        }
        for (Item color:List.of(Items.SHULKER_BOX, Items.WHITE_SHULKER_BOX, Items.ORANGE_SHULKER_BOX,
                Items.MAGENTA_SHULKER_BOX, Items.LIGHT_BLUE_SHULKER_BOX, Items.YELLOW_SHULKER_BOX,
                Items.LIME_SHULKER_BOX, Items.PINK_SHULKER_BOX, Items.GRAY_SHULKER_BOX,
                Items.LIGHT_GRAY_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.PURPLE_SHULKER_BOX,
                Items.BLUE_SHULKER_BOX, Items.BROWN_SHULKER_BOX, Items.GREEN_SHULKER_BOX,
                Items.RED_SHULKER_BOX, Items.BLACK_SHULKER_BOX)) {
            var colored=new ItemStack(color);
            assertTrue(Rules.shulker(colored));
            assertEquals(1,r.decision(colored,0));
        }
        assertTrue(Rules.shulker(new ItemStack(Items.SHULKER_BOX)));
        assertFalse(Rules.shulker(new ItemStack(Items.SHULKER_SHELL)));
        BagStorage.mark(box,"custom_marker","preserved");
        var storage=BagStorage.open(p,box);
        assertTrue(storage.put(26,new ItemStack(Items.DIAMOND,32)).isEmpty());
        assertTrue(storage.put(3,new ItemStack(Items.BUNDLE)).isEmpty());
        var kept=new ItemStack[41];
        kept[12]=box;
        var stage=Bags.stage(p,r,kept);
        var returned=inv.removeItemNoUpdate(0).copy();
        stage.finish(p);
        assertEquals(16,returned.getCount());
        assertEquals(16,BagStorage.open(p,box).get(26).getCount());
        inv.setItem(20,box);
        inv.setItem(1,returned);
        Bags.recover(p);
        Bags.recover(p);
        assertTrue(inv.getItem(1).isEmpty());
        assertEquals(32,BagStorage.open(p,box).get(26).getCount());
        assertEquals(Items.BUNDLE,BagStorage.open(p,box).get(3).getItem());
        assertEquals("preserved",BagStorage.read(box,"custom_marker"));
        verify(p,never()).drop(any(ItemStack.class),anyBoolean());
    }

    @Test void missingBagDropsCargoOnce(@TempDir Path dir) throws Exception {
        MinecraftServer server=mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerPlayer p=mock(ServerPlayer.class);
        when(p.getServer()).thenReturn(server);
        Inventory inv=new Inventory(p);
        when(p.getInventory()).thenReturn(inv);
        Rules.reload(server);
        var replacement=new ItemStack(Items.SHULKER_BOX);
        BagStorage.mark(replacement,Bags.BAG,UUID.randomUUID().toString());
        inv.setItem(5,replacement);
        var cargo=new ItemStack(Items.DIAMOND,16);
        BagStorage.mark(cargo,Bags.ROUTE,UUID.randomUUID()+":26");
        inv.setItem(0,cargo);
        when(p.drop(same(cargo),eq(false))).thenReturn(mock(net.minecraft.world.entity.item.ItemEntity.class));
        Bags.recover(p);
        assertTrue(inv.getItem(0).isEmpty());
        assertEquals("",BagStorage.read(cargo,Bags.ROUTE));
        assertEquals(16,cargo.getCount());
        assertEquals(0,total(p,replacement));
        inv.setItem(6,cargo);
        Bags.recover(p);
        verify(p,times(1)).drop(any(ItemStack.class),anyBoolean());
        assertSame(cargo,inv.getItem(6));
        var cancelled=new ItemStack(Items.STONE,8);
        BagStorage.mark(cancelled,Bags.ROUTE,UUID.randomUUID()+":0");
        inv.setItem(1,cancelled);
        Bags.recover(p);
        assertSame(cancelled,inv.getItem(1));
        assertEquals("",BagStorage.read(cancelled,Bags.ROUTE));
    }

    @Test void recoveryRequiresUnambiguousDestination(@TempDir Path dir) throws Exception {
        MinecraftServer server = mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerPlayer p = mock(ServerPlayer.class);
        when(p.getServer()).thenReturn(server);
        Inventory inv = new Inventory(p);
        when(p.getInventory()).thenReturn(inv);
        Rules.reload(server);
        String id = UUID.randomUUID().toString();
        ItemStack bag = new ItemStack(Items.BUNDLE);
        BagStorage.mark(bag, Bags.BAG, id);
        inv.setItem(10, bag);
        inv.setItem(11, bag.copy());
        ItemStack cargo = new ItemStack(Items.STONE, 8);
        BagStorage.mark(cargo, Bags.ROUTE, id + ":0");
        inv.setItem(0, cargo);
        Bags.recover(p);
        assertEquals(0, total(p, bag));
        assertEquals(0, total(p, inv.getItem(11)));
        assertEquals("", BagStorage.read(cargo, Bags.ROUTE));
        assertEquals(8, inv.getItem(0).getCount());

        inv.removeItemNoUpdate(11);
        for (int i = 0; i < 8; i++) {
            ItemStack stack = new ItemStack(Items.STONE, 4);
            BagStorage.mark(stack, Bags.ROUTE, id + ":" + i);
            inv.setItem(i, stack);
        }
        Bags.recover(p);
        Bags.recover(p);
        assertEquals(32, total(p, bag));
        for (int i = 0; i < 8; i++) assertTrue(inv.getItem(i).isEmpty());
    }

    @Test void recoveredBundleUsesActualCargoOnce(@TempDir Path dir) throws Exception {
        MinecraftServer server=mock(MinecraftServer.class);
        when(server.getWorldPath(any())).thenReturn(dir);
        ServerPlayer p=mock(ServerPlayer.class);
        when(p.getServer()).thenReturn(server);
        when(p.isAlive()).thenReturn(true);
        var inv=new Inventory(p);
        when(p.getInventory()).thenReturn(inv);
        var props=Rules.defaults();
        ItemStack bag=new ItemStack(Items.BUNDLE);
        Path file=dir.resolve("balancedkeep.properties");
        props.setProperty("dropContainersIntact","false");
        props.setProperty("bundleDropPercent","0");
        assertEquals(0,Rules.save(file,props).decision(bag,10));
        props.setProperty("bundleRule","DROP");
        assertEquals(-1,Rules.save(file,props).decision(bag,-1));
        props.setProperty("bundleRule","KEEP");
        props.setProperty("bundleDropPercent","50");
        Rules r=Rules.save(file,props);
        Rules.reload(server);
        assertEquals(1,r.decision(bag,10));
        assertTrue(BagStorage.open(p,bag).put(0,new ItemStack(Items.STONE,32)).isEmpty());
        ItemStack[] kept=new ItemStack[41];
        kept[10]=bag;
        var cancelled=Bags.stage(p,r,kept);
        assertEquals(16,inv.getItem(0).getCount());
        cancelled.finish(p);
        assertTrue(inv.getItem(0).isEmpty());
        assertEquals(32,total(p,bag));
        var death=Bags.stage(p,r,kept);
        var returned=inv.removeItemNoUpdate(0).copy();
        death.finish(p);
        assertEquals(16,total(p,bag));
        inv.setItem(10,bag);
        Bags.recover(p);
        assertEquals(16,total(p,bag));
        inv.setItem(7,returned);
        Bags.recover(p);
        Bags.recover(p);
        assertTrue(inv.getItem(7).isEmpty());
        assertEquals(32,total(p,bag));
        inv.removeItemNoUpdate(10);
        props.setProperty("bundleDropPercent","100");
        r=Rules.save(file,props);
        Bags.stage(p,r,kept);
        assertEquals(0,total(p,bag));
        assertTrue(BagStorage.open(p,bag).put(0,new ItemStack(Items.DIRT,64)).isEmpty());
        inv.setItem(10,bag);
        Bags.recover(p);
        assertEquals(64,total(p,bag));
        assertEquals(32,inv.getItem(0).getCount());
        assertEquals("",BagStorage.read(inv.getItem(0),Bags.ROUTE));
        props.setProperty("bundleDropPercent","40-60");
        var range=Rules.save(file,props).bundleDrop;
        assertEquals(40,range.low());
        assertEquals(60,range.high());
        for (int i=0;i<100;i++) {
            int rate=range.roll();
            assertTrue(rate>=40 && rate<=60);
        }
        for(String bad:List.of("101", "60-40", "-1", "4-", "0-101", "2-3-4")) {
            props.setProperty("bundleDropPercent",bad);
            assertThrows(IllegalArgumentException.class,()->Rules.save(file,props));
        }
    }
    private int total(ServerPlayer p,ItemStack bag) throws Exception {
        var storage=BagStorage.open(p,bag);
        int n=0;
        for(int i=0;i<storage.size();i++) n+=storage.get(i).getCount();
        return n;
    }

    @Test void delegateOnlyAppliedEnchantments(@TempDir Path dir) throws Exception {
        Properties config=Rules.defaults();
        config.setProperty("mode","ALL");
        config.setProperty("splitEnabled","true");
        config.setProperty("minKeepPercent","100");
        config.setProperty("maxKeepPercent","100");
        config.setProperty("wearPercent","100");
        config.setProperty("soulboundEnchantments","*:soulbound,minecraft:unbreaking");
        // The 1.21 test holder has a registry key only. Avoid resolving the unrelated curse effect.
        config.setProperty("respectVanishing","false");
        var file=dir.resolve("test.properties");
        var rules=Rules.save(file,config);
        ItemStack gear=new ItemStack(Items.IRON_PICKAXE);
        assertEquals(1,rules.decision(gear,0));
        assertFalse(rules.delegated(new ItemStack(Items.ENCHANTED_BOOK)));
        applyUnbreaking(gear);
        assertTrue(rules.delegated(gear));
        assertEquals(-1,rules.decision(gear,0));
        assertEquals(-1,rules.decision(gear,-1));
        config.setProperty("soulboundEnchantments","");
        assertEquals(1,Rules.save(file,config).decision(gear,0));
    }
    private static void applyUnbreaking(ItemStack gear) {
        gear.enchant(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING,1);
    }
}
