package dev.enyx.client.module.render;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

public final class Nametags extends Module {
    public final Setting mobs = add(Setting.bool("Mobs", false));

    public Nametags() { super("Nametags", Category.RENDER, true, "Name, health and distance above targets"); }
}
