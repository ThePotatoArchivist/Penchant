package archives.tater.penchant.enchantment;

import archives.tater.penchant.registry.PenchantEnchantments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Optional;

public record UnbreakableTooltip(MinMaxBounds.Ints level, ItemPredicate item) {

    public UnbreakableTooltip() { this(MinMaxBounds.Ints.ANY, ANY_ITEM); }
    public UnbreakableTooltip(MinMaxBounds.Ints level) { this(level, ANY_ITEM); }
    public UnbreakableTooltip(ItemPredicate item) { this(MinMaxBounds.Ints.ANY, item); }

    public boolean test(ItemStack stack, int level) {
        return this.level.matches(level) && item.test(stack);
    }

    public static boolean showTooltip(ItemStack stack) {
        var itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        for (var entry : itemEnchantments.entrySet())
             for (var effect : entry.getKey().value().getEffects(PenchantEnchantments.UNBREAKABLE_TOOLTIP))
                 if (effect.test(stack, entry.getIntValue()))
                     return true;
        return false;
    }

    public static final ItemPredicate ANY_ITEM = new ItemPredicate(Optional.empty(), MinMaxBounds.Ints.ANY, DataComponentMatchers.ANY);

    public static final Codec<UnbreakableTooltip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MinMaxBounds.Ints.CODEC.optionalFieldOf("level", MinMaxBounds.Ints.ANY).forGetter(UnbreakableTooltip::level),
            ItemPredicate.CODEC.optionalFieldOf("item", ANY_ITEM).forGetter(UnbreakableTooltip::item)
    ).apply(instance, UnbreakableTooltip::new));
}
