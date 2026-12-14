package dev.enyx.client.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.enyx.client.gui.ClickGuiScreen;
import dev.enyx.client.gui.HudRenderer;
import dev.enyx.client.module.Module;
import dev.enyx.client.module.ModuleManager;
import dev.enyx.client.module.Setting;
import dev.enyx.client.util.Safety;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** JSON profiles in config/enyx/profiles. */
public final class ConfigManager {
    public static String active = "default";

    private static Path folder() { return Safety.dir().resolve("profiles"); }
    private static Path file(String name) { return folder().resolve(name.replaceAll("[^A-Za-z0-9_-]", "_") + ".json"); }

    public static void loadActive() {
        try {
            Path marker = Safety.dir().resolve("active.txt");
            if (Files.exists(marker)) active = Files.readString(marker).trim();
        } catch (IOException e) {
            System.err.println("[ENYX] Could not read active profile: " + e);
        }
        load(active);
    }

    public static List<String> list() {
        try (Stream<Path> files = Files.list(folder())) {
            return files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                .map(n -> n.substring(0, n.length() - 5)).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    public static void delete(String name) {
        try { if (!name.equals(active)) Files.deleteIfExists(file(name)); }
        catch (IOException e) { System.err.println("[ENYX] Could not delete profile: " + e); }
    }

    public static void save(String name) {
        JsonObject root = new JsonObject(), modules = new JsonObject(), hud = new JsonObject(), panels = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject(), settings = new JsonObject();
            o.addProperty("enabled", m.persistent && m.enabled);
            o.addProperty("key", m.key);
            for (Setting s : m.settings) settings.addProperty(s.name, s.raw());
            o.add("settings", settings);
            modules.add(m.name, o);
        }
        HudRenderer.ELEMENTS.forEach((id, e) -> {
            JsonObject o = new JsonObject();
            o.addProperty("x", e.x); o.addProperty("y", e.y); o.addProperty("right", e.right);
            hud.add(id, o);
        });
        for (var p : ClickGuiScreen.PANELS) {
            if (!p.placed) continue;
            JsonObject o = new JsonObject();
            o.addProperty("x", p.x); o.addProperty("y", p.y); o.addProperty("collapsed", p.collapsed);
            panels.add(p.title, o);
        }
        root.add("modules", modules);
        root.add("hud", hud);
        root.add("panels", panels);
        try {
            Files.createDirectories(folder());
            Files.writeString(file(name), new GsonBuilder().setPrettyPrinting().create().toJson(root));
            Files.writeString(Safety.dir().resolve("active.txt"), name);
            active = name;
        } catch (IOException e) {
            System.err.println("[ENYX] Could not save profile: " + e);
        }
    }

    public static void load(String name) {
        Path path = file(name);
        if (!Files.exists(path)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            JsonObject modules = root.getAsJsonObject("modules");
            for (Module m : ModuleManager.ALL) {
                JsonObject o = modules.getAsJsonObject(m.name);
                if (o == null) continue;
                if (m.persistent) m.enabled = o.get("enabled").getAsBoolean();
                m.key = o.get("key").getAsInt();
                JsonObject settings = o.getAsJsonObject("settings");
                for (Setting s : m.settings) if (settings.has(s.name)) s.set(settings.get(s.name).getAsDouble());
            }
            JsonObject hud = root.getAsJsonObject("hud");
            HudRenderer.ELEMENTS.forEach((id, e) -> {
                JsonObject o = hud.getAsJsonObject(id);
                if (o == null) return;
                e.x = o.get("x").getAsInt(); e.y = o.get("y").getAsInt(); e.right = o.get("right").getAsBoolean();
            });
            JsonObject panels = root.getAsJsonObject("panels");
            for (var p : ClickGuiScreen.PANELS) {
                JsonObject o = panels.getAsJsonObject(p.title);
                if (o == null) continue;
                p.x = o.get("x").getAsInt(); p.y = o.get("y").getAsInt();
                p.collapsed = o.get("collapsed").getAsBoolean(); p.placed = true;
            }
            active = name;
            Files.writeString(Safety.dir().resolve("active.txt"), name);
        } catch (IOException | RuntimeException e) {
            System.err.println("[ENYX] Could not load profile " + name + ": " + e);
        }
    }
}
