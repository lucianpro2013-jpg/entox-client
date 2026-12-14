package dev.enyx.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.movement.NoSlow;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean enyx$noSlow(boolean using) {
        return using && !ModuleManager.running(NoSlow.class);
    }
}
