package dev.enyx.client.module.client;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

public final class Hud extends Module {
    public final Setting watermark = add(Setting.bool("Watermark", true));
    public final Setting arrayList = add(Setting.bool("Module list", true));
    { enabled = true; }

    public Hud() { super("HUD", Category.CLIENT, false, "Watermark and list of active modules"); }
}
