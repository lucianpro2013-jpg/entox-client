package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.module.render.Freecam;
import dev.enyx.client.util.Move;

public final class Fly extends Module {
    private final Setting speed = add(Setting.number("Speed", 0.6, 0.1, 2, 0.05));

    @Override protected void onTick() {
        boolean free = mc.gui.screen() == null && Freecam.current() == null;
        double y = (free && mc.options.keyJump.isDown() ? speed.num() : 0) - (free && mc.options.keyShift.isDown() ? speed.num() : 0);
        player().setDeltaMovement(Move.input(speed.num(), y));
        player().fallDistance = 0;
    }

    public Fly() { super("Fly", Category.MOVEMENT, true, "Fly with jump and sneak for height"); }
}
