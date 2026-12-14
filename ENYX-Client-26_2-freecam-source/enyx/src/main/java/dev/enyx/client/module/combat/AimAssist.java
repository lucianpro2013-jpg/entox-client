package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.module.render.Freecam;
import dev.enyx.client.util.Combat;
import net.minecraft.world.entity.LivingEntity;

public final class AimAssist extends Module {
    private final Setting range = add(Setting.number("Range", 4.5, 2, 8, 0.1));
    private final Setting fov = add(Setting.number("FOV", 90, 10, 180, 5));
    private final Setting speed = add(Setting.number("Strength", 4, 1, 20, 1));
    private final Setting holding = add(Setting.bool("Only while attacking", true));
    private final Combat.Filter filter = new Combat.Filter();
    { settings.addAll(filter.all()); }

    @Override protected void onTick() {
        if (mc.gui.screen() != null || Freecam.current() != null || (holding.on() && !mc.options.keyAttack.isDown())) return;
        LivingEntity target = Combat.find(filter, range.num(), fov.num());
        if (target != null) Combat.turnToward(target, (float) speed.num());
    }

    public AimAssist() { super("AimAssist", Category.COMBAT, true, "Gently pulls your aim toward a nearby target"); }
}
