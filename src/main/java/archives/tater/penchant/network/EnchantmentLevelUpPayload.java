package archives.tater.penchant.network;

import archives.tater.penchant.Penchant;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantmentLevelUpPayload(ItemStack stack, Holder<Enchantment> enchantment, int level) implements CustomPacketPayload {
    public static final Type<EnchantmentLevelUpPayload> TYPE = new Type<>(Penchant.id("enchantment_level_up"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentLevelUpPayload> CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, EnchantmentLevelUpPayload::stack,
            Enchantment.STREAM_CODEC, EnchantmentLevelUpPayload::enchantment,
            ByteBufCodecs.INT, EnchantmentLevelUpPayload::level,
            EnchantmentLevelUpPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
