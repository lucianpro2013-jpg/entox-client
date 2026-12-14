package dev.enyx.client.module;

import com.mojang.blaze3d.platform.InputConstants;
import dev.enyx.client.gui.ClickGuiScreen;
import dev.enyx.client.module.client.*;
import dev.enyx.client.module.combat.*;
import dev.enyx.client.module.movement.*;
import dev.enyx.client.module.player.*;
import dev.enyx.client.module.render.*;
import dev.enyx.client.util.Safety;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();
    private static final Set<Integer> held = new HashSet<>();

    public static void init() {
        ALL.addAll(List.of(
            new KillAura(), new AimAssist(), new AutoClicker(), new Reach(), new Criticals(), new TriggerBot(), new Velocity(),
            new Sprint(), new Fly(), new Speed(), new Step(), new NoSlow(), new Scaffold(), new Spider(),
            new AntiFire(), new NoFall(), new FastPlace(), new FastBreak(), new InventoryMove(),
            new Freecam(), new Esp(), new PlayerEsp(), new ItemEsp(), new Tracers(), new Fullbright(), new Nametags(), new HudEditor(),
            new Hud(), new CpsCounter(), new Keystrokes(), new Coordinates(), new Crosshair(), new FpsOptimizer(), new ThemeModule()));
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module m : ALL) if (type.isInstance(m)) return type.cast(m);
        throw new IllegalStateException("Unknown module " + type);
    }

    /** Safe to call from mixins before init. */
    public static boolean running(Class<? extends Module> type) {
        for (Module m : ALL) if (type.isInstance(m)) return m.running;
        return false;
    }

    /** Marks a key as already handled so it does not fire again this press. */
    public static void consume(int key) { held.add(key); }

    /** Restores anything modules changed, such as video settings, before the game exits. */
    public static void shutdown() {
        for (Module m : ALL) if (m.running) { m.running = false; m.onDisable(); }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        pollKeys(mc);
        boolean inWorld = mc.player != null && mc.level != null && mc.gameMode != null;
        boolean allowed = inWorld && Safety.allowed();
        for (Module m : ALL) {
            boolean want = m.enabled && inWorld && (!m.cheat || allowed);
            if (!want && !m.persistent) m.enabled = false;
            if (want != m.running) {
                m.running = want;
                if (want) m.onEnable(); else m.onDisable();
            }
            if (m.running) m.onTick();
        }
    }

    private static void pollKeys(Minecraft mc) {
        boolean free = mc.gui.screen() == null;
        if (pressed(mc, org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT) && free) mc.gui.setScreen(new ClickGuiScreen(null));
        for (Module m : ALL) {
            if (m.key < 0 || !pressed(mc, m.key) || !free) continue;
            m.toggle();
            if (m.enabled && m.cheat && mc.player != null && !Safety.allowed())
                mc.player.sendSystemMessage(Component.literal("[ENYX] " + m.name + " is locked on this server."));
        }
    }

    /** True only on the tick a key goes down. */
    private static boolean pressed(Minecraft mc, int key) {
        boolean down = InputConstants.isKeyDown(mc.getWindow(), key);
        if (!down) { held.remove(key); return false; }
        return held.add(key);
    }
}
