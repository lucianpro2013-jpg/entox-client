package dev.enyx.client.mixin;

import dev.enyx.client.util.Glow;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "extractRenderState", at = @At(value = "FIELD",
        target = "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;outlineColor:I",
        opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void enyx$outlineColour(T entity, S state, float partialTicks, CallbackInfo ci) {
        int colour = Glow.colour(entity);
        if (colour != 0) state.outlineColor = colour;
    }
}
