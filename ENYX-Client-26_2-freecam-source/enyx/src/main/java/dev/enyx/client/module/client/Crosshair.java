package dev.enyx.client.module.client;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

public final class Crosshair extends Module {
    public final Setting size = add(Setting.number("Length", 5, 1, 12, 1));
    public final Setting gap = add(Setting.number("Gap", 2, 0, 8, 1));
    public final Setting thickness = add(Setting.number("Thickness", 1, 1, 4, 1));
    public final Setting dot = add(Setting.bool("Center dot", true));

    public Crosshair() { super("Custom Crosshair", Category.CLIENT, false, "Replaces the vanilla crosshair"); }
}
