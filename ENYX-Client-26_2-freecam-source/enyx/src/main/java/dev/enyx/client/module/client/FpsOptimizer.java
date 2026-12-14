package dev.enyx.client.module.client;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import net.minecraft.client.CloudStatus;

public final class FpsOptimizer extends Module {
    private final Setting render = add(Setting.number("Render distance", 8, 2, 16, 1));
    private int oldRender, oldSimulation;
    private boolean oldShadows;
    private CloudStatus oldClouds;

    @Override protected void onEnable() {
        var o = mc.options;
        oldRender = o.renderDistance().get();
        oldSimulation = o.simulationDistance().get();
        oldShadows = o.entityShadows().get();
        oldClouds = o.cloudStatus().get();
        o.renderDistance().set(Math.min(oldRender, render.integer()));
        o.simulationDistance().set(Math.min(oldSimulation, 8));
        o.entityShadows().set(false);
        o.cloudStatus().set(CloudStatus.OFF);
    }
    @Override protected void onDisable() {
        if (oldClouds == null) return;
        var o = mc.options;
        o.renderDistance().set(oldRender);
        o.simulationDistance().set(oldSimulation);
        o.entityShadows().set(oldShadows);
        o.cloudStatus().set(oldClouds);
        oldClouds = null;
    }

    public FpsOptimizer() { super("FPS Optimizer", Category.CLIENT, false, "Lowers costly video settings and restores them after"); }
}
