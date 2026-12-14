package dev.enyx.client.module.player;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class NoFall extends Module {
    @Override protected void onTick() {
        var p = player();
        if (p.fallDistance > 2 && !p.isFallFlying())
            p.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, p.horizontalCollision));
    }

    public NoFall() { super("NoFall", Category.PLAYER, true, "Cancels fall damage"); }
}
