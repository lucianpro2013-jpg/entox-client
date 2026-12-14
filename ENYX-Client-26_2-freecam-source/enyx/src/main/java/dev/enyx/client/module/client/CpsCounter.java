package dev.enyx.client.module.client;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;

public final class CpsCounter extends Module {
    public CpsCounter() { super("CPS Counter", Category.CLIENT, false, "Left and right clicks per second"); }
}
