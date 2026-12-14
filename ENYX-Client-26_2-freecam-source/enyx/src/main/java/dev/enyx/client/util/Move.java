package dev.enyx.client.util;

import dev.enyx.client.module.render.Freecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class Move {
    /** Horizontal velocity for the movement keys currently held, at the given blocks per tick. */
    public static Vec3 input(double speed, double y) {
        Minecraft mc = Minecraft.getInstance();
        double f = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double s = (mc.options.keyLeft.isDown() ? 1 : 0) - (mc.options.keyRight.isDown() ? 1 : 0);
        double length = Math.hypot(f, s);
        if (length == 0 || mc.gui.screen() != null || Freecam.current() != null) return new Vec3(0, y, 0);
        double yaw = Math.toRadians(mc.player.getYRot()), k = speed / length;
        return new Vec3((-Math.sin(yaw) * f + Math.cos(yaw) * s) * k, y, (Math.cos(yaw) * f + Math.sin(yaw) * s) * k);
    }
}
