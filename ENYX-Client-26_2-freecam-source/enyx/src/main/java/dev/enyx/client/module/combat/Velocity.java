package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import net.minecraft.world.phys.Vec3;

public final class Velocity extends Module {
    public final Setting horizontal = add(Setting.number("Horizontal %", 0, 0, 100, 5));
    public final Setting vertical = add(Setting.number("Vertical %", 0, 0, 100, 5));

    public Vec3 scale(Vec3 v) {
        double h = horizontal.num() / 100;
        return new Vec3(v.x * h, v.y * vertical.num() / 100, v.z * h);
    }

    public Velocity() { super("Velocity", Category.COMBAT, true, "Scales the knockback you take"); }
}
