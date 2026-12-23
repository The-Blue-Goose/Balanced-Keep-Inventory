package dev.balanced;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

class Version {
    static boolean soulbound(ItemStack s, java.util.Set<String> ids) {
        if (!s.isEnchanted()) return false;
        var tags = s.getEnchantmentTags();
        for (int i = 0; i < tags.size(); i++) {
            var tag = tags.getCompound(i);
            if (tag.getInt("lvl") > 0 && Soulbound.matches(ids, tag.getString("id"))) return true;
        }
        return false;
    }

    static boolean vanishes(ItemStack s) {
        return EnchantmentHelper.hasVanishingCurse(s);
    }
}
