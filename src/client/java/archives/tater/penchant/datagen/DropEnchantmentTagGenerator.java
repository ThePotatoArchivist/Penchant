package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantEnchantmentTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.concurrent.CompletableFuture;

public class DropEnchantmentTagGenerator extends FabricTagProvider<Enchantment> {
    public DropEnchantmentTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, Registries.ENCHANTMENT, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(PenchantEnchantmentTags.IGNORE_GUARANTEED_DROP)
                .forceAddTag(PenchantEnchantmentTags.COMMON);
    }

    private FabricTagProvider<Enchantment>.FabricTagBuilder builder(TagKey<Enchantment> tag) {
        return getOrCreateTagBuilder(tag);
    }
}
