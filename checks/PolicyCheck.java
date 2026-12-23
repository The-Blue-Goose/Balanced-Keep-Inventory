package dev.balanced;

import java.util.Arrays;
import java.util.Random;
import static dev.balanced.Policy.*;

/** Exercise Policy from each compiled mod JAR in isolation, without booting the game. */
public class PolicyCheck {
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
        assert keep(Mode.DURABILITY,true,false,false);
        assert !keep(Mode.DURABILITY,false,true,false);
        assert keep(Mode.TOOLS_ARMOR,false,true,false);
        assert !keep(Mode.TOOLS,false,false,true);
        assert keep(Mode.ARMOR,false,false,true);
        assert !keep(Mode.NONE,true,true,true);
        assert !keep(Mode.SPECIFIC,true,true,true);
        assert keep(Mode.ALL,false,false,false);
        assert points(30,0,112)==1395;
        assert retained(XP.PARTIAL,30,1395,50)==100;
        assert retained(XP.NONE,30,1395,50)==0;
        assert retained(XP.CUSTOM,30,1395,50)==697;
        assert retained(XP.FULL,30,1395,50)==1395;
        Random rng = new Random(311);
        for(int percent=0;percent<=100;percent++) {
            for(int size=0;size<=41;size++) {
                int[] original=rng.ints(size,0,65).toArray();
                int[] kept=original.clone();
                allocate(kept,percent,rng);
                int target=Arrays.stream(original).sum()*percent;
                int actual=Arrays.stream(kept).sum();
                assert actual==target/100 || actual==(target+99)/100;
                for(int i=0;i<size;i++) assert kept[i]>=0 && kept[i]<=original[i];
            }
        }
    }
}
