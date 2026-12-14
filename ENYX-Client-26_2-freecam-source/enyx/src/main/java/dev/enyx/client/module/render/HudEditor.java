package dev.enyx.client.module.render;

import dev.enyx.client.gui.HudEditorScreen;
import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;

public final class HudEditor extends Module {
    /** A button rather than a toggle, so it also works from the main menu. */
    @Override public void toggle() { mc.gui.setScreen(new HudEditorScreen()); }

    public HudEditor() { super("HUD Editor", Category.RENDER, false, "Drag HUD elements around"); }
}
