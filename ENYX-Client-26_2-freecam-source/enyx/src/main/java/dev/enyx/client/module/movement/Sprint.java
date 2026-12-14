package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;

public final class Sprint extends Module {
    @Override protected void onTick() {
        var p = player();
        if (mc.options.keyUp.isDown() && !p.horizontalCollision && !p.isShiftKeyDown() && !p.isUsingItem()
                && p.getFoodData().getFoodLevel() > 6) p.setSprinting(true);
    }

    public Sprint() { super("Sprint", Category.MOVEMENT, true, "Sprints whenever you walk forward"); }
}
