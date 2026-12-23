package dev.balanced.mixin;

import dev.balanced.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Move actual stacks out of reach of drop collectors. Never recreate a stack from a pre-death copy.
@Mixin(value=ServerPlayer.class, priority=1500)
public abstract class PlayerMixin {
    @Unique private ItemStack[] balanced$held, balanced$remainders;
    @Unique private long balanced$mask, balanced$taxSlots;
    @Unique private int balanced$floor;
    @Unique private int balanced$points, balanced$wear;
    @Unique private int balanced$level, balanced$total;
    @Unique private float balanced$progress;

    @Inject(method="die", at=@At("HEAD"))
    private void balanced$begin(DamageSource cause, CallbackInfo ci) {
        ServerPlayer p = (ServerPlayer)(Object)this;
        if (balanced$held != null) return;
        balanced$mask = 0;
        balanced$points = 0;
        Legacy rules = Legacy.INSTANCE;
        if (!rules.enabled || p.isSpectator() || p.level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) return;
        if (rules.pvp && cause!=null && cause.getEntity() instanceof ServerPlayer && cause.getEntity()!=p) return;
        net.minecraft.world.entity.player.Inventory inv = p.inventory;
        int size = Math.min(41,inv.getContainerSize());
        int[] shares = rules.extra == 0 ? null : new int[size];
        long protectedSlots = 0;
        // Decide every slot before mutating inventory.
        for (int i=0; i<size; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || rules.vanishing && net.minecraft.world.item.enchantment.EnchantmentHelper.hasVanishingCurse(s)) continue;
            if (!rules.soulbound.isEmpty() && s.isEnchanted()) {
                net.minecraft.nbt.ListTag tags=s.getEnchantmentTags();
                boolean delegated=false;
                for(int j=0;j<tags.size();j++) {
                    net.minecraft.nbt.CompoundTag tag=tags.getCompound(j);
                    if(tag.getInt("lvl")>0 && Soulbound.matches(rules.soulbound,tag.getString("id"))) { delegated=true; break; }
                }
                if(delegated)continue;
            }
            net.minecraft.world.item.Item item=s.getItem();
            String id=net.minecraft.core.Registry.ITEM.getKey(item).toString();
            boolean armor = item instanceof net.minecraft.world.item.ArmorItem || item instanceof net.minecraft.world.item.ElytraItem;
            boolean tool = item instanceof net.minecraft.world.item.TieredItem || item instanceof net.minecraft.world.item.BowItem ||
                item instanceof net.minecraft.world.item.ShearsItem || item instanceof net.minecraft.world.item.FishingRodItem ||
                item instanceof net.minecraft.world.item.TridentItem || item instanceof net.minecraft.world.item.ShieldItem ||
                item instanceof net.minecraft.world.item.CrossbowItem || item instanceof net.minecraft.world.item.FlintAndSteelItem;
            int decision=rules.decision(id,s.isDamageableItem(),tool,armor,i);
            if (decision == 1) protectedSlots |= 1L << i;
            else if (decision == 0 && shares != null) shares[i] = s.getCount();
        }
        if (shares != null) rules.allocate(shares);
        balanced$held = new ItemStack[size];
        balanced$wear = rules.wear;
        balanced$floor = rules.wearFloor;
        long eligible = 0;
        for (int i=0; i<size; i++) {
            ItemStack stack = inv.getItem(i);
            int count = (protectedSlots & (1L << i)) != 0 ? stack.getCount() : shares == null ? 0 : shares[i];
            if (count <= 0) continue;
            if (count >= stack.getCount()) balanced$held[i] = inv.removeItemNoUpdate(i);
            else {
                if (balanced$remainders == null) balanced$remainders = new ItemStack[size];
                balanced$remainders[i] = stack;
                balanced$held[i] = stack.split(count);
            }
            balanced$mask |= 1L << i;
            if (rules.wear > 0 && balanced$held[i].isDamageableItem() && !rules.portable(net.minecraft.core.Registry.ITEM.getKey(balanced$held[i].getItem()).toString())) eligible |= 1L << i;
        }
        balanced$taxSlots = DurabilityTax.select(eligible,rules.wearCoverage,java.util.concurrent.ThreadLocalRandom.current());
        balanced$level = p.experienceLevel;
        balanced$total = p.totalExperience;
        balanced$progress = p.experienceProgress;
        balanced$points = rules.retained(balanced$level,balanced$progress,p.getXpNeededForNextLevel());

