package dev.enyx.client.module.client;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

/** Colour settings. It has no on/off behaviour of its own. */
public final class ThemeModule extends Module {
    public final Setting theme = add(Setting.mode("Theme", "Neon Purple", "Crimson", "Aqua", "Emerald", "Christmas", "Custom"));
    public final Setting accentR = add(Setting.number("Custom accent red", 160, 0, 255, 1));
    public final Setting accentG = add(Setting.number("Custom accent green", 32, 0, 255, 1));
    public final Setting accentB = add(Setting.number("Custom accent blue", 240, 0, 255, 1));
    public final Setting backR = add(Setting.number("Custom panel red", 14, 0, 80, 1));
    public final Setting backG = add(Setting.number("Custom panel green", 6, 0, 80, 1));
    public final Setting backB = add(Setting.number("Custom panel blue", 28, 0, 80, 1));
    public final Setting particles = add(Setting.bool("Menu particles", true));

    public ThemeModule() { super("Theme", Category.CLIENT, false, "Pick a theme or mix your own colours"); }
}
