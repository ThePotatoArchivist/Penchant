package archives.tater.penchant.client;

import archives.tater.penchant.mixin.client.keymapping.KeyMappingAccessor;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class KeyMappingExt extends KeyMapping {
    public KeyMappingExt(String name, Type type, int key, String category) {
        super(name, type, key, category);
    }

    public boolean isDownAnywhere() {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), ((KeyMappingAccessor) this).getKey().getValue());
    }
}
