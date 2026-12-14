package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.Combat;
import net.minecraft.world.entity.LivingEntity;

public final class KillAura extends Module {
    private final Setting range = add(Setting.number("Range", 3.0, 2, 6, 0.1));
    private final Setting fov = add(Setting.number("FOV", 360, 30, 360, 10));
    private final Setting turn = add(Setting.number("Turn speed", 60, 5, 180, 5));
    private final Combat.Filter filter = new Combat.Filter();
    { settings.addAll(filter.all()); }

    @Override protected void onTick() {
        if (mc.gui.screen() != null || player().isUsingItem()) return;
        LivingEntity target = Combat.find(filter, range.num(), fov.num());
        if (target == null) return;
        Combat.turnToward(target, (float) turn.num());
        if (player().getAttackStrengthScale(0.5F) >= 1) Combat.attack(target);
    }

    public KillAura() { super("KillAura", Category.COMBAT, true, "Attacks the closest target in range"); }
}
