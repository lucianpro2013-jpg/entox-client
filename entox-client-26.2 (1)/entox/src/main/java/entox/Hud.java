package entox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.*;

public class Hud {
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    static void frame(GuiGraphicsExtractor g) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() instanceof Screens.Editor) return;
        boolean down = mc.options.keyAttack.isDown();
        long now = System.currentTimeMillis();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        for (String n : Config.HUD) if (Config.data.mods.get(n).on) draw(g, n);
    }

    static List<String> lines(String n) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (n.equals("Custom Text")) return List.of(Config.data.text);
        if (p == null) return List.of(n);
        return switch (n) {
            case "Combo" -> List.of("Combo " + Pvp.combo);
            case "Reach" -> List.of("Reach " + (Pvp.reach < 0 ? "-" : String.format("%.2f", Pvp.reach)));
            case "FPS" -> List.of("FPS " + mc.getFps());
            case "CPS" -> List.of("CPS " + clicks.size());
            case "Ping" -> {
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
                yield List.of("Ping " + (info == null ? "-" : info.getLatency() + " ms"));
            }
            case "Coordinates" -> List.of("XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
            case "Direction" -> List.of("Facing " + p.getDirection().getName());
            case "Keystrokes" -> {
                var o = mc.options;
                yield List.of("    " + key(o.keyUp.isDown(), "W"), key(o.keyLeft.isDown(), "A") + " " + key(o.keyDown.isDown(), "S") + " " + key(o.keyRight.isDown(), "D"),
                    key(o.keyAttack.isDown(), "LMB") + " " + key(o.keyUse.isDown(), "RMB"), key(o.keyJump.isDown(), "SPACE"));
            }
            case "Potions" -> {
                var out = p.getActiveEffects().stream().map(e -> e.getEffect().value().getDisplayName().getString() + " "
                    + (e.getAmplifier() + 1) + (e.isInfiniteDuration() ? "" : "  " + e.getDuration() / 20 + "s")).toList();
                yield out.isEmpty() ? List.of("No effects") : out;
            }
            default -> List.of(n);
        };
    }
    private static String key(boolean down, String k) { return down ? "[" + k + "]" : " " + k + " "; }

    static int[] size(String n) {
        if (n.equals("Armor")) return new int[]{72, 18};
        var font = Minecraft.getInstance().font;
        var l = lines(n);
        return new int[]{l.stream().mapToInt(font::width).max().orElse(20) + 8, l.size() * 10 + 4};
    }

    static void draw(GuiGraphicsExtractor g, String n) {
        var mc = Minecraft.getInstance();
        var m = Config.data.mods.get(n);
        int[] s = size(n);
        g.pose().pushMatrix();
        g.pose().translate(m.x, m.y);
        g.pose().scale(m.scale);
        if (m.bg) g.fill(0, 0, s[0], s[1], 0x90000000);
        if (n.equals("Armor") && mc.player != null) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                var stack = mc.player.getItemBySlot(slots[i]);
                g.item(stack, i * 18, 1);
                g.itemDecorations(mc.font, stack, i * 18, 1);
            }
        } else {
            int y = 3;
            for (String line : lines(n)) { g.text(mc.font, line, 4, y, m.color == 0 ? Theme.accentColor() : m.color); y += 10; }
        }
        g.pose().popMatrix();
    }
}
