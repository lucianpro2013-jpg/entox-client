package dev.enyx.client.module.render;

import com.mojang.blaze3d.platform.InputConstants;
import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.FreecamMotion;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Moves only the render camera. The player stays the camera entity, so the server keeps
 * getting normal position updates, but the player's input is swapped for an idle one.
 */
public final class Freecam extends Module {
    public final Setting speed = add(Setting.number("Camera speed", 0.6, 0.1, 3, 0.05));
    public final Setting smooth = add(Setting.bool("Smooth movement", true));

    private final FreecamMotion motion = new FreecamMotion();
    /** The player and world Freecam started in. A change of either ends it. */
    private LocalPlayer owner;
    private ClientLevel level;
    private ClientInput saved, idle;
    private boolean oldSmartCull;

    public Freecam() {
        super("Freecam", Category.RENDER, true, "Fly the camera around while your player stays put");
        persistent = false;
    }

    /** The module if it is controlling the camera right now, otherwise null. */
    public static Freecam current() {
        if (!ModuleManager.running(Freecam.class)) return null;
        Freecam f = ModuleManager.get(Freecam.class);
        return f.enabled && f.owner != null && mc.player == f.owner && mc.level == f.level ? f : null;
    }

    public FreecamMotion motion() { return motion; }

    @Override protected void onEnable() {
        owner = player();
        level = mc.level;
        Vec3 eye = owner.getEyePosition();
        motion.reset(eye.x, eye.y, eye.z, owner.getYRot(), owner.getXRot());
        saved = owner.input;
        idle = new ClientInput();
        // Stay sneaking if already sneaking, so enabling at a ledge does not drop the player.
        idle.keyPresses = new Input(false, false, false, false, false, saved.keyPresses.shift(), false);
        owner.input = idle;
        // Without this, chunks vanish when the camera is inside blocks.
        oldSmartCull = mc.smartCull;
        mc.smartCull = false;
    }

    @Override protected void onTick() {
        if (mc.player != owner || mc.level != level || !owner.isAlive()) {
            enabled = false;
            return;
        }
        boolean free = mc.gui.screen() == null;
        var o = mc.options;
        int forward = free ? axis(o.keyUp.isDown(), o.keyDown.isDown()) : 0;
        int left = free ? axis(o.keyLeft.isDown(), o.keyRight.isDown()) : 0;
        // Left Shift is read directly so that "toggle sneak" cannot leave the camera sinking.
        boolean descend = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT);
        int up = free ? axis(o.keyJump.isDown(), descend) : 0;
        motion.tick(forward, left, up, speed.num(), smooth.on());
    }

    @Override protected void onDisable() {
        if (owner == null) return;
        if (owner.input == idle) owner.input = saved;
        mc.smartCull = oldSmartCull;
        owner = null;
        level = null;
        saved = idle = null;
    }

    private static int axis(boolean positive, boolean negative) {
        return (positive ? 1 : 0) - (negative ? 1 : 0);
    }
}
