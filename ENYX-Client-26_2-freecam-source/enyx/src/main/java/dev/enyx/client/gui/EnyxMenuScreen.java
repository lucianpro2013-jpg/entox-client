package dev.enyx.client.gui;

import dev.enyx.client.Enyx;
import dev.enyx.client.config.ConfigManager;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.client.ThemeModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class EnyxMenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("enyx", "textures/logo.png");

    private static final class Button {
        final String label; final int x, y, w, h; final Runnable action; float hover;
        Button(String label, int x, int y, int w, int h, Runnable action) {
            this.label = label; this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Button> buttons = new ArrayList<>();
    private int logoWidth, logoHeight, top;

    public EnyxMenuScreen() { super(Component.literal("ENYX Client")); }

    @Override protected void init() {
        buttons.clear();
        logoWidth = Math.max(100, Math.min(220, (int) ((height - 130) / 0.406)));
        logoHeight = (int) (logoWidth * 0.406);
        top = Math.max(6, (height - logoHeight - 116) / 2);
        int w = 150, x = (width - w) / 2, y = top + logoHeight + 6;
        buttons.add(new Button("Singleplayer", x, y, w, 22, () -> minecraft.gui.setScreen(new SelectWorldScreen(this))));
        buttons.add(new Button("Multiplayer", x, y + 25, w, 22, () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this))));
        buttons.add(new Button("Settings", x, y + 50, w, 18, () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false))));
        buttons.add(new Button("Mods (ClickGUI)", x, y + 71, w, 18, () -> minecraft.gui.setScreen(new ClickGuiScreen(this))));
        buttons.add(new Button("Vanilla menu", x, y + 92, 73, 18, () -> {
            Enyx.vanillaMenu = true;
            minecraft.gui.setScreen(new TitleScreen());
        }));
        buttons.add(new Button("Quit", x + 77, y + 92, 73, 18, () -> minecraft.stop()));
        if (width >= 400) {
            buttons.add(new Button("Themes", 8, 40, 76, 18, () -> {
                ModuleManager.get(ThemeModule.class).theme.cycle();
                ConfigManager.save(ConfigManager.active);
            }));
            buttons.add(new Button("GUI Editor", 8, 62, 76, 18, () -> minecraft.gui.setScreen(new HudEditorScreen())));
            buttons.add(new Button("Reload", 8, 84, 76, 18, () -> ConfigManager.load(ConfigManager.active)));
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Theme t = Theme.get();
        g.fillGradient(0, 0, width, height, t.panel(), Theme.mix(t.panel(), t.accent(), 0.35F));
        // A blocky skyline along the bottom.
        for (int x = 0, i = 0; x < width; x += 12, i++) {
            int h = 18 + (i * 37 % 7) * 6 + (int) (Math.sin(i * 0.4) * 10);
            g.fill(x, height - h, x + 12, height, Theme.mix(t.panel(), 0, 0.4F));
        }
        if (ModuleManager.get(ThemeModule.class).particles.on()) Draw.particles(g, width, height, t);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Theme t = Theme.get();
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, (width - logoWidth) / 2, top, 0, 0, logoWidth, logoHeight, logoWidth, logoHeight);
        for (Button b : buttons) {
            b.hover += ((b.has(mouseX, mouseY) ? 1 : 0) - b.hover) * 0.25F;
            int grow = Math.round(b.hover * 3);
            int fill = Theme.alpha(Theme.mix(t.panel(), t.accent(), 0.1F + b.hover * 0.6F), 0.88F);
            Draw.box(g, b.x - grow, b.y, b.w + grow * 2, b.h, fill, b.hover > 0.5F ? t.accent2() : t.accent());
            Draw.text(g, b.label, b.x + (b.w - Draw.width(b.label)) / 2, b.y + (b.h - 8) / 2, t.text());
        }
        Draw.text(g, "ENYX Client " + Enyx.VERSION + "  |  Minecraft 26.2", 8, 8, t.accent2());
        Draw.text(g, "Welcome back, " + minecraft.getUser().getName(), 8, height - 12, t.text());
        if (width >= 400) {
            var on = ModuleManager.ALL.stream().filter(m -> m.enabled).toList();
            int x = width - 108, shown = Math.min(on.size(), (height - 50) / 11);
            Draw.box(g, x, 24, 100, 18 + shown * 11, Theme.alpha(t.panel(), 0.85F), t.accent());
            Draw.text(g, "Enabled (" + on.size() + ")", x + 6, 29, t.accent2());
            for (int i = 0; i < shown; i++) Draw.text(g, on.get(i).name, x + 6, 41 + i * 11, t.text());
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Button b : buttons) if (event.button() == 0 && b.has(event.x(), event.y())) { b.action.run(); return true; }
        return false;
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