        if (!rules.xp.equals("NONE")) {
            p.experienceLevel = p.totalExperience = 0;
            p.experienceProgress = 0;
        }
    }

    // On cancellation the living player gets everything back. On real deaths the
    // original player owns the retained stacks until vanilla creates the new one.
    @Inject(method="die", at=@At("RETURN"))
    private void balanced$finish(DamageSource cause, CallbackInfo ci) {
        if (balanced$held == null) return;
        ServerPlayer p = (ServerPlayer)(Object)this;
        for (int i=0; i<balanced$held.length; i++) {
            ItemStack s = balanced$held[i];
            if (s == null) continue;
            ItemStack left = p.inventory.getItem(i);
            // If death was cancelled before drops, rejoin only our own split.
            if (!left.isEmpty() && balanced$remainders != null && left == balanced$remainders[i]) {
                left.grow(s.getCount());
                continue;
            }
            if (!left.isEmpty()) {
                p.drop(p.inventory.removeItemNoUpdate(i),false);
            }
            p.inventory.setItem(i,s);
        }
        balanced$held = balanced$remainders = null;
        p.experienceLevel = balanced$level;
        p.totalExperience = balanced$total;
        p.experienceProgress = balanced$progress;
    }

    @Inject(method="addAdditionalSaveData", at=@At("TAIL"))
    private void balanced$save(CompoundTag tag, CallbackInfo ci) {
        if (((ServerPlayer)(Object)this).getHealth() <= 0) {
            tag.putLong("BalancedSlots", balanced$mask);
            tag.putInt("BalancedXP", balanced$points);
            tag.putInt("BalancedWear", balanced$wear);
            // The sign bit distinguishes a deliberate empty selection from a pre-0.2.3 save.
            tag.putLong("BalancedTaxSlots", balanced$taxSlots | Long.MIN_VALUE);
            tag.putInt("BalancedFloor", balanced$floor);
        }
    }

    @Inject(method="readAdditionalSaveData", at=@At("TAIL"))
    private void balanced$load(CompoundTag tag, CallbackInfo ci) {
        balanced$mask = tag.getLong("BalancedSlots");
        balanced$points = tag.getInt("BalancedXP");
        balanced$wear = tag.getInt("BalancedWear");
        long saved = tag.getLong("BalancedTaxSlots");
        balanced$taxSlots = saved == 0 ? balanced$mask : saved & Long.MAX_VALUE;
        balanced$floor = saved == 0 ? 1 : tag.getInt("BalancedFloor");
    }

    @Inject(method="restoreFrom", at=@At("TAIL"))
    private void balanced$restore(ServerPlayer old, boolean alive, CallbackInfo ci) {
        if (alive || old.level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) return;
        PlayerMixin data = (PlayerMixin)(Object)old;
        ServerPlayer p = (ServerPlayer)(Object)this;
        net.minecraft.world.entity.player.Inventory inv = p.inventory;
        for (int i=0; i<Math.min(41,Math.min(inv.getContainerSize(),old.inventory.getContainerSize())); i++) {
            if ((data.balanced$mask & (1L<<i)) == 0) continue;
            ItemStack s = old.inventory.removeItemNoUpdate(i);
            if (s.isEmpty()) continue;
            if ((data.balanced$taxSlots & (1L<<i)) != 0 && s.isDamageableItem()) {
                int max = s.getMaxDamage();
                int damage = DurabilityTax.damage(max,s.getDamageValue(),data.balanced$wear,data.balanced$floor);
                if (data.balanced$floor == 0 && max > 0 && damage >= max) continue;
                if (damage != s.getDamageValue()) s.setDamageValue(damage);
            }
            if (inv.getItem(i).isEmpty()) inv.setItem(i,s);
            else if (inv.getItem(i) != s && !inv.add(s)) p.drop(s,false);
        }
        data.balanced$mask = 0;
        if (data.balanced$points > 0 && p.experienceLevel == 0 && p.experienceProgress == 0)
            p.giveExperiencePoints(data.balanced$points);
        data.balanced$points = 0;
    }
}
