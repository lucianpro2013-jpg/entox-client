package dev.enyx.client.mixin;

import dev.enyx.client.module.render.Freecam;
import dev.enyx.client.util.Glow;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ESP uses the vanilla glowing outline. Freecam blocks clicks from reaching the player. */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void enyx$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Glow.colour(entity) != 0) cir.setReturnValue(true);
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void enyx$noAttack(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.current() != null) cir.setReturnValue(false);
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void enyx$noUse(CallbackInfo ci) {
        if (Freecam.current() != null) ci.cancel();
    }

    @Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
    private void enyx$noPick(CallbackInfo ci) {
        if (Freecam.current() != null) ci.cancel();
    }

    /** Passing false lets vanilla stop any block it was already breaking. */
    @ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
    private boolean enyx$noMining(boolean down) {
        return down && Freecam.current() == null;
    }
}
