package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.util.Combat;
import net.minecraft.world.phys.EntityHitResult;

public final class TriggerBot extends Module {
    private final Combat.Filter filter = new Combat.Filter();
    { settings.addAll(filter.all()); }

    @Override protected void onTick() {
        if (mc.gui.screen() != null || player().isUsingItem()) return;
        if (mc.hitResult instanceof EntityHitResult hit && filter.test(hit.getEntity())
                && player().getAttackStrengthScale(0.5F) >= 1) Combat.attack(hit.getEntity());
    }

    public TriggerBot() { super("TriggerBot", Category.COMBAT, true, "Attacks when your crosshair is on a target"); }
}
