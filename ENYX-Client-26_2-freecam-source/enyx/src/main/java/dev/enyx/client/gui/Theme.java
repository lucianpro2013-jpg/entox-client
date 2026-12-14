package dev.enyx.client.gui;

import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.client.ThemeModule;

/** Current colours, all opaque ARGB. */
public record Theme(int accent, int accent2, int panel, int row, int text, int muted, boolean christmas) {
    public static Theme get() {
        ThemeModule t = ModuleManager.get(ThemeModule.class);
        return switch (t.theme.mode()) {
            case "Crimson" -> of(0xE0284A, 0xFF7088, 0x160609, false);
            case "Aqua" -> of(0x10B8D8, 0x7CEBFF, 0x041218, false);
            case "Emerald" -> of(0x18B868, 0x78F0B0, 0x04150C, false);
            case "Christmas" -> of(0xD8202C, 0x30C060, 0x07180D, true);
            case "Custom" -> {
                int accent = rgb(t.accentR.integer(), t.accentG.integer(), t.accentB.integer());
                yield of(accent, mix(accent, 0xFFFFFF, 0.4F), rgb(t.backR.integer(), t.backG.integer(), t.backB.integer()), false);
            }
            default -> of(0x9D20F0, 0xD070FF, 0x0C0518, false);
        };
    }

    private static Theme of(int accent, int accent2, int panel, boolean christmas) {
        return new Theme(0xFF000000 | accent, 0xFF000000 | accent2, 0xFF000000 | panel,
            0xFF000000 | mix(panel, accent, 0.12F), 0xFFF4F0FF, 0xFFA89CC0, christmas);
    }
    private static int rgb(int r, int g, int b) { return r << 16 | g << 8 | b; }

    /** Blends two colours; t = 0 gives a, t = 1 gives b. Keeps a's alpha. */
    public static int mix(int a, int b, float t) {
        int out = a & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int x = a >> shift & 255, y = b >> shift & 255;
            out |= (int) (x + (y - x) * t) << shift;
        }
        return out;
    }
    public static int alpha(int colour, float a) { return (int) (a * 255) << 24 | colour & 0xFFFFFF; }
}
