package dev.enyx.client.util;

import dev.enyx.client.module.Setting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Combat {
    private static final Minecraft mc = Minecraft.getInstance();

    /** The three target toggles shared by combat modules. */
    public static final class Filter {
        public final Setting players = Setting.bool("Players", true);
        public final Setting hostile = Setting.bool("Hostile mobs", true);
        public final Setting passive = Setting.bool("Passive mobs", false);

        public List<Setting> all() { return List.of(players, hostile, passive); }

        public boolean test(Entity e) {
            if (!(e instanceof LivingEntity living) || e == mc.player || !living.isAlive()) return false;
            if (mc.player.isAlliedTo(e)) return false;
            if (e instanceof Player p) return players.on() && !p.isSpectator() && !p.isCreative();
            if (e instanceof Enemy) return hostile.on();
            return e instanceof Mob && passive.on();
        }
    }

    /** Closest visible target within range and within fov degrees of the crosshair. */
    public static LivingEntity find(Filter filter, double range, double fov) {
        LocalPlayer p = mc.player;
        Vec3 eye = p.getEyePosition();
        LivingEntity best = null;
        double bestDist = range * range;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!filter.test(e)) continue;
            double d = e.getBoundingBox().distanceToSqr(eye);
            if (d > bestDist || !p.hasLineOfSight(e)) continue;
            float[] r = rotationTo(e);
            if (Math.abs(Mth.wrapDegrees(r[0] - p.getYRot())) > fov / 2) continue;
            best = (LivingEntity) e;
            bestDist = d;
        }
        return best;
    }

    /** {yaw, pitch} from the player's eyes to the middle of the entity. */
    public static float[] rotationTo(Entity e) {
        Vec3 d = e.position().add(0, e.getBbHeight() * 0.6, 0).subtract(mc.player.getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        return new float[] { yaw, pitch };
    }

    public static void turnToward(Entity e, float maxStep) {
        LocalPlayer p = mc.player;
        float[] r = rotationTo(e);
        p.setYRot(p.getYRot() + Mth.clamp(Mth.wrapDegrees(r[0] - p.getYRot()), -maxStep, maxStep));
        p.setXRot(Mth.clamp(p.getXRot() + Mth.clamp(r[1] - p.getXRot(), -maxStep, maxStep), -90, 90));
    }

    public static void attack(Entity e) {
        mc.gameMode.attack(mc.player, e);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
