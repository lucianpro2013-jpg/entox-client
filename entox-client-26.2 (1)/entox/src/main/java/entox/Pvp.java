package entox;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class Pvp {
    static int combo;
    static double reach = -1;
    private static LivingEntity pending;
    private static long pendingAt, lastHit;

    static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity target && target.hurtTime == 0) {
                pending = target;
                pendingAt = System.currentTimeMillis();
                reach = Math.sqrt(target.getBoundingBox().distanceToSqr(player.getEyePosition()));
            }
            return InteractionResult.PASS;
        });
    }

    static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (mc.player == null || mc.player.hurtTime > 0 || now - lastHit > 3000) combo = 0;
        if (pending == null) return;
        if (pending.hurtTime > 0) { combo++; lastHit = now; pending = null; }
        else if (now - pendingAt > 1000) pending = null;
    }

    static void crosshair(GuiGraphicsExtractor g) {
        var m = Config.data.mods.get("Crosshair");
        int color = m.color == 0 ? Theme.accentColor() : m.color;
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() / 2f, g.guiHeight() / 2f);
        g.pose().scale(m.scale);
        if (m.bg) { g.fill(-6, -2, 6, 1, 0xFF000000); g.fill(-2, -6, 1, 6, 0xFF000000); }
        g.fill(-5, -1, -2, 0, color); g.fill(1, -1, 5, 0, color);
        g.fill(-1, -5, 0, -2, color); g.fill(-1, 1, 0, 5, color);
        g.pose().popMatrix();
    }
}
