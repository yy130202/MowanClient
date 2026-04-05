package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.feature.impl.misc.CameraManager;
import client.utils.InventoryUtils;
import client.utils.RotationUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import client.utils.MSTimer;

import java.util.Comparator;
import java.util.List;

public class AutoCobweb extends Module {
    public static BoolValue headAbove = new BoolValue("HeadAbove", false);
    public static NumberValue delay = new NumberValue("Delay", 500f, 0f, 2000f);

    private int stage = 0;
    private Player target;
    private Integer originalSlot;
    private boolean isWallPlacement = false;
    private BlockPos placedWebPos;
    private final MSTimer timer = new MSTimer();

    public AutoCobweb() {
        name = "AutoCobweb";
        category = Category.Combat;
        addValues(headAbove, delay);
    }

    @Override
    public void onEnable() {
        reset();
    }

    @Override
    public void onDisable() {
        reset();
    }

    private void reset() {
        stage = 0;
        target = null;
        isWallPlacement = false;
        placedWebPos = null;
        if (originalSlot != null) {
            Minecraft.getInstance().player.getInventory().selected = originalSlot;
            originalSlot = null;
        }
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        if (!timer.hasTimePassed(delay.value)) return;

        Integer webSlot = InventoryUtils.findItemHotbar(Items.COBWEB);
        if (webSlot == null) {
            return;
        }

        switch (stage) {
            case 0:
                findTarget();
                if (target != null) {
                    if (isStuck(target)) {
                        return;
                    }

                    if (originalSlot == null) {
                        originalSlot = mc.player.getInventory().selected;
                    }
                    
                    BlockPos placePos;
                    Direction backDir = Direction.fromYRot(target.getYRot()).getOpposite();
                    BlockPos backPos = target.blockPosition().relative(backDir);
                    
                    BlockPos wallPos = backPos.above();
                    BlockState wallState = mc.level.getBlockState(wallPos);
                    
                    if (wallState.isSolid() || mc.level.getBlockState(backPos).isSolid()) {
                         isWallPlacement = true;
                         placePos = headAbove.value ? target.blockPosition().above(2) : target.blockPosition().above();
                         
                         if (!mc.level.getBlockState(placePos).canBeReplaced()) {
                             placePos = target.blockPosition();
                             isWallPlacement = false;
                         }
                    } else {
                        isWallPlacement = false;

                        double speed = target.getDeltaMovement().length();

                        double scale = 2.0 + (mc.player.distanceTo(target) / 4.0);
                        if (speed < 0.05) scale = 0;
                        
                        Vec3 predicted = target.position().add(target.getDeltaMovement().scale(scale));
                        placePos = BlockPos.containing(predicted);

                        if (mc.level.getBlockState(placePos).isAir()) {
                            for (int i = 0; i < 3; i++) {
                                BlockPos below = placePos.below();
                                if (!mc.level.getBlockState(below).canBeReplaced()) {
                                    break; 
                                }
                                placePos = below;
                            }
                        }

                        if (!mc.level.getBlockState(placePos).canBeReplaced() || !hasSolidNeighbor(placePos)) {
                             placePos = target.blockPosition();
                        }
                    }

                    if (placeBlock(placePos, webSlot)) {
                        placedWebPos = placePos;
                        if (isWallPlacement) {
                             stage = 1;
                        } else {
                             stage = 3;
                        }
                    }
                }
                break;

            case 1:
                boolean killAuraOn = ModuleManager.getModule(KillAura.class).enable;
                if (!killAuraOn && target != null) {
                    lookAt(target.getEyePosition());
                    mc.gameMode.attack(mc.player, target);
                    mc.player.swing(InteractionHand.MAIN_HAND);
                }
                stage = 2;
                break;

            case 2:
                if (placedWebPos != null) {
                    Integer blockSlot = InventoryUtils.findItemHotbar(InventoryUtils.bestBlock().getItem());
                    if (blockSlot != null) {
                         placeBlockIfAir(placedWebPos.north(), blockSlot);
                         placeBlockIfAir(placedWebPos.south(), blockSlot);
                         placeBlockIfAir(placedWebPos.east(), blockSlot);
                         placeBlockIfAir(placedWebPos.west(), blockSlot);
                    }
                }
                stage = 3;
                break;

            case 3:
                reset();
                timer.reset();
                break;
        }
    }
    
    private boolean isStuck(Player p) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos pos = p.blockPosition();
        return mc.level.getBlockState(pos).getBlock() instanceof WebBlock || 
               mc.level.getBlockState(pos.above()).getBlock() instanceof WebBlock;
    }
    
    private void findTarget() {
        Minecraft mc = Minecraft.getInstance();
        List<? extends Player> players = mc.level.players();
        target = players.stream()
                .filter(p -> p != mc.player)
                .filter(p -> p.distanceTo(mc.player) <= 6)
                .min(Comparator.comparingDouble(p -> p.distanceTo(mc.player)))
                .orElse(null);
    }

    private void placeBlockIfAir(BlockPos pos, int slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level.getBlockState(pos).canBeReplaced()) {
            placeBlock(pos, slot);
        }
    }

    private boolean hasSolidNeighbor(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.relative(dir);
            if (mc.level.getBlockState(neighbor).isSolid()) {
                return true;
            }
        }
        return false;
    }

    private boolean placeBlock(BlockPos pos, int slot) {
        Minecraft mc = Minecraft.getInstance();

        List<Direction> dirs = new java.util.ArrayList<>(List.of(Direction.values()));
        dirs.sort(Comparator.comparingDouble(dir -> {
            BlockPos neighbor = pos.relative(dir);
            Direction face = dir.getOpposite();
            Vec3 hitVec = Vec3.atCenterOf(neighbor).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5));
            return mc.player.getEyePosition().distanceToSqr(hitVec);
        }));

        for (Direction dir : dirs) {
            BlockPos neighbor = pos.relative(dir);
            BlockState neighborState = mc.level.getBlockState(neighbor);
            
            if (!neighborState.canBeReplaced() && neighborState.isSolid()) {
                Direction face = dir.getOpposite();
                Vec3 hitVec = Vec3.atCenterOf(neighbor).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5));

                if (mc.player.getEyePosition().distanceTo(hitVec) > 4.5) {
                    continue;
                }

                mc.player.getInventory().selected = slot;

                lookAt(hitVec);

                InteractionResult result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, 
                    new BlockHitResult(hitVec, face, neighbor, false));
                    
                if (result.shouldSwing()) {
                    mc.player.swing(InteractionHand.MAIN_HAND);
                }
                
                return true;
            }
        }
        
        return false;
    }
    
    private void lookAt(Vec3 vec) {
         Minecraft mc = Minecraft.getInstance();
         Vec3 eyes = mc.player.getEyePosition();
         double dx = vec.x - eyes.x;
         double dy = vec.y - eyes.y;
         double dz = vec.z - eyes.z;
         double dist = Math.sqrt(dx * dx + dz * dz);
         
         float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90);
         float pitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
         
         CameraManager.setRotation(yaw, pitch);
    }
}
