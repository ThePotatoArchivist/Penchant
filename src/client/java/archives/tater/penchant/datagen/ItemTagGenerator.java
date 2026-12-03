package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public class ItemTagGenerator extends FabricTagProvider.ItemTagProvider {
    public ItemTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        getOrCreateTagBuilder(PenchantItemTags.PROPORTIONAL_ENCHANTMENT_PROGRESS)
                .forceAddTag(ItemTags.ARMOR_ENCHANTABLE)
                .forceAddTag(ConventionalItemTags.SHIELD_TOOLS);

        getOrCreateTagBuilder(PenchantItemTags.LEVEL_UP_BY_KILLING)
                .forceAddTag(ItemTags.ARMOR_ENCHANTABLE)
                .forceAddTag(ConventionalItemTags.SHIELD_TOOLS);
    }
}
