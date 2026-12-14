package dev.enyx.client.gui;

import dev.enyx.client.module.Module;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.client.*;
import dev.enyx.client.module.render.Nametags;
import dev.enyx.client.module.render.Tracers;
import dev.enyx.client.util.Projection;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class HudRenderer {
    /** A movable element. When right is set, x is the offset of its right edge from the screen's right. */
    public static final class Element {
        public int x, y, w, h;
        public boolean right;
        Element(int x, int y, boolean right) { this.x = x; this.y = y; this.right = right; }
        public int left(int screenWidth) { return right ? screenWidth + x - w : x; }
    }

    public static final Map<String, Element> ELEMENTS = new LinkedHashMap<>();
    static {
        ELEMENTS.put("watermark", new Element(4, 4, false));
        ELEMENTS.put("modules", new Element(-4, 4, true));
        ELEMENTS.put("coordinates", new Element(4, 24, false));
        ELEMENTS.put("cps", new Element(4, 40, false));
        ELEMENTS.put("keystrokes", new Element(4, 58, false));
    }

    /** Written by CameraMixin each frame. */
    public static float fov = 70;

    private static final Minecraft mc = Minecraft.getInstance();
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;
    private static final ArrayDeque<Long> frames = new ArrayDeque<>();

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("enyx", "hud"), HudRenderer::render);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, delta) -> {
            if (ModuleManager.running(Crosshair.class)) crosshair(g);
            else vanilla.extractRenderState(g, delta);
        });
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (mc.player == null || mc.level == null || mc.gui.screen() instanceof HudEditorScreen) return;
        countClicks();
        long now = System.nanoTime();
        frames.add(now);
        while (now - frames.peekFirst() > 1_000_000_000L) frames.removeFirst();
        world(g, delta.getGameTimeDeltaPartialTick(true));
        elements(g, false);
    }

    private static void countClicks() {
        long now = System.currentTimeMillis(), window = mc.getWindow().handle();
        boolean left = mc.gui.screen() == null && GLFW.glfwGetMouseButton(window, 0) == GLFW.GLFW_PRESS;
        boolean right = mc.gui.screen() == null && GLFW.glfwGetMouseButton(window, 1) == GLFW.GLFW_PRESS;
        if (left && !wasLeft) leftClicks.add(now);
        if (right && !wasRight) rightClicks.add(now);
        wasLeft = left; wasRight = right;
        leftClicks.removeIf(t -> now - t > 1000);
        rightClicks.removeIf(t -> now - t > 1000);
    }

    /** Draws the movable elements. Preview draws all of them so the editor can place them. */
    public static void elements(GuiGraphicsExtractor g, boolean preview) {
        Theme t = Theme.get();
        Hud hud = ModuleManager.get(Hud.class);
        boolean on = preview || hud.running;
        if (on && (preview || hud.watermark.on())) text(g, t, "watermark", List.of("ENYX Client  " + frames.size() + " fps"));
        if (on && (preview || hud.arrayList.on())) {
            List<String> names = ModuleManager.ALL.stream().filter(m -> m.running && m != hud).map(m -> m.name)
                .sorted(Comparator.comparingInt((String s) -> -Draw.width(s))).toList();
            if (names.isEmpty() && preview) names = List.of("Module list");
            text(g, t, "modules", names);
        }
        if (preview || ModuleManager.running(Coordinates.class)) {
            var p = mc.player;
            text(g, t, "coordinates", List.of(p == null ? "XYZ 0 / 64 / 0" : String.format("XYZ %d / %d / %d  %s",
                p.getBlockX(), p.getBlockY(), p.getBlockZ(), p.getDirection().getName())));
        }
        if (preview || ModuleManager.running(CpsCounter.class))
            text(g, t, "cps", List.of("CPS " + leftClicks.size() + " | " + rightClicks.size()));
        if (preview || ModuleManager.running(Keystrokes.class)) keystrokes(g, t);
    }

    private static void text(GuiGraphicsExtractor g, Theme t, String id, List<String> lines) {
        if (lines.isEmpty()) return;
        Element e = ELEMENTS.get(id);
        e.w = lines.stream().mapToInt(Draw::width).max().orElse(0) + 8;
        e.h = lines.size() * 11 + 3;
        int x = e.left(g.guiWidth());
        g.fill(x, e.y, x + e.w, e.y + e.h, Theme.alpha(t.panel(), 0.75F));
        g.fill(e.right ? x + e.w - 1 : x, e.y, e.right ? x + e.w : x + 1, e.y + e.h, t.accent());
        for (int i = 0; i < lines.size(); i++)
            Draw.text(g, lines.get(i), e.right ? x + e.w - 4 - Draw.width(lines.get(i)) : x + 4, e.y + 3 + i * 11,
                i == 0 ? t.accent2() : t.text());
    }

    private static void keystrokes(GuiGraphicsExtractor g, Theme t) {
        Element e = ELEMENTS.get("keystrokes");
        e.w = 62; e.h = 62;
        int x = e.left(g.guiWidth()), y = e.y;
        var o = mc.options;
        key(g, t, "W", x + 21, y, 20, o.keyUp.isDown());
        key(g, t, "A", x, y + 21, 20, o.keyLeft.isDown());
        key(g, t, "S", x + 21, y + 21, 20, o.keyDown.isDown());
        key(g, t, "D", x + 42, y + 21, 20, o.keyRight.isDown());
        key(g, t, "LMB", x, y + 42, 30, o.keyAttack.isDown());
        key(g, t, "RMB", x + 32, y + 42, 30, o.keyUse.isDown());
    }

    private static void key(GuiGraphicsExtractor g, Theme t, String label, int x, int y, int w, boolean down) {
        Draw.box(g, x, y, w, 20, down ? t.accent() : Theme.alpha(t.panel(), 0.75F), t.accent());
        Draw.text(g, label, x + (w - Draw.width(label)) / 2, y + 6, t.text());
    }

    private static void crosshair(GuiGraphicsExtractor g) {
        Crosshair c = ModuleManager.get(Crosshair.class);
        Theme t = Theme.get();
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, gap = c.gap.integer(), len = c.size.integer(), w = c.thickness.integer();
        int o = w / 2;
        g.fill(x - gap - len, y - o, x - gap, y - o + w, t.accent2());
        g.fill(x + gap + 1, y - o, x + gap + 1 + len, y - o + w, t.accent2());
        g.fill(x - o, y - gap - len, x - o + w, y - gap, t.accent2());
        g.fill(x - o, y + gap + 1, x - o + w, y + gap + 1 + len, t.accent2());
        if (c.dot.on()) g.fill(x, y, x + 1, y + 1, t.text());
    }

    /** Tracers and nametags, projected from world space onto the screen. */
    private static void world(GuiGraphicsExtractor g, float partial) {
        Tracers tracers = ModuleManager.get(Tracers.class);
        Nametags tags = ModuleManager.get(Nametags.class);
        if (!tracers.running && !tags.running) return;
        var camera = mc.gameRenderer.mainCamera();
        Vec3 origin = camera.position();
        int width = g.guiWidth(), height = g.guiHeight();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            boolean player = e instanceof Player, mob = e instanceof Mob;
            Vec3 d = e.getPosition(partial).subtract(origin);
            if (tracers.running && (player && tracers.players.on() || mob && tracers.mobs.on())) {
                double[] s = Projection.project(d.x, d.y + e.getBbHeight() / 2, d.z, camera.yRot(), camera.xRot(), fov, width, height);
                Draw.line(g, width / 2.0, height / 2.0, s[0], s[1], Theme.get().accent2());
            }
            if (tags.running && (player || mob && tags.mobs.on())) {
                double[] s = Projection.project(d.x, d.y + e.getBbHeight() + 0.5, d.z, camera.yRot(), camera.xRot(), fov, width, height);
                if (s[2] <= 0.05) continue;
                String label = String.format("%s  %.0f hp  %.0fm", e.getName().getString(), living.getHealth(), mc.player.distanceTo(e));
                int w = Draw.width(label), x = (int) s[0] - w / 2, y = (int) s[1] - 10;
                g.fill(x - 3, y - 2, x + w + 3, y + 10, Theme.alpha(Theme.get().panel(), 0.8F));
                Draw.text(g, label, x, y, Theme.get().text());
            }
        }
    }
}
