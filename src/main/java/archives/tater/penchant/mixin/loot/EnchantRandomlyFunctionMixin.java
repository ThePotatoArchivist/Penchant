package archives.tater.penchant.mixin.loot;

import archives.tater.penchant.registry.PenchantEnchantmentTags;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.objectweb.asm.Opcodes;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;

import java.util.Optional;

@Mixin(EnchantRandomlyFunction.class)
public class EnchantRandomlyFunctionMixin {
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @ModifyExpressionValue(
            method = "run",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction;options:Ljava/util/Optional;", opcode = Opcodes.GETFIELD)
    )
    private static Optional<HolderSet<Enchantment>> replaceLootTag(Optional<HolderSet<Enchantment>> original, ItemStack itemStack, LootContext context) {
        if (!itemStack.is(Items.BOOK)) return original;
        if (original.flatMap(HolderSet::unwrapKey).orElse(null) != EnchantmentTags.ON_RANDOM_LOOT) return original;

        return Optional.of(context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(PenchantEnchantmentTags.ON_RANDOM_LOOT_BOOKS));
    }
}
