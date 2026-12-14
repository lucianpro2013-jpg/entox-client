package dev.enyx.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Draw {
    /** Multiplies the alpha of everything drawn through this class. Screens reset it to 1. */
    public static float opacity = 1;

    public static int fade(int colour) {
        return (int) ((colour >>> 24) * opacity) << 24 | colour & 0xFFFFFF;
    }

    public static void fill(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int colour) {
        g.fill(x1, y1, x2, y2, fade(colour));
    }

    /** A box with clipped corners and a thin border, the ENYX panel shape. */
    public static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill, int border) {
        fill(g, x + 1, y + 1, x + w - 1, y + h - 1, fill);
        fill(g, x + 2, y, x + w - 2, y + 1, border);
        fill(g, x + 2, y + h - 1, x + w - 2, y + h, border);
        fill(g, x, y + 2, x + 1, y + h - 2, border);
        fill(g, x + w - 1, y + 2, x + w, y + h - 2, border);
        fill(g, x + 1, y + 1, x + 2, y + 2, border);
        fill(g, x + w - 2, y + 1, x + w - 1, y + 2, border);
        fill(g, x + 1, y + h - 2, x + 2, y + h - 1, border);
        fill(g, x + w - 2, y + h - 2, x + w - 1, y + h - 1, border);
    }

    public static void text(GuiGraphicsExtractor g, String s, int x, int y, int colour) {
        int faded = fade(colour);
        // The font renderer can treat a near-zero alpha as fully opaque.
        if ((faded >>> 24) > 4) g.text(Minecraft.getInstance().font, s, x, y, faded, true);
    }
    public static int width(String s) { return Minecraft.getInstance().font.width(s); }

    public static void line(GuiGraphicsExtractor g, double x1, double y1, double x2, double y2, int colour) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x1, (float) y1);
        pose.rotate((float) Math.atan2(y2 - y1, x2 - x1));
        g.fill(0, 0, (int) Math.min(4000, Math.hypot(x2 - x1, y2 - y1)), 1, colour);
        pose.popMatrix();
    }

    /** Snow for Christmas, rising neon pixels otherwise. Positions come from the clock. */
    public static void particles(GuiGraphicsExtractor g, int width, int height, Theme t) {
        double time = System.nanoTime() / 1e9;
        for (int i = 0; i < 60; i++) {
            double speed = 6 + i % 7 * 3;
            double travelled = (i * 97.0 + time * speed) % (height + 10);
            int x = (int) ((i * 137.5 + Math.sin(time * 0.6 + i) * 8) % width);
            int y = (int) (t.christmas() ? travelled : height - travelled);
            int size = 1 + i % 3;
            fill(g, x, y, x + size, y + size, Theme.alpha(t.christmas() ? 0xFFFFFF : t.accent2(), 0.25F + i % 4 * 0.12F));
        }
    }
}
