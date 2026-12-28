package archives.tater.penchant.datagen;

import archives.tater.penchant.registry.PenchantBlockTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends FabricTagProvider.BlockTagProvider {
    public BlockTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        valueLookupBuilder(PenchantBlockTags.DISENCHANTER)
                .add(Blocks.GRINDSTONE);
    }

    private FabricTagProvider<Block>.FabricTagBuilder valueLookupBuilder(TagKey<Block> tag) {
        return getOrCreateTagBuilder(tag);
    }
}
