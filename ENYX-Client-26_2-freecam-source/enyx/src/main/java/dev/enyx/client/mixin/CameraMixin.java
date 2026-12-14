package dev.enyx.client.mixin;

import dev.enyx.client.gui.HudRenderer;
import dev.enyx.client.module.render.Freecam;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "calculateFov", at = @At("RETURN"))
    private void enyx$captureFov(CallbackInfoReturnable<Float> cir) {
        HudRenderer.fov = cir.getReturnValueF();
    }

    /** Runs after vanilla has placed the camera, so this also overrides third person. */
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void enyx$freecam(float partialTicks, CallbackInfo ci) {
        Freecam freecam = Freecam.current();
        if (freecam == null) return;
        var m = freecam.motion();
        setRotation(m.yaw(), m.pitch());
        setPosition(m.x(partialTicks), m.y(partialTicks), m.z(partialTicks));
        // Makes the game draw your own body.
        detached = true;
    }
}
