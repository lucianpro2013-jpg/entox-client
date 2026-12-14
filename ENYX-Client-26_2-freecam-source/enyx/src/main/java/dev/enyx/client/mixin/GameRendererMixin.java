package dev.enyx.client.mixin;

import dev.enyx.client.module.render.Freecam;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No floating hand or block outline while the camera is away from the player. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void enyx$hideHand(CallbackInfo ci) {
        if (Freecam.current() != null) ci.cancel();
    }

    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void enyx$hideOutline(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.current() != null) cir.setReturnValue(false);
    }
}
