package entox;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Entox implements ClientModInitializer {
    private Integer fovBeforeZoom;

    @Override public void onInitializeClient() {
        Config.load();
        Pvp.init();
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, delta) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (Config.data.mods.get("Crosshair").on && mc.options.getCameraType().isFirstPerson()) Pvp.crosshair(g);
            else vanilla.extractRenderState(g, delta);
        });
        var menu = key("key.entox.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        var zoom = key("key.entox.zoom", GLFW.GLFW_KEY_C);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("entox", "hud"), (g, delta) -> Hud.frame(g));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Pvp.tick(mc);
            if (mc.gui.screen() instanceof TitleScreen) mc.gui.setScreen(new Screens.Title());
            while (menu.consumeClick()) if (mc.gui.screen() == null) mc.gui.setScreen(new Screens.Menu(null));
            boolean zooming = zoom.isDown() && Config.data.mods.get("Zoom").on;
            if (zooming && fovBeforeZoom == null) { fovBeforeZoom = mc.options.fov().get(); mc.options.fov().set(30); }
            if (!zooming && fovBeforeZoom != null) { mc.options.fov().set(fovBeforeZoom); fovBeforeZoom = null; }
        });
    }
    private KeyMapping key(String name, int code) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }
}
