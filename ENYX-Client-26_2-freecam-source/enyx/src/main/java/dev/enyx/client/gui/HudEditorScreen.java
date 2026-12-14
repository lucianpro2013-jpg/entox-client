package dev.enyx.client.gui;

import dev.enyx.client.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private HudRenderer.Element dragging;
    private int offsetX, offsetY;

    public HudEditorScreen() { super(Component.literal("ENYX HUD Editor")); }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Theme t = Theme.get();
        if (dragging != null) {
            int left = Math.max(0, Math.min(width - dragging.w, mouseX - offsetX));
            dragging.y = Math.max(0, Math.min(height - dragging.h, mouseY - offsetY));
            dragging.right = left + dragging.w / 2 > width / 2;
            dragging.x = dragging.right ? left + dragging.w - width : left;
        }
        HudRenderer.elements(g, true);
        for (var e : HudRenderer.ELEMENTS.values()) {
            int x = e.left(width);
            Draw.box(g, x - 1, e.y - 1, e.w + 2, e.h + 2, 0, t.accent2());
        }
        String help = "Drag elements to move them. Esc saves and closes.";
        Draw.text(g, help, (width - Draw.width(help)) / 2, height - 24, t.text());
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (var e : HudRenderer.ELEMENTS.values()) {
            int x = e.left(width);
            if (event.x() >= x && event.x() < x + e.w && event.y() >= e.y && event.y() < e.y + e.h) {
                dragging = e;
                offsetX = (int) event.x() - x;
                offsetY = (int) event.y() - e.y;
                return true;
            }
        }
        return false;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) { dragging = null; return true; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() {
        ConfigManager.save(ConfigManager.active);
        minecraft.gui.setScreen(null);
    }
}
