package dev.enyx.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.combat.Velocity;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Explosion knockback. */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @ModifyExpressionValue(method = "handleExplosion", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;playerKnockback()Ljava/util/Optional;"))
    private Optional<Vec3> enyx$scaleExplosion(Optional<Vec3> original) {
        if (!ModuleManager.running(Velocity.class)) return original;
        return original.map(ModuleManager.get(Velocity.class)::scale);
    }
}
