package archives.tater.penchant.mixin.effect;

import archives.tater.penchant.enchantment.UnbreakableTooltip;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Unbreakable;

@SuppressWarnings("ConstantValue")
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Unique
    private static final Unbreakable UNBREAKABLE = new Unbreakable(true);

    @SuppressWarnings("unchecked")
    @WrapOperation(
            method = "addToTooltip",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
    )
    private <T> T unbreakableEnchantmentTooltip(ItemStack instance, DataComponentType<T> dataComponentType, Operation<T> original) {
        return dataComponentType == DataComponents.UNBREAKABLE && UnbreakableTooltip.showTooltip((ItemStack) (Object) this) ? (T) UNBREAKABLE : original.call(instance, dataComponentType);
    }
}
