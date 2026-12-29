package archives.tater.penchant.datagen;

import net.minecraft.SharedConstants;
import net.minecraft.data.DataProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.world.flag.FeatureFlagSet;

import java.util.Optional;

public class PackMetaGen {

    private PackMetaGen() {}

    public static DataProvider.Factory<PackMetadataGenerator> pack(Identifier id) {
        return pack(id, FeatureFlagSet.of());
    }

    @SuppressWarnings("deprecation")
    public static DataProvider.Factory<PackMetadataGenerator> pack(Identifier id, FeatureFlagSet flags) {
        return output -> {
            var generator = new PackMetadataGenerator(output);
            generator.add(PackMetadataSection.TYPE, new PackMetadataSection(
                    Component.translatable(id.toLanguageKey("dataPack", "description")),
                    SharedConstants.DATA_PACK_FORMAT,
                    Optional.empty()
            ));
            if (!flags.isEmpty())
                generator.add(FeatureFlagsMetadataSection.TYPE, new FeatureFlagsMetadataSection(flags));
            return generator;
        };
    }
}
