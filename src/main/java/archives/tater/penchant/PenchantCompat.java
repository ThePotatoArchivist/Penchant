package archives.tater.penchant;

import net.fabricmc.loader.api.FabricLoader;

public class PenchantCompat {
    public static final boolean MODEST_MAGIC_INSTALLED = FabricLoader.getInstance().isModLoaded("modestmagic");

    public static void init() {
    }
}
