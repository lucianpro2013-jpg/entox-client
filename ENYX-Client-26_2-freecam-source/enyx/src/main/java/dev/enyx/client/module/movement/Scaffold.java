package dev.enyx.client.module.movement;

import dev.enyx.client.module.Category;
import dev.enyx.client.module.Module;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Scaffold extends Module {
    @Override protected void onTick() {
        if (mc.gui.screen() != null) return;
        var p = player();
        BlockPos below = BlockPos.containing(p.getX(), p.getY() - 0.5, p.getZ());
        if (!mc.level.getBlockState(below).canBeReplaced()) return;
        int slot = -1;
        for (int i = 0; i < 9 && slot < 0; i++)
            if (p.getInventory().getItem(i).getItem() instanceof BlockItem item
                    && item.getBlock().defaultBlockState().isCollisionShapeFullBlock(mc.level, below)) slot = i;
        if (slot < 0) return;
        for (Direction side : Direction.values()) {
            BlockPos neighbor = below.relative(side);
            if (mc.level.getBlockState(neighbor).canBeReplaced()) continue;
            Direction face = side.getOpposite();
            Vec3 hit = Vec3.atCenterOf(neighbor).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
            int previous = p.getInventory().getSelectedSlot();
            p.getInventory().setSelectedSlot(slot);
            mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, neighbor, false));
            p.swing(InteractionHand.MAIN_HAND);
            p.getInventory().setSelectedSlot(previous);
            return;
        }
    }

    public Scaffold() { super("Scaffold", Category.MOVEMENT, true, "Places blocks from your hotbar under your feet"); }
}
