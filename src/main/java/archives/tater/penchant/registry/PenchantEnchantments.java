package archives.tater.penchant.registry;

import archives.tater.penchant.Penchant;
import archives.tater.penchant.enchantment.UnbreakableTooltip;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

public class PenchantEnchantments {
    private static <T> DataComponentType<T> registerEnchantmentEffect(String path, Codec<T> codec) {
        return Registry.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, Penchant.id(path), DataComponentType.<T>builder().persistent(codec).build());
    }

    public static final DataComponentType<List<UnbreakableTooltip>> UNBREAKABLE_TOOLTIP = registerEnchantmentEffect("unbreakable_tooltip", UnbreakableTooltip.CODEC.listOf());

    public static void init() {

    }
}
