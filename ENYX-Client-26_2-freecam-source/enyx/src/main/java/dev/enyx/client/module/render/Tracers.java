package dev.enyx.client.module.render;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

public final class Tracers extends Module {
    public final Setting mobs = add(Setting.bool("Mobs", false));
    public final Setting players = add(Setting.bool("Players", true));

    public Tracers() { super("Tracers", Category.RENDER, true, "Lines pointing to players and mobs"); }
}
