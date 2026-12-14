package dev.enyx.client.module.render;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Fullbright extends Module {
    private boolean added;

    @Override protected void onTick() {
        if (player().hasEffect(MobEffects.NIGHT_VISION)) return;
        player().addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        added = true;
    }
    @Override protected void onDisable() {
        if (added && player() != null) player().removeEffect(MobEffects.NIGHT_VISION);
        added = false;
    }

    public Fullbright() { super("Fullbright", Category.RENDER, false, "See in the dark using a local night vision effect"); }
}
