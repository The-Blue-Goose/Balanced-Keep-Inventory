package dev.balanced;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
class Version {
    static boolean vanishes(ItemStack s) { return EnchantmentHelper.has(s, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP); }
}
