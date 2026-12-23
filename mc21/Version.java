package dev.balanced;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

class Version {
    static boolean soulbound(ItemStack s, java.util.Set<String> ids) {
        if (!s.isEnchanted()) return false;
        for (var holder : s.getEnchantments().keySet()) {
            var key = holder.unwrapKey().orElse(null);
            if (key != null && Soulbound.matches(ids, key.location().toString())) return true;
        }
        return false;
    }

    static boolean vanishes(ItemStack s) {
        return EnchantmentHelper.has(
                s,
                net.minecraft.world.item.enchantment.EnchantmentEffectComponents
                        .PREVENT_EQUIPMENT_DROP);
    }
}
