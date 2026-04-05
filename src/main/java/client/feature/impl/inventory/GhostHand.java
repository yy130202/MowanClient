package client.feature.impl.inventory;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * @author Naven
 */
public class GhostHand extends Module {

    public GhostHand() {
        name = "GhostHand";
        category = Category.Inventory;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyUse.isDown()) return;
        if (mc.player.isShiftKeyDown()) return;

        HitResult hitResult = mc.player.pick(mc.player.getBlockReach(), mc.getFrameTime(), false);
        if (hitResult instanceof BlockHitResult blockHitResult) {
            if (mc.level.getBlockState(blockHitResult.getBlockPos()).hasBlockEntity()) return;
        }

        for (int i = 1; i < mc.player.getBlockReach() * 10; i++) {
            Vec3 direction = Vec3.directionFromRotation(mc.player.getXRot(), mc.player.getYRot()).normalize().scale(0.1);
            Vec3 checkPosVec = mc.player.getEyePosition().add(direction.scale(i));

            BlockPos pos = BlockPos.containing(checkPosVec);

            if (mc.level.getBlockState(pos).hasBlockEntity()) {
                Vec3 hitVec = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

                BlockHitResult newHitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);

                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, newHitResult);
                return;
            }
        }
    }
}