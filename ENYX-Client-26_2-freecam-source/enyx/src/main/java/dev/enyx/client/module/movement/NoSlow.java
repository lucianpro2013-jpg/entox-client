package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;

public final class NoSlow extends Module {
    public NoSlow() { super("NoSlow", Category.MOVEMENT, true, "No slowdown while eating, blocking or drawing a bow"); }
}
