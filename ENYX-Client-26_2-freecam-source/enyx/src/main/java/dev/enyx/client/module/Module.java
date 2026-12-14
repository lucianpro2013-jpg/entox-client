package dev.enyx.client.module;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public abstract class Module {
    protected static final Minecraft mc = Minecraft.getInstance();

    public final String name, description;
    public final Category category;
    /** Cheat modules only run where Safety.allowed() is true. */
    public final boolean cheat;
    public final List<Setting> settings = new ArrayList<>();
    public int key = -1;
    public boolean enabled;
    /** True while the module is actually doing something (enabled, in a world, permitted). */
    public boolean running;
    /** False for modules that must never switch themselves back on in a later world or session. */
    public boolean persistent = true;

    protected Module(String name, Category category, boolean cheat, String description) {
        this.name = name; this.category = category; this.cheat = cheat; this.description = description;
    }

    protected Setting add(Setting s) { settings.add(s); return s; }
    protected LocalPlayer player() { return mc.player; }
    public void toggle() { enabled = !enabled; }
    protected void onEnable() {}
    /** May be called after leaving a world, so check for null. */
    protected void onDisable() {}
    protected void onTick() {}
}
