package archives.tater.penchant.mixin.effect;

import archives.tater.penchant.enchantment.UnbreakableTooltip;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings("ConstantValue")
@Mixin(ItemStack.class)
public class ItemStackMixin {

    @WrapOperation(
            method = "addUnitComponentToTooltip",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z")
    )
    private boolean unbreakableEnchantmentTooltip(ItemStack instance, DataComponentType<Unit> dataComponentType, Operation<Boolean> original) {
        return original.call(instance, dataComponentType) || dataComponentType == DataComponents.UNBREAKABLE && UnbreakableTooltip.showTooltip((ItemStack) (Object) this);
    }
}
