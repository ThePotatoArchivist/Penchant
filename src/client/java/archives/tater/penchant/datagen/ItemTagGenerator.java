package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.fabricmc.fabric.api.tag.convention.v2.TagUtil;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ItemTagGenerator extends FabricTagProvider.ItemTagProvider {
    public ItemTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(PenchantItemTags.MAX_LEVEL_ENCHANTMENTS)
                .addOptionalTag(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("harnesses")))
                .addTag(PenchantItemTags.C_HORSE_ARMORS)
                .addOptionalTag(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "nautilus_armors")))
                .addOptional(createKey("enderscape", "magnia_attractor"))
                .addOptional(createKey("legendarysurvivaloverhaul", "canteen"))
                .addOptional(createKey("legendarysurvivaloverhaul", "large_canteen"));

        builder(PenchantItemTags.PROPORTIONAL_ENCHANTMENT_PROGRESS)
                .forceAddTag(ItemTags.ARMOR_ENCHANTABLE)
                .forceAddTag(ConventionalItemTags.SHIELD_TOOLS);

        builder(PenchantItemTags.LEVEL_UP_BY_KILLING)
                .forceAddTag(ItemTags.ARMOR_ENCHANTABLE)
                .forceAddTag(ConventionalItemTags.SHIELD_TOOLS);

        builder(PenchantItemTags.DEFAULT_PROGRESS_COST_FACTOR_ONE)
                .forceAddTag(ConventionalItemTags.BOW_TOOLS)
                .forceAddTag(ConventionalItemTags.CROSSBOW_TOOLS);

        builder(PenchantItemTags.LEVEL_UP_BY_USE)
                .addOptional(createKey("enderscape", "mirror"));

        valueLookupBuilder(PenchantItemTags.ENCHANTMENT_CONTAINERS)
                .add(Items.BOOK)
                .add(Items.ENCHANTED_BOOK);

        valueLookupBuilder(PenchantItemTags.ENCHANTMENT_FUEL)
                .add(Items.LAPIS_LAZULI);

        valueLookupBuilder(PenchantItemTags.C_HORSE_ARMORS)
                .add(Items.LEATHER_HORSE_ARMOR)
                .add(Items.IRON_HORSE_ARMOR)
                .add(Items.GOLDEN_HORSE_ARMOR)
                .add(Items.DIAMOND_HORSE_ARMOR);
    }

    private FabricTagProvider<Item>.FabricTagBuilder builder(TagKey<Item> tag) {
        return getOrCreateTagBuilder(tag);
    }

    private FabricTagProvider<Item>.FabricTagBuilder valueLookupBuilder(TagKey<Item> tag) {
        return getOrCreateTagBuilder(tag);
    }

    private static ResourceKey<Item> createKey(String namespace, String path) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, path));
    }
}
