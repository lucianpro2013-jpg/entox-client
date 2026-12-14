package dev.enyx.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.enyx.client.config.ConfigManager;
import dev.enyx.client.module.*;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.client.ThemeModule;
import dev.enyx.client.module.render.Freecam;
import dev.enyx.client.util.Animation;
import dev.enyx.client.util.Safety;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
    public static final class Panel {
        public final String title;
        public int x, y;
        public boolean collapsed, placed;
        Panel(String title) { this.title = title; }
    }

    /** Kept between openings and saved with the config profile. Last entry draws on top. */
    public static final List<Panel> PANELS = new ArrayList<>();
    static {
        for (Category c : Category.values()) PANELS.add(new Panel(c.title));
        PANELS.add(new Panel("Profiles"));
        PANELS.add(new Panel("Freecam"));
    }

    private static final int W = 108, H = 14, ANIMATION_MS = 220;

    /** A clickable strip recorded while drawing. */
    private record Hit(int x, int y, int w, int h, Panel panel, Module module, Setting setting, String profile) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final Map<Module, Float> glow = new HashMap<>();
    private final List<Module> expanded = new ArrayList<>();
    private final Animation fade = new Animation(ANIMATION_MS, false);
    private final Map<Object, Animation> sections = new HashMap<>();
    private boolean closing;
    /** Right Shift must be let go before it can act again, so key repeat cannot flicker the GUI. */
    private boolean shiftReleased;
    private float scale = 0.9F;
    private int clipBottom = Integer.MAX_VALUE;
    private String query = "";
    private Panel dragging;
    private Hit slider;
    private Module binding;
    private int offsetX, offsetY;

    public ClickGuiScreen(Screen parent) {
        super(Component.literal("ENYX ClickGUI"));
        this.parent = parent;
    }

    @Override protected void init() {
        int perRow = Math.max(1, (width - 8) / (W + 4));
        for (int i = 0; i < PANELS.size(); i++) {
            Panel p = PANELS.get(i);
            if (!p.placed) {
                p.x = 6 + i % perRow * (W + 4);
                p.y = 24 + i / perRow * 130;
                p.placed = true;
            }
            p.x = Math.max(0, Math.min(p.x, width - W));
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Theme t = Theme.get();
        // Opened from the main menu there is nothing behind, so the background stays solid.
        Draw.opacity = parent == null ? fade.update(System.nanoTime(), !closing) : 1;
        try {
            Draw.fill(g, 0, 0, width, height, Theme.alpha(t.panel(), parent == null ? 0.6F : 1));
            if (ModuleManager.get(ThemeModule.class).particles.on()) Draw.particles(g, width, height, t);
        } finally {
            Draw.opacity = 1;
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        float open = fade.update(System.nanoTime(), !closing);
        scale = 0.9F + 0.1F * open;
        if (!InputConstants.isKeyDown(minecraft.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT)) shiftReleased = true;

        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(width / 2F, height / 2F);
        pose.scale(scale);
        pose.translate(-width / 2F, -height / 2F);
        Draw.opacity = open;
        try {
            contents(g, (int) local(mouseX, width), (int) local(mouseY, height));
        } finally {
            Draw.opacity = 1;
            pose.popMatrix();
        }
    }

    /** Undoes the zoom, so clicks land correctly while it is still animating. */
    private double local(double mouse, int size) { return size / 2.0 + (mouse - size / 2.0) / scale; }

    private void contents(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Theme t = Theme.get();
        if (dragging != null) {
            dragging.x = mouseX - offsetX;
            dragging.y = mouseY - offsetY;
        }
        if (slider != null) {
            Setting s = slider.setting();
            s.set(s.min + (s.max - s.min) * Math.max(0, Math.min(1, (mouseX - slider.x()) / (double) slider.w())));
        }

        Draw.box(g, width / 2 - 80, 4, 160, 15, t.panel(), t.accent());
        Draw.text(g, query.isEmpty() ? "Type to search" : query + "_", width / 2 - 74, 8, query.isEmpty() ? t.muted() : t.text());

        hits.clear();
        String tip = null;
        for (Panel p : PANELS) {
            int y = p.y;
            Draw.box(g, p.x, y, W, H + 2, t.accent(), t.accent2());
            Draw.text(g, p.title, p.x + 5, y + 4, t.text());
            Draw.text(g, p.collapsed ? "+" : "-", p.x + W - 9, y + 4, t.text());
            record(new Hit(p.x, y, W, H + 2, p, null, null, null));
            y += H + 3;
            float shown = section(p, !p.collapsed || !query.isEmpty());
            if (shown == 0) continue;
            int visible = Math.round(contentHeight(p) * shown);
            beginClip(g, p.x, y, visible);

            if (p.title.equals("Profiles")) {
                String name = query.isEmpty() ? ConfigManager.active : query;
                y = row(g, t, p, y, "Save as " + name, t.accent2(), "+" + name);
                for (String profile : ConfigManager.list())
                    y = row(g, t, p, y, profile, profile.equals(ConfigManager.active) ? t.accent2() : t.text(), profile);
            } else if (p.title.equals("Freecam")) {
                Freecam freecam = ModuleManager.get(Freecam.class);
                boolean locked = minecraft.level != null && !Safety.allowed();
                Draw.fill(g, p.x, y, p.x + W, y + H, freecam.enabled ? Theme.mix(t.row(), t.accent(), 0.55F) : t.row());
                Draw.text(g, "Enabled: " + (locked ? "locked" : freecam.enabled ? "On" : "Off"), p.x + 5, y + 3,
                    locked ? 0xFF777777 : t.text());
                record(new Hit(p.x, y, W, H, p, freecam, null, null));
                y += H;
                for (Setting s : freecam.settings) y = settingRow(g, t, p, y, s);
                keyRow(g, t, p, y, freecam);
            } else {
                for (Module m : listed(p)) {
                    boolean hover = mouseX >= p.x && mouseX < p.x + W && mouseY >= y && mouseY < y + H;
                    float a = glow.merge(m, 0F, (old, z) -> old + ((m.enabled ? 1 : 0) - old) * 0.2F);
                    int fill = Theme.mix(hover ? Theme.mix(t.row(), t.accent(), 0.25F) : t.row(), t.accent(), a * 0.55F);
                    Draw.fill(g, p.x, y, p.x + W, y + H, fill);
                    if (m.enabled) Draw.fill(g, p.x, y, p.x + 2, y + H, t.accent2());
                    boolean locked = m.cheat && minecraft.level != null && !Safety.allowed();
                    Draw.text(g, binding == m ? "Press a key..." : m.name, p.x + 6, y + 3, locked ? 0xFF777777 : m.enabled ? t.text() : t.muted());
                    if (locked) Draw.text(g, "locked", p.x + W - Draw.width("locked") - 3, y + 3, 0xFF777777);
                    if (hover) tip = locked ? "Locked here. See config/enyx/allowed_servers.txt" : m.description + " (right-click for settings)";
                    record(new Hit(p.x, y, W, H, p, m, null, null));
                    y += H;
                    float open = section(m, expanded.contains(m));
                    if (open == 0) continue;
                    int settingsHeight = Math.round(settingsHeight(m) * open);
                    int outer = clipBottom;
                    beginClip(g, p.x, y, settingsHeight);
                    int sy = y;
                    for (Setting s : m.settings) sy = settingRow(g, t, p, sy, s);
                    keyRow(g, t, p, sy, m);
                    g.disableScissor();
                    clipBottom = outer;
                    y += settingsHeight;
                }
            }
            g.disableScissor();
            clipBottom = Integer.MAX_VALUE;
        }
        if (tip != null) Draw.text(g, tip, (width - Draw.width(tip)) / 2, height - 12, t.text());
    }

    /** How far open a panel or module is, from 0 to 1. Starts settled, then animates changes. */
    private float section(Object key, boolean open) {
        return sections.computeIfAbsent(key, k -> new Animation(ANIMATION_MS, open)).update(System.nanoTime(), open);
    }

    private void beginClip(GuiGraphicsExtractor g, int x, int y, int h) {
        g.enableScissor(x, y, x + W, y + h);
        clipBottom = Math.min(clipBottom, y + h);
    }

    /** Stores a clickable strip, trimmed to what is actually visible. */
    private void record(Hit hit) {
        int h = Math.min(hit.h(), clipBottom - hit.y());
        if (h > 0) hits.add(new Hit(hit.x(), hit.y(), hit.w(), h, hit.panel(), hit.module(), hit.setting(), hit.profile()));
    }

    /** Modules shown in a category panel. Freecam has a panel of its own. */
    private List<Module> listed(Panel p) {
        String q = query.toLowerCase(Locale.ROOT);
        return ModuleManager.ALL.stream()
            .filter(m -> m.category.title.equals(p.title) && !(m instanceof Freecam))
            .filter(m -> (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q))
            .toList();
    }

    private int settingsHeight(Module m) { return m.settings.size() * 18 + H; }

    private int contentHeight(Panel p) {
        if (p.title.equals("Profiles")) return (ConfigManager.list().size() + 1) * H;
        if (p.title.equals("Freecam")) return H + settingsHeight(ModuleManager.get(Freecam.class));
        int total = 0;
        for (Module m : listed(p)) total += H + Math.round(settingsHeight(m) * section(m, expanded.contains(m)));
        return total;
    }

    private int settingRow(GuiGraphicsExtractor g, Theme t, Panel p, int y, Setting s) {
        Draw.fill(g, p.x, y, p.x + W, y + 18, t.panel());
        Draw.text(g, s.name, p.x + 5, y + 1, t.muted());
        Draw.text(g, s.display(), p.x + 5, y + 9, t.text());
        if (s.type == Setting.Type.NUMBER) {
            Draw.fill(g, p.x + 40, y + 12, p.x + W - 4, y + 14, t.row());
            Draw.fill(g, p.x + 40, y + 12, p.x + 40 + (int) ((W - 44) * (s.raw() - s.min) / (s.max - s.min)), y + 14, t.accent2());
            record(new Hit(p.x + 40, y, W - 44, 18, p, null, s, null));
        } else record(new Hit(p.x, y, W, 18, p, null, s, null));
        return y + 18;
    }

    private void keyRow(GuiGraphicsExtractor g, Theme t, Panel p, int y, Module m) {
        String bind = m.key < 0 ? "none" : GLFW.glfwGetKeyName(m.key, 0);
        String label = binding == m ? "Press a key..." : "Key: " + (bind == null ? "#" + m.key : bind.toUpperCase(Locale.ROOT));
        Draw.fill(g, p.x, y, p.x + W, y + H, t.panel());
        Draw.text(g, label, p.x + 5, y + 3, t.accent2());
        record(new Hit(p.x, y, W, H, p, m, null, "bind"));
    }

    private int row(GuiGraphicsExtractor g, Theme t, Panel p, int y, String label, int colour, String profile) {
        Draw.fill(g, p.x, y, p.x + W, y + H, t.row());
        Draw.text(g, label, p.x + 5, y + 3, colour);
        record(new Hit(p.x, y, W, H, p, null, null, profile));
        return y + H;
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (closing) return true;
        int button = event.button();
        double mx = local(event.x(), width), my = local(event.y(), height);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (!hit.has(mx, my)) continue;
            if (hit.setting() != null) {
                if (hit.setting().type == Setting.Type.NUMBER) slider = hit;
                else hit.setting().cycle();
            } else if (hit.module() != null) {
                Module m = hit.module();
                if (hit.profile() != null || button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) binding = m;
                else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT || m instanceof ThemeModule) {
                    if (!expanded.remove(m)) expanded.add(m);
                } else m.toggle();
            } else if (hit.profile() != null) {
                if (hit.profile().startsWith("+")) ConfigManager.save(hit.profile().substring(1));
                else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) ConfigManager.delete(hit.profile());
                else ConfigManager.load(hit.profile());
            } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                hit.panel().collapsed = !hit.panel().collapsed;
            } else {
                dragging = hit.panel();
                offsetX = (int) mx - dragging.x;
                offsetY = (int) my - dragging.y;
                PANELS.remove(dragging);
                PANELS.add(dragging);
            }
            return true;
        }
        return false;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        slider = null;
        return true;
    }

    /** The wheel moves every panel, so long lists stay reachable on small screens. */
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!closing) for (Panel p : PANELS) p.y += (int) (vertical * 14);
        return true;
    }

    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (closing) {
            // Pressing Right Shift again during the fade-out brings the GUI back from where it is.
            if (key == GLFW.GLFW_KEY_RIGHT_SHIFT && shiftReleased) {
                shiftReleased = false;
                closing = false;
                ModuleManager.consume(key);
            }
            return true;
        }
        if (binding != null) {
            // Right Shift belongs to the GUI and cannot be bound.
            if (key != GLFW.GLFW_KEY_RIGHT_SHIFT)
                binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? -1 : key;
            else shiftReleased = false;
            binding = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            ModuleManager.consume(key);
            if (shiftReleased) {
                shiftReleased = false;
                onClose();
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean charTyped(CharacterEvent event) {
        if (!closing && binding == null && query.length() < 20 && event.codepoint() >= 32 && event.codepoint() < 127)
            query += (char) event.codepoint();
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
    /** Starts the fade-out. tick() removes the screen once it has finished. */
    @Override public void onClose() {
        closing = true;
        dragging = null;
        slider = null;
        binding = null;
        ConfigManager.save(ConfigManager.active);
    }

    @Override public void tick() {
        if (!closing) return;
        fade.update(System.nanoTime(), false);
        if (!fade.closed()) return;
        minecraft.gui.setScreen(parent);
    }
}
