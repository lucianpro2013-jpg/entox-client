package dev.enyx.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** Temporary attribute bonuses, mirrored to the integrated server so singleplayer accepts them. */
public final class Attr {
    public static void set(Holder<Attribute> attribute, String name, double bonus) {
        Minecraft mc = Minecraft.getInstance();
        Identifier id = Identifier.fromNamespaceAndPath("enyx", name);
        if (mc.player != null) apply(mc.player, attribute, id, bonus);
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return;
        var uuid = mc.player.getUUID();
        server.execute(() -> {
            var sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) apply(sp, attribute, id, bonus);
        });
    }

    private static void apply(LivingEntity e, Holder<Attribute> attribute, Identifier id, double bonus) {
        AttributeInstance instance = e.getAttribute(attribute);
        if (instance == null) return;
        if (bonus == 0) instance.removeModifier(id);
        else instance.addOrUpdateTransientModifier(new AttributeModifier(id, bonus, AttributeModifier.Operation.ADD_VALUE));
    }
}
