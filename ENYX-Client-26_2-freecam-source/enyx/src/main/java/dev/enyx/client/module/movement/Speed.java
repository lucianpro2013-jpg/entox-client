package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.Move;

public final class Speed extends Module {
    private final Setting speed = add(Setting.number("Blocks per tick", 0.4, 0.2, 1.2, 0.05));

    @Override protected void onTick() {
        var p = player();
        if (!p.onGround() || p.isInWater() || (p.zza == 0 && p.xxa == 0)) return;
        p.setDeltaMovement(Move.input(speed.num(), p.getDeltaMovement().y));
    }

    public Speed() { super("Speed", Category.MOVEMENT, true, "Faster ground movement"); }
}
