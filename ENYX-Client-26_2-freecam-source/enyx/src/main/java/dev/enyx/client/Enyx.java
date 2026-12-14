package dev.enyx.client;

import dev.enyx.client.config.ConfigManager;
import dev.enyx.client.gui.EnyxMenuScreen;
import dev.enyx.client.gui.HudRenderer;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.combat.Criticals;
import dev.enyx.client.util.Safety;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.InteractionResult;

public final class Enyx implements ClientModInitializer {
    public static final String VERSION = "1.0.0";
    public static final Minecraft mc = Minecraft.getInstance();
    /** Set by the menu's "Vanilla menu" button so the title screen is not replaced again. */
    public static boolean vanillaMenu;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Safety.load();
        ConfigManager.loadActive();
        HudRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> ModuleManager.tick());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save(ConfigManager.active);
            ModuleManager.shutdown();
        });
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == mc.player) Criticals.beforeAttack();
            return InteractionResult.PASS;
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen && !vanillaMenu)
                client.execute(() -> client.gui.setScreen(new EnyxMenuScreen()));
        });
    }
}
