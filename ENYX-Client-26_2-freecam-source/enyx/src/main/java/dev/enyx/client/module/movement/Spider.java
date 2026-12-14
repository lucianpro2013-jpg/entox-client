package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.world.phys.Vec3;

public final class Spider extends Module {
    @Override protected void onTick() {
        var p = player();
        if (!p.horizontalCollision) return;
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, 0.2, v.z);
        p.fallDistance = 0;
    }

    public Spider() { super("Spider", Category.MOVEMENT, true, "Climb any wall you walk into"); }
}
