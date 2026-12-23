package dev.balanced;

import java.util.Arrays;

/** Run with -ea in a scratch directory against any Java 8 edition. */
public final class LegacyCheck {
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("Forge-1.15.2")) {
            // The server constructs this supplier before the client menu is requested.
            Object factory=Class.forName("dev.balanced.ConfigFactory").getConstructor().newInstance();
            assert factory instanceof java.util.function.Supplier;
        }
        LegacyEditor editor=new LegacyEditor(true);
        java.util.Set<String> keys=new java.util.HashSet<>();
        for(LegacyEditor.Row[] page:LegacyEditor.PAGES)
            for(LegacyEditor.Row row:page) assert keys.add(row.key);
        assert keys.equals(editor.draft.stringPropertyNames());
        assert !editor.visible("respectVanishing") && !editor.visible("keepOffhand");
        assert editor.rows(1).size()==1 && !editor.visible("minimumDurability");
        editor.choose(editor.rows(1).get(0));
        assert editor.rows(1).size()==5;
        editor.choose(editor.rows(1).get(1));
        editor.accept("101");
        assert editor.edit!=null;
        editor.accept("65");
        assert !editor.save();
        assert !new LegacyEditor(false).on("splitEnabled");
        editor.draft.setProperty("maxKeepPercent","80");
        assert editor.rows(5).size()==1 && editor.on("dropContainersIntact");
        editor.choose(editor.rows(5).get(0));
        assert editor.visible("backpackRule");
        editor.draft.setProperty("backpackRule","KEEP");
        editor.draft.setProperty("backpackItems","extra:carrier");
        assert editor.save();
        Legacy next=new Legacy(Legacy.read());
        for(String id:new String[]{"ThermalExpansion:Satchel","thermalexpansion:satchel",
                "quark:seed_pouch","quark:backpack","extra:carrier","minecraft:shulker_box","minecraft:blue_shulker_box"}) {
            assert next.decision(id,false,false,false,12)==1;
            next.pack="DROP";
            assert next.decision(id,true,true,false,12)==-1;
            next.pack="KEEP";
        }
        LegacyEditor reopened=new LegacyEditor(false);
        assert reopened.visible("keepOffhand") && reopened.visible("respectVanishing");
        assert reopened.value("minKeepPercent").equals("65") && reopened.visible("backpackItems");
        reopened.draft.setProperty("enabled","false");
        assert reopened.rows(0).size()==1;
        for(int i=1;i<7;i++) assert reopened.rows(i).isEmpty();
        SharedCheck.run();
        Legacy r = Legacy.INSTANCE;
        assert r.enabled && r.wearFloor == 2 && r.wearCoverage == 100 && r.wear == 0;
        assert r.decision("minecraft:iron_pickaxe", true, true, false, 2) == 1;
        assert r.decision("minecraft:dirt", false, false, false, 2) == 0;
        assert r.decision("example:backpack", false, false, false, 1) == -1;
        r.pack = "KEEP";
        assert r.decision("example:backpack", false, false, false, 1) == 1;
        r.pack = "DROP";
        assert r.decision("example:backpack", true, true, false, 1) == -1;
        assert r.retained(30, 0, 100) == 100;
        assert r.split.roll(new java.util.Random(1)) == 0;
        for (int percent = 0; percent <= 100; percent++) {
            for (int n = 0; n <= 40; n++) {
                int[] slots = new int[n + 2];
                Arrays.fill(slots, 1);
                slots[0] = -1;
                slots[1] = 64;
                r.split.allocate(
                        slots, percent, false, java.util.concurrent.ThreadLocalRandom.current());
                assert slots[0] == -1;
                int sum = 0;
                for (int i = 1; i < slots.length; i++) {
                    assert slots[i] >= 0 && slots[i] <= (i == 1 ? 64 : 1);
                    sum += slots[i];
                }
                int target = (64 + n) * percent;
                assert sum == target / 100 || sum == (target + 99) / 100;
            }
        }
        System.out.println("OK");
    }
}
