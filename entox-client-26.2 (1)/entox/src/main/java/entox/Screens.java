package entox;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

public class Screens {
    record Btn(int x, int y, int w, String label, boolean active, Runnable run) {
        boolean over(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + 18; }
    }

    static abstract class Base extends Screen {
        final Screen parent;
        final List<Btn> buttons = new ArrayList<>();
        Base(Screen parent) { super(Component.literal("ENTO X CLIENT")); this.parent = parent; }
        void go(Screen s) { minecraft.gui.setScreen(s); }
        void btn(int x, int y, int w, String label, boolean active, Runnable run) { buttons.add(new Btn(x, y, w, label, active, run)); }
        @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float d) { Theme.background(g, width, height); }
        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            super.extractRenderState(g, mx, my, d);
            for (Btn b : buttons) {
                g.fill(b.x + 1, b.y, b.x + b.w - 1, b.y + 18, b.over(mx, my) ? 0x50FFFFFF : 0x80000000);
                g.fill(b.x, b.y + 1, b.x + 1, b.y + 17, 0x80000000);
                if (b.active) g.fill(b.x + 3, b.y + 16, b.x + b.w - 3, b.y + 18, Theme.accentColor());
                g.centeredText(font, b.label, b.x + b.w / 2, b.y + 5, 0xFFFFFFFF);
            }
        }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
            if (e.button() == 0) for (Btn b : buttons) if (b.over(e.x(), e.y())) { b.run.run(); return true; }
            return super.mouseClicked(e, twice);
        }
        @Override public void onClose() { Config.save(); go(parent); }
    }

    static class Title extends Base {
        Title() { super(null); }
        @Override protected void init() {
            buttons.clear();
            int x = width / 2 - 80, y = height / 4 + 20;
            btn(x, y, 160, "Singleplayer", false, () -> go(new SelectWorldScreen(this)));
            btn(x, y + 22, 160, "Multiplayer", false, () -> go(new JoinMultiplayerScreen(this)));
            btn(x, y + 44, 160, "Minecraft Settings", false, () -> go(new OptionsScreen(this, minecraft.options, false)));
            btn(x, y + 66, 160, "Mods & Client Settings", false, () -> go(new Menu(this)));
            btn(x, y + 88, 160, "Exit Game", false, () -> minecraft.stop());
        }
        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            super.extractRenderState(g, mx, my, d);
            g.pose().pushMatrix();
            g.pose().translate(width / 2f, height / 4f - 24);
            g.pose().scale(3);
            g.centeredText(font, "ENTO X", 0, 0, Theme.accentColor());
            g.pose().popMatrix();
        }
        @Override public boolean shouldCloseOnEsc() { return false; }
    }

    static class Menu extends Base {
        static final String[] TABS = {"Mods", "Performance", "Themes"};
        static final int[] COLORS = {0, 0xFFFFFFFF, 0xFFFF5555, 0xFF55FF55, 0xFF55CCFF, 0xFFFFDD44};
        int tab, scroll;
        String query = "";
        Menu(Screen parent) { super(parent); }

        @Override protected void init() {
            buttons.clear();
            int left = width / 2 - 190;
            for (int i = 0; i < TABS.length; i++) { int t = i; btn(left + i * 96, 10, 92, TABS[i], tab == i, () -> { tab = t; rebuildWidgets(); }); }
            btn(left + 288, 10, 92, "HUD Editor", false, () -> go(new Editor(this)));
            if (tab == 0) mods(left);
            if (tab == 1) {
                preset(left, 40, "Maximum FPS", 6, 5, .5, ParticleStatus.MINIMAL, 260);
                preset(left + 128, 40, "Low-End PC", 4, 5, .5, ParticleStatus.MINIMAL, 60);
                preset(left + 256, 40, "Balanced", 12, 8, 1.0, ParticleStatus.DECREASED, 140);
                var vsync = minecraft.options.enableVsync();
                btn(left, 64, 124, "VSync: " + (vsync.get() ? "ON" : "OFF"), vsync.get(), () -> { vsync.set(!vsync.get()); minecraft.options.save(); rebuildWidgets(); });
            }
            if (tab == 2) for (int i = 0; i < Theme.ALL.length; i++) {
                int t = i;
                btn(left + i % 2 * 192, 40 + i / 2 * 24, 188, Theme.ALL[i].name(), Config.data.theme == i, () -> { Config.data.theme = t; Config.save(); rebuildWidgets(); });
            }
        }
        void preset(int x, int y, String name, int render, int sim, double entities, ParticleStatus particles, int fps) {
            btn(x, y, 124, name, false, () -> {
                var o = minecraft.options;
                o.renderDistance().set(render); o.simulationDistance().set(sim);
                o.entityDistanceScaling().set(entities); o.particles().set(particles);
                o.framerateLimit().set(fps); o.enableVsync().set(false);
                o.save(); rebuildWidgets();
            });
        }
        void mods(int left) {
            EditBox search = new EditBox(font, left, 34, 380, 16, Component.literal("Search mods"));
            search.setValue(query);
            search.setResponder(s -> { if (!s.equals(query)) { query = s; scroll = 0; rebuildWidgets(); setFocused(children().get(0)); } });
            addRenderableWidget(search);
            int y = 56, row = 0;
            for (var entry : Config.data.mods.entrySet()) {
                String n = entry.getKey();
                var m = entry.getValue();
                if (!n.toLowerCase().contains(query.toLowerCase())) continue;
                if (row++ < scroll || y > height - 20) continue;
                btn(left, y, 170, n + ": " + (m.on ? "ON" : "OFF"), m.on, () -> { m.on = !m.on; apply(n, m.on); changed(); });
                if (List.of(Config.HUD).contains(n) || n.equals("Crosshair")) {
                    btn(left + 174, y, 60, "Color", false, () -> {
                        int i = 0;
                        while (i < COLORS.length - 1 && COLORS[i] != m.color) i++;
                        m.color = COLORS[(i + 1) % COLORS.length]; changed();
                    });
                    btn(left + 238, y, 70, "Size " + m.scale, false, () -> { m.scale = m.scale >= 2 ? .5f : m.scale + .25f; changed(); });
                    btn(left + 312, y, 68, m.bg ? "BG on" : "BG off", m.bg, () -> { m.bg = !m.bg; changed(); });
                }
                y += 20;
            }
        }
        @Override public boolean mouseScrolled(double x, double y, double sx, double sy) {
            if (tab != 0) return false;
            int max = Math.max(0, Config.data.mods.size() - Math.max(1, (height - 76) / 20));
            scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(sy)));
            rebuildWidgets();
            return true;
        }
        void apply(String n, boolean on) {
            if (n.equals("Toggle Sprint")) minecraft.options.toggleSprint().set(on);
            if (n.equals("Toggle Sneak")) minecraft.options.toggleCrouch().set(on);
        }
        void changed() { Config.save(); rebuildWidgets(); }
        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            super.extractRenderState(g, mx, my, d);
            if (tab != 1) return;
            var r = Runtime.getRuntime();
            g.text(font, "Memory " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB   FPS " + minecraft.getFps(), width / 2 - 190, 90, 0xFFFFFFFF);
        }
    }

    static class Editor extends Base {
        String drag;
        double dx, dy;
        Editor(Screen parent) { super(parent); }
        @Override protected void init() {
            buttons.clear();
            btn(width / 2 - 50, height - 26, 100, "Reset positions", false, () -> {
                for (int i = 0; i < Config.HUD.length; i++) {
                    var m = Config.data.mods.get(Config.HUD[i]); var def = Config.defaults(i);
                    m.x = def.x; m.y = def.y; m.scale = 1;
                }
                Config.save();
            });
        }
        String at(double x, double y) {
            for (String n : Config.HUD) {
                var m = Config.data.mods.get(n); int[] s = Hud.size(n);
                if (m.on && x >= m.x && y >= m.y && x <= m.x + s[0] * m.scale && y <= m.y + s[1] * m.scale) return n;
            }
            return null;
        }
        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            super.extractRenderState(g, mx, my, d);
            for (String n : Config.HUD) if (Config.data.mods.get(n).on) Hud.draw(g, n);
            g.centeredText(font, "Drag to move, scroll to resize, Esc to save", width / 2, height - 40, 0xFFFFFFFF);
        }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
            drag = at(e.x(), e.y());
            if (drag == null) return super.mouseClicked(e, twice);
            var m = Config.data.mods.get(drag); dx = e.x() - m.x; dy = e.y() - m.y;
            return true;
        }
        @Override public boolean mouseDragged(MouseButtonEvent e, double ax, double ay) {
            if (drag == null) return false;
            var m = Config.data.mods.get(drag);
            m.x = (int) Math.max(0, Math.min(width - 10, e.x() - dx));
            m.y = (int) Math.max(0, Math.min(height - 10, e.y() - dy));
            return true;
        }
        @Override public boolean mouseReleased(MouseButtonEvent e) { drag = null; Config.save(); return true; }
        @Override public boolean mouseScrolled(double x, double y, double sx, double sy) {
            String n = at(x, y);
            if (n != null) { var m = Config.data.mods.get(n); m.scale = (float) Math.max(.5, Math.min(3, m.scale + Math.signum(sy) * .1)); }
            return true;
        }
    }
}
