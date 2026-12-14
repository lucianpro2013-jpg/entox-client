package dev.enyx.client.module.player;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseFireBlock;

public final class AntiFire extends Module {
    @Override protected void onTick() {
        var p = player();
        for (BlockPos pos : BlockPos.betweenClosed(p.blockPosition().offset(-2, -1, -2), p.blockPosition().offset(2, 2, 2)))
            if (mc.level.getBlockState(pos).getBlock() instanceof BaseFireBlock) {
                mc.gameMode.startDestroyBlock(pos.immutable(), Direction.UP);
                break;
            }
        var server = mc.getSingleplayerServer();
        if (server == null || !p.isOnFire()) return;
        var uuid = p.getUUID();
        server.execute(() -> {
            var sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) sp.clearFire();
        });
    }

    public AntiFire() { super("AntiFire", Category.PLAYER, true, "Punches out nearby fire and, in singleplayer, stops you burning"); }
}
