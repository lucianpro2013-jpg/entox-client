package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.Attr;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Step extends Module {
    private final Setting height = add(Setting.number("Height", 1.0, 1, 2.5, 0.5));

    @Override protected void onTick() { Attr.set(Attributes.STEP_HEIGHT, "step", height.num() - 0.6); }
    @Override protected void onDisable() { Attr.set(Attributes.STEP_HEIGHT, "step", 0); }

    public Step() { super("Step", Category.MOVEMENT, true, "Walk up tall blocks without jumping"); }
}
