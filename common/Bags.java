package dev.balanced;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

/** Stage actual withdrawals in ordinary drop slots, before grave collectors run. */
public final class Bags {
    static final String BAG="balancedkeep_bag", ROUTE="balancedkeep_return";
    interface Storage {
        int size();
        ItemStack get(int slot) throws ReflectiveOperationException;
        ItemStack take(int slot,int amount) throws ReflectiveOperationException;
        // Returns the part that did not fit. Never overwrite a changed slot.
        ItemStack put(int slot,ItemStack stack) throws ReflectiveOperationException;
    }
    private record Move(int index,ItemStack cargo,ItemStack bag,int slot) {}
    private final List<Move> moves = new ArrayList<>();
    static String namespace(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace();
    }
    private static void warn(Throwable e) { System.err.println("[BalancedKeep] Bag transfer unavailable: "+e); }

    public static Bags stage(ServerPlayer p,Rules rules,ItemStack[] held) {
        if (rules.backpackDrop==0 && rules.bundleDrop==0) return null;
        Bags result=new Bags();
        var inv=p.getInventory();
        int index=0;
        Set<String> seen=new HashSet<>();
        var candidates=new ArrayList<>(Arrays.asList(held));
        for(ItemStack stack:Slots.equipped(p))
            if(rules.portable(stack) && rules.decision(stack,-1)==1 && !candidates.contains(stack)) candidates.add(stack);
        for (ItemStack bag:candidates) {
            if (bag==null || bag.getCount()!=1 || !rules.portable(bag)) continue;
            int percent=Rules.bundle(bag)?rules.bundleDrop:rules.backpackDrop;
            if (percent==0) continue;
            try {
                String id=BagStorage.read(bag,BAG);
                if (!id.isEmpty() && !seen.add(id)) continue;
                Storage storage=BagStorage.open(p,bag);
                if (storage==null || storage.size()<=0 || storage.size()>4096) continue;
                int[] counts=new int[storage.size()];
                for(int i=0;i<counts.length;i++) {
                    ItemStack s=storage.get(i);
                    if (!s.isEmpty() && !rules.portable(s) && !rules.delegated(s)
                            && BagStorage.read(s,ROUTE).isEmpty()) counts[i]=s.getCount();
                }
                Policy.allocate(counts,percent,java.util.concurrent.ThreadLocalRandom.current());
                // Removing from a list-backed bundle shifts subsequent entries.
                for(int i=counts.length-1;i>=0;i--) {
                    while(counts[i]>0) {
                        while(index<Math.min(36,held.length) && !inv.getItem(index).isEmpty()) index++;
                        if(index>=Math.min(36,held.length)) return result;
                        int n=Math.min(counts[i],storage.get(i).getMaxStackSize());
                        if(n<=0) break;
                        ItemStack cargo=storage.take(i,n);
                        if(cargo.isEmpty()) break;
                        counts[i]-=cargo.getCount();
                        inv.setItem(index,cargo);
                        result.moves.add(new Move(index++,cargo,bag,i));
                        if(rules.refillBags) {
                            if(id.isEmpty()) {
                                id=UUID.randomUUID().toString();
                                seen.add(id);
                                BagStorage.mark(bag,BAG,id);
                            }
                            BagStorage.mark(cargo,ROUTE,id+":"+i);
                        }
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { warn(e); }
        }
        return result;
    }

    // A cancelled death leaves the actual staged objects in the inventory.
    public void finish(ServerPlayer p) {
        for(Move m:moves) if(p.getInventory().getItem(m.index)==m.cargo && !m.cargo.isEmpty())
            transfer(p,m.index,m.bag,m.slot);
    }
    private static void transfer(ServerPlayer p,int index,ItemStack bag,int slot) {
        var inv=p.getInventory();
        ItemStack cargo=inv.getItem(index);
        BagStorage.mark(cargo,ROUTE,"");
        inv.setChanged();
        if(bag==null || slot<0 || slot>=4096 || cargo==bag) return;
        try {
            Storage storage=BagStorage.open(p,bag);
            if(storage!=null) inv.setItem(index,storage.put(slot,cargo));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { warn(e); }
    }

    // No cached copies or death records. A grave, pickup or command must return the real cargo.
    public static void recover(ServerPlayer p) {
        if(!p.isAlive() || p.isSpectator() || p.containerMenu!=p.inventoryMenu) return;
        var inv=p.getInventory();
        int size=Math.min(41,inv.getContainerSize());
        Set<ItemStack> equipped=null;
        for(int index=0;index<size;index++) {
            ItemStack s=inv.getItem(index);
            if(s.isEmpty()) continue;
            String route=BagStorage.read(s,ROUTE);
            if(route.isEmpty()) continue;
            Rules r=Rules.get(p.getServer());
            ItemStack target=null;
            int slot=-1;
            if(r!=null && r.enabled && r.refillBags && !r.portable(s) && route.indexOf(':')==36) {
                try { slot=Integer.parseInt(route.substring(37)); } catch(NumberFormatException ignored) {}
                String id=route.substring(0,36);
                if(equipped==null) equipped=Slots.equipped(p);
                var candidates=new ArrayList<>(equipped);
                for(int i=0;i<size;i++) candidates.add(inv.getItem(i));
                for(ItemStack bag:candidates) {
                    if(bag.getCount()==1 && id.equals(BagStorage.read(bag,BAG)) && r.portable(bag)) {
                        if(target!=null && target!=bag) { target=null; break; }
                        target=bag;
                    }
                }
            }
            transfer(p,index,target,slot);
        }
    }
}
