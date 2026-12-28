package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantEntityTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class EntityTagGenerator extends FabricTagProvider.EntityTypeTagProvider {
    public EntityTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(PenchantEntityTags.KILL_LEVELS_UP_EQUIPMENT);
    }

    private FabricTagProvider<EntityType<?>>.FabricTagBuilder builder(TagKey<EntityType<?>> tag) {
        return getOrCreateTagBuilder(tag);
    }
}
