package archives.tater.penchant.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import org.jetbrains.annotations.Contract;

@Mixin(EnchantmentHelper.class)
public interface EnchantmentHelperAccessor {
    @SuppressWarnings("Contract")
    @Contract("_ -> _")
    @Invoker
    static DataComponentType<ItemEnchantments> callGetComponentType(ItemStack stack) {
        throw new UnsupportedOperationException();
    }
}
