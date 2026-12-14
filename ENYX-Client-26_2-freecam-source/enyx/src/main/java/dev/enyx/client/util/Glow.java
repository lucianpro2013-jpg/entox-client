package dev.enyx.client.util;

import dev.enyx.client.gui.Theme;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.render.Esp;
import dev.enyx.client.module.render.ItemEsp;
import dev.enyx.client.module.render.PlayerEsp;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public final class Glow {
    /** Outline colour for an entity, or 0 when no ESP module wants it. */
    public static int colour(Entity e) {
        if (e == Minecraft.getInstance().player) return 0;
        if (e instanceof Player && ModuleManager.running(PlayerEsp.class)) return Theme.get().accent2();
        if (e instanceof Mob && ModuleManager.running(Esp.class)) return 0xFFFF5060;
        if (e instanceof ItemEntity && ModuleManager.running(ItemEsp.class)) return 0xFFFFD040;
        return 0;
    }
}
