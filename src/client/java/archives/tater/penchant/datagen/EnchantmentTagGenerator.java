package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantEnchantmentTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.TagUtil;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.concurrent.CompletableFuture;

public class EnchantmentTagGenerator extends FabricTagProvider<Enchantment> {

    public EnchantmentTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.ENCHANTMENT, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        builder(PenchantEnchantmentTags.DISABLED);
        builder(PenchantEnchantmentTags.NO_LEVELING);
        builder(PenchantEnchantmentTags.IGNORE_GUARANTEED_DROP);

        builder(PenchantEnchantmentTags.COMMON);
        builder(PenchantEnchantmentTags.UNCOMMON);
        builder(PenchantEnchantmentTags.RARE);
        builder(PenchantEnchantmentTags.UNIQUE);

        builder(PenchantEnchantmentTags.ON_RANDOM_LOOT_BOOKS)
                .forceAddTag(EnchantmentTags.ON_RANDOM_LOOT);

        builder(EnchantmentTags.IN_ENCHANTING_TABLE)
                .removeTag(PenchantEnchantmentTags.DISABLED);
        builder(EnchantmentTags.TRADEABLE)
                .removeTag(PenchantEnchantmentTags.DISABLED);
        builder(EnchantmentTags.ON_RANDOM_LOOT)
                .removeTag(PenchantEnchantmentTags.DISABLED);
        builder(EnchantmentTags.ON_TRADED_EQUIPMENT)
                .removeTag(PenchantEnchantmentTags.DISABLED);
        builder(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT)
                .removeTag(PenchantEnchantmentTags.DISABLED);

        builder(TagKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(TagUtil.C_TAG_NAMESPACE, "hidden_from_recipe_viewers")))
                .addTag(PenchantEnchantmentTags.DISABLED);
    }

    private FabricTagProvider<Enchantment>.FabricTagBuilder builder(TagKey<Enchantment> tag) {
        return getOrCreateTagBuilder(tag);
    }
}
