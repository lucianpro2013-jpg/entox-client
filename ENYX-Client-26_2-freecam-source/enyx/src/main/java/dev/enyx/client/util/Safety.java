package dev.enyx.client.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Cheat modules are limited to your own world and to servers you list in
 * config/enyx/allowed_servers.txt (servers that you run or that permit cheats).
 */
public final class Safety {
    private static final Set<String> SERVERS = new HashSet<>();

    public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("enyx"); }

    public static void load() {
        Path file = dir().resolve("allowed_servers.txt");
        try {
            Files.createDirectories(dir());
            if (!Files.exists(file)) Files.write(file, List.of(
                "# One server address per line, exactly as typed in the server list.",
                "# Only add servers you own or that allow cheat clients. Restart after editing."));
            for (String line : Files.readAllLines(file)) {
                String s = line.trim().toLowerCase(Locale.ROOT);
                if (!s.isEmpty() && !s.startsWith("#")) SERVERS.add(s);
            }
        } catch (IOException e) {
            System.err.println("[ENYX] Could not read allowed servers: " + e);
        }
    }

    public static boolean allowed() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.hasSingleplayerServer()) return true;
        ServerData server = mc.getCurrentServer();
        return server != null && SERVERS.contains(server.ip.trim().toLowerCase(Locale.ROOT));
    }
}
