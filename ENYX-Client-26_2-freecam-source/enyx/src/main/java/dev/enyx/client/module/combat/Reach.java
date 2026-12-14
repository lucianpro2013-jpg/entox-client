package dev.enyx.client.module.combat;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.Attr;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Reach extends Module {
    private final Setting entity = add(Setting.number("Extra entity reach", 1.0, 0, 3, 0.1));
    private final Setting block = add(Setting.number("Extra block reach", 1.0, 0, 3, 0.1));

    @Override protected void onTick() {
        Attr.set(Attributes.ENTITY_INTERACTION_RANGE, "reach_entity", entity.num());
        Attr.set(Attributes.BLOCK_INTERACTION_RANGE, "reach_block", block.num());
    }
    @Override protected void onDisable() {
        Attr.set(Attributes.ENTITY_INTERACTION_RANGE, "reach_entity", 0);
        Attr.set(Attributes.BLOCK_INTERACTION_RANGE, "reach_block", 0);
    }

    public Reach() { super("Reach", Category.COMBAT, true, "Longer block and entity reach (full effect in singleplayer)"); }
}
