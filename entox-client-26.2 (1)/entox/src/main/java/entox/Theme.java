package entox;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public record Theme(String name, int top, int bottom, int accent) {
    static final Theme[] ALL = {
        new Theme("Entox Default", 0xFF191919, 0xFF080808, 0xFFFF8A1E),
        new Theme("Christmas", 0xFF5C0F18, 0xFF0C3A22, 0xFFE23B3B),
        new Theme("Purple", 0xFF2A0E45, 0xFF0E0618, 0xFFB45CFF),
        new Theme("Blue", 0xFF0D2347, 0xFF050C1A, 0xFF5CC8FF),
        new Theme("Minimal", 0xFF000000, 0xFF000000, 0xFFFFFFFF),
        new Theme("RGB", 0xFF121212, 0xFF060606, 0)};

    static Theme now() { return ALL[Math.floorMod(Config.data.theme, ALL.length)]; }
    static int accentColor() {
        int a = now().accent;
        return a != 0 ? a : java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .8f, 1f);
    }
    static void background(GuiGraphicsExtractor g, int w, int h) {
        g.fillGradient(0, 0, w, h, now().top, now().bottom);
        g.fill(0, 0, w, 2, accentColor());
        if (!now().name.equals("Christmas")) return;
        long t = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            int x = (int) ((i * 97 + Math.sin(t / 900.0 + i) * 8) % w);
            int y = (int) ((i * 53 + t / (25 + i % 5 * 8)) % h);
            g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0xCCFFFFFF);
        }
        for (int tx : new int[]{40, w - 40}) {
            for (int r = 0; r < 36; r++) g.fill(tx - r % 12 - r / 4, h - 48 + r, tx + r % 12 + r / 4 + 1, h - 47 + r, 0xFF1F7A3D);
            g.fill(tx - 3, h - 12, tx + 3, h - 4, 0xFF6B4226);
            g.fill(tx - 2, h - 52, tx + 2, h - 48, 0xFFFFD447);
        }
    }
}
