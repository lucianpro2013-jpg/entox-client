package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.module.render.Freecam;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoClicker extends Module {
    private final Setting cps = add(Setting.number("CPS", 10, 1, 20, 1));
    private double pending;

    @Override protected void onTick() {
        if (mc.gui.screen() != null || Freecam.current() != null || !mc.options.keyAttack.isDown()) { pending = 0; return; }
        HitResult hit = mc.hitResult;
        // Blocks are left alone so that holding the button still mines.
        if (hit == null || hit.getType() == HitResult.Type.BLOCK) return;
        for (pending += cps.num() / 20; pending >= 1; pending--) {
            if (hit instanceof EntityHitResult e) mc.gameMode.attack(player(), e.getEntity());
            player().swing(InteractionHand.MAIN_HAND);
        }
    }

    public AutoClicker() { super("AutoClicker", Category.COMBAT, true, "Clicks repeatedly while you hold attack"); }
}
