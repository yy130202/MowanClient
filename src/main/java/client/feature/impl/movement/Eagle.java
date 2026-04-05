package client.feature.impl.movement;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.KeyManager;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class Eagle extends Module {

    public static NumberValue pitch = new NumberValue("Pitch", 60, 45, 90);
    public static BoolValue backing = new BoolValue("Backing", true);
    public static BoolValue holdingBlock = new BoolValue("Holding Block", false);
    public static BoolValue autoPlace = new BoolValue("Auto Place", true);

    public Eagle() {
        name = "Eagle";
        category = Category.Movement;
        addValues(pitch, backing, holdingBlock, autoPlace);
    }

    //感谢氯雷他定，修了老goose的类型强转的屎
    public static BlockPos getBlockPosUnderPlayer() {
        Minecraft mc = Minecraft.getInstance();
        return BlockPos.containing(mc.player.getX(), mc.player.getY() - 1, mc.player.getZ());
    }

    public static BlockState getBlockStateUnderPlayer() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level.getBlockState(getBlockPosUnderPlayer());
    }

    public static boolean canPlace() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.hitResult instanceof BlockHitResult hitResult) {
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos willPlacePos = hitResult.getBlockPos().relative(hitResult.getDirection());
                return mc.level.getBlockState(willPlacePos).canBeReplaced();
            }
        }
        return false;
    }

    public static boolean holdingGoodBlock() {
        Minecraft mc = Minecraft.getInstance();
        return Scaffold.isGoodBlockItem(mc.player.getMainHandItem()) || Scaffold.isGoodBlockItem(mc.player.getOffhandItem());
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.getXRot() > pitch.value) {
            if (!backing.value || mc.player.input.forwardImpulse <= 0) {
                if (!holdingBlock.value || holdingGoodBlock()) {
                    BlockState blockState = getBlockStateUnderPlayer();
                    if (blockState.isAir() || blockState.canBeReplaced()) {
                        mc.options.keyShift.setDown(true);
                        if (autoPlace.value && holdingGoodBlock() && canPlace()) {
                            KeyMapping.click(mc.options.keyUse.getKey());
                        }
                        return;
                    }
                }
            }
        }
        KeyManager.resetShift();
    }

    @Override
    public void onDisable() {
        KeyManager.resetShift();
    }
}