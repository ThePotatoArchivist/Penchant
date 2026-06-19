package archives.tater.penchant.registry;

import archives.tater.penchant.Penchant;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class PenchantModules {
    public static final ResourceLocation DURABILITY_REWORK = Penchant.id("durability_rework");
    public static final ResourceLocation BOOKSHELF_PLACEMENT = Penchant.id("bookshelf_placement");
    public static final ResourceLocation TABLE_REWORK = Penchant.id("table_rework");
    public static final ResourceLocation NO_ANVIL_BOOKS = Penchant.id("no_anvil_books");
    public static final ResourceLocation LOOT_REWORK = Penchant.id("loot_rework");
    public static final ResourceLocation GUARANTEED_DROPS = Penchant.id("guaranteed_drops");
    public static final ResourceLocation REDUCED_CURSES = Penchant.id("reduced_curses");

    private static void registerPack(ResourceLocation id) {
        registerPack(id, ResourcePackActivationType.DEFAULT_ENABLED);
    }

    private static void registerPack(ResourceLocation id, ResourcePackActivationType activationType) {
        ResourceManagerHelper.registerBuiltinResourcePack(
                id,
                FabricLoader.getInstance().getModContainer(Penchant.MOD_ID).orElseThrow(),
                Component.translatable(id.toLanguageKey("dataPack", "name")),
                activationType
        );
    }

    public static void init() {
        registerPack(DURABILITY_REWORK);
        registerPack(BOOKSHELF_PLACEMENT);
        registerPack(TABLE_REWORK);
        registerPack(NO_ANVIL_BOOKS);
        registerPack(LOOT_REWORK);
        registerPack(GUARANTEED_DROPS);
        registerPack(REDUCED_CURSES, ResourcePackActivationType.NORMAL);
    }
}
