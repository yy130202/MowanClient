package client.feature.impl.player;


import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CameraManager;
import client.utils.InventoryUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * @author 手淫
 */
public class AutoWaterBucket extends Module {
    public static int status;
    public static Integer back;

    public AutoWaterBucket() {
        name = "AutoWaterBucket";
        category = Category.Player;
    }

    public static boolean buildRangeClosetToGround() {
        Minecraft mc = Minecraft.getInstance();
        Vec3 pos = mc.player.position();
        for (var search = pos.y; search > pos.y - mc.player.getBlockReach(); search--) {
            BlockPos blockPos = BlockPos.containing(pos.x, search, pos.z);
            BlockState state = mc.level.getBlockState(blockPos);
            if (state.getBlock() instanceof AirBlock) {
            } else {
                return true;
            }
        }
        return false;
    }

    public static boolean willGetFallDamage() {
        Minecraft mc = Minecraft.getInstance();
        Vec3 pos = mc.player.position();
        for (var search = pos.y; search > mc.level.getMinBuildHeight(); search--) {
            BlockPos blockPos = BlockPos.containing(pos.x, search, pos.z);
            BlockState state = mc.level.getBlockState(blockPos);
            if (state.getBlock() instanceof AirBlock) continue;
            if (state.getBlock() instanceof BedBlock) return false;
            if (state.getBlock() instanceof HayBlock) return false;
            if (state.getBlock() instanceof WebBlock) return false;
            if (state.getBlock() instanceof HoneyBlock) return false;
            if (state.getBlock() instanceof SlimeBlock) return false;
            if (state.getBlock() instanceof WaterlilyBlock) return false;
            if (state.getBlock() instanceof ScaffoldingBlock) return false;
            return true;
        }
        return false;
    }

    public static void nextStatus() {
        status++;
    }

    public static void resetStatus() {
        status = 0;
    }

    public static void slotBack() {
        if (back != null) {
            Minecraft.getInstance().player.getInventory().selected = back;
            back = null;
        }
    }

    public static boolean handleFall() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.fallDistance > mc.player.getBlockReach()) {
            if (willGetFallDamage()) {
                if (buildRangeClosetToGround()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean handleInWeb() {
        Minecraft mc = Minecraft.getInstance();

        BlockPos body = mc.player.blockPosition();
        BlockPos head = body.above();
        BlockState bodyState = mc.level.getBlockState(body);
        BlockState headState = mc.level.getBlockState(head);

        return bodyState.getBlock() instanceof WebBlock || headState.getBlock() instanceof WebBlock;
    }

    public static boolean handleInFire() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)) return false;
        return mc.player.isOnFire();
    }

    public static void placeWater() {
        Minecraft mc = Minecraft.getInstance();

        Integer itemHotbar = InventoryUtils.findItemHotbar(Items.WATER_BUCKET);
        if (itemHotbar != null) {
            back = mc.player.getInventory().selected;
            mc.player.getInventory().selected = itemHotbar;
            CameraManager.setRotation(mc.player.getYRot(), 90);
            mc.gameRenderer.pick(mc.getFrameTime());
            if (mc.hitResult instanceof BlockHitResult hitResult) {
                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    InteractionResult interactionResult = mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                    if (interactionResult.shouldSwing()) {
                        mc.player.swing(InteractionHand.MAIN_HAND);
                    }
                }
            }
        }
    }

    public static void backWater() {
        Minecraft mc = Minecraft.getInstance();

        Integer itemHotbar = InventoryUtils.findItemHotbar(Items.BUCKET);
        if (itemHotbar != null) {
            mc.player.getInventory().selected = itemHotbar;
            CameraManager.setRotation(mc.player.getYRot(), 90);
            mc.gameRenderer.pick(mc.getFrameTime());
            if (mc.hitResult instanceof BlockHitResult hitResult) {
                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    InteractionResult interactionResult = mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                    if (interactionResult.shouldSwing()) {
                        mc.player.swing(InteractionHand.MAIN_HAND);
                    }
                }
            }
        }
    }

    @Override
    public void onEnable() {
        back = null;
        resetStatus();
    }

    @Override
    public void onDisable() {
        back = null;
        resetStatus();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        switch (status) {
            case 0 -> {
                if (handleFall() || handleInWeb() || handleInFire()) {
                    placeWater();
                    nextStatus();
                }
            }
            case 1 -> {
                if (mc.player.getMainHandItem().getItem() == Items.BUCKET) {
                    if (handleFall() || handleInWeb() || handleInFire()) {
                        return;
                    }
                    if (mc.player.onGround() || mc.player.isInWater() || mc.player.fallDistance == 0) {
                        backWater();
                        slotBack();
                        resetStatus();
                    }
                } else {
                    resetStatus();
                }
            }
        }
    }
}