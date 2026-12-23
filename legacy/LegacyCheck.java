package dev.balanced;
import java.util.Arrays;
/** Run with -ea in a scratch directory against any Java 8 edition. */
public final class LegacyCheck {
    public static void main(String[] args) {
        java.util.Set<String> ids = new java.util.HashSet<>(Arrays.asList("*:soulbound","*:soul_bound","custom:bind"));
        assert Soulbound.legacy(ids,"enchantment.enderio.soulBound");
        assert Soulbound.legacy(java.util.Collections.singleton("enderio:soulbound"),"enchantment.enderio.soulBound");
        assert !Soulbound.legacy(ids,"enchantment.enderio.soulVial");
        for (String mod : Arrays.asList("tombstone","enderio","cofhcore","ensorcellation","soulbound_sf","yigd"))
            assert Soulbound.matches(ids,mod+":soulbound");
        assert Soulbound.matches(ids,"soulbound:soulbound");
        assert Soulbound.matches(ids,"example:soul_bound");
        assert Soulbound.matches(ids,"custom:bind");
        assert !Soulbound.matches(ids,"other:bind");
        assert !Soulbound.matches(ids,"minecraft:soul_speed");
        assert !Soulbound.matches(ids,"example:soulbound_sword");
        assert !Soulbound.matches(java.util.Collections.emptySet(),"tombstone:soulbound");
        assert DurabilityTax.damage(250,0,2,2)==5;
        assert DurabilityTax.damage(250,249,100,2)==249;
        assert DurabilityTax.damage(250,10,100,2)==248;
        assert DurabilityTax.damage(250,10,100,0)==250;
        assert DurabilityTax.damage(5,0,5,10)==0;
        assert DurabilityTax.damage(Integer.MAX_VALUE,1,100,2)==Integer.MAX_VALUE-2;
        java.util.Random taxRng=new java.util.Random(38);
        for(int n=0;n<=41;n++) for(int pct=0;pct<=100;pct++) {
            long eligible=((1L<<n)-1)<<(41-n);
            long selected=DurabilityTax.select(eligible,pct,taxRng);
            assert (selected & ~eligible)==0;
            int count=Long.bitCount(selected);
            assert count==n*pct/100 || count==(n*pct+99)/100;
        }
        Legacy r=Legacy.INSTANCE;
        assert r.enabled && r.wearFloor==2 && r.wearCoverage==100 && r.wear==0;
        assert r.decision("minecraft:iron_pickaxe",true,true,false,2)==1;
        assert r.decision("minecraft:dirt",false,false,false,2)==0;
        assert r.decision("example:backpack",false,false,false,1)==0;
        r.pack="KEEP";
        assert r.decision("example:backpack",false,false,false,1)==1;
        r.pack="DROP";
        assert r.decision("example:backpack",true,true,false,1)==-1;
        assert r.retained(30,0,100)==100;
        for(int percent=0;percent<=100;percent++) {
            r.extra=percent;
            for(int n=0;n<=40;n++) {
                int[] slots=new int[n+2];Arrays.fill(slots,1);
                slots[0]=-1;slots[1]=64;
                r.allocate(slots);
                assert slots[0]==-1;
                int sum=0;
                for(int i=1;i<slots.length;i++) {
                    assert slots[i]>=0 && slots[i]<=(i==1?64:1);
                    sum+=slots[i];
                }
                int target=(64+n)*percent;
                assert sum==target/100 || sum==(target+99)/100;
            }
        }
        System.out.println("OK");
    }
}
