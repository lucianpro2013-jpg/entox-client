package dev.enyx.client.module.player;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;

public final class FastBreak extends Module {
    @Override protected void onTick() { mc.gameMode.destroyDelay = 0; }

    public FastBreak() { super("FastBreak", Category.PLAYER, true, "No pause between breaking blocks"); }
}
