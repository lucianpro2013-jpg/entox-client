package dev.enyx.client.module.player;

import com.mojang.blaze3d.platform.InputConstants;
import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

public final class InventoryMove extends Module {
    @Override protected void onTick() {
        if (!(mc.gui.screen() instanceof AbstractContainerScreen<?>) || mc.gui.screen() instanceof CreativeModeInventoryScreen) return;
        var o = mc.options;
        for (KeyMapping k : new KeyMapping[] { o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keySprint }) {
            InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(k);
            if (key.getType() == InputConstants.Type.KEYSYM) k.setDown(InputConstants.isKeyDown(mc.getWindow(), key.getValue()));
        }
    }

    public InventoryMove() { super("InventoryMove", Category.PLAYER, true, "Keep walking while an inventory is open"); }
}
