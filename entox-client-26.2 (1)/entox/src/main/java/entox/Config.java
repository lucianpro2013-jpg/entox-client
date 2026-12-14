package entox;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static class Mod { public boolean on, bg = true; public int x, y, color; public float scale = 1; }
    public Map<String, Mod> mods = new LinkedHashMap<>();
    public int theme;
    public String text = "ENTO X";
    public static Config data = new Config();
    public static final String[] HUD = {"FPS", "CPS", "Ping", "Coordinates", "Direction", "Keystrokes", "Armor", "Potions", "Custom Text", "Combo", "Reach"};
    public static final String[] TOGGLES = {"Toggle Sprint", "Toggle Sneak", "Zoom", "Crosshair"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("entox.json");

    public static void load() {
        try {
            if (Files.exists(FILE)) data = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) {
            System.err.println("[ENTOX] Bad config, using defaults: " + e);
            data = new Config();
        }
        if (data == null) data = new Config();
        for (int i = 0; i < HUD.length; i++) data.mods.putIfAbsent(HUD[i], defaults(i));
        for (String s : TOGGLES) data.mods.putIfAbsent(s, new Mod());
    }
    public static Mod defaults(int i) {
        Mod m = new Mod();
        m.on = i < 4;
        m.x = i < 6 ? 6 : 110;
        m.y = 6 + (i % 6) * 18;
        return m;
    }
    public static void save() {
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(data)); }
        catch (Exception e) { System.err.println("[ENTOX] Save failed: " + e); }
    }
}
