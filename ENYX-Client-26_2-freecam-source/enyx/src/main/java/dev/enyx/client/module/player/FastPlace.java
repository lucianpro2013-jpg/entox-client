package dev.enyx.client.module.player;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;

public final class FastPlace extends Module {
    private final Setting delay = add(Setting.number("Delay ticks", 0, 0, 3, 1));

    @Override protected void onTick() {
        if (mc.rightClickDelay > delay.integer()) mc.rightClickDelay = delay.integer();
    }

    public FastPlace() { super("FastPlace", Category.PLAYER, true, "Shorter delay between block placements"); }
}
