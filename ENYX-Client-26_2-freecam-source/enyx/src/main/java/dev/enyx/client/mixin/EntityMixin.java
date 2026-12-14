package dev.enyx.client.mixin;

import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.combat.Velocity;
import dev.enyx.client.module.render.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hit knockback, and mouse look while in Freecam. */
@Mixin(Entity.class)
public class EntityMixin {
    @ModifyVariable(method = "lerpMotion(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), argsOnly = true)
    private Vec3 enyx$scaleKnockback(Vec3 motion) {
        if ((Object) this != Minecraft.getInstance().player || !ModuleManager.running(Velocity.class)) return motion;
        return ModuleManager.get(Velocity.class).scale(motion);
    }

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void enyx$freecamLook(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) return;
        Freecam freecam = Freecam.current();
        if (freecam == null) return;
        freecam.motion().turn(yaw, pitch);
        ci.cancel();
    }
}
