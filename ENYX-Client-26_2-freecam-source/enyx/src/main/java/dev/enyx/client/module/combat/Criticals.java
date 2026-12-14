package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class Criticals extends Module {
    public static void beforeAttack() {
        if (!dev.enyx.client.module.ModuleManager.running(Criticals.class)) return;
        var p = mc.player;
        if (p == null || !p.onGround() || p.isInWater() || p.isInLava() || p.isPassenger()) return;
        p.connection.send(new ServerboundMovePlayerPacket.Pos(p.getX(), p.getY() + 0.0625, p.getZ(), false, p.horizontalCollision));
        p.connection.send(new ServerboundMovePlayerPacket.Pos(p.getX(), p.getY(), p.getZ(), false, p.horizontalCollision));
    }

    public Criticals() { super("Criticals", Category.COMBAT, true, "Turns ground hits into critical hits with a tiny packet hop"); }
}
