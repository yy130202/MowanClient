package client.feature.impl.player;

import client.event.impl.EventPacketSend;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CameraManager;
import client.utils.RotationUtils;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class BedBreaker extends Module {
    public static NumberValue range = new NumberValue("Range", 4, 1, 10);

    public static BlockPos target;
    public static BlockPos destroyingPos;
    public static Direction destroyingFacing;
    public static Integer originSlot;

    public BedBreaker() {
        name = "BedBreaker";
        category = Category.Player;
        addValues(range);
    }

    public static boolean isSimilarColor(int a, int b, int tol) {
        int ca = a & 0xFFFFFF;
        int cb = b & 0xFFFFFF;
        int ar = (ca >> 16) & 0xFF;
        int ag = (ca >> 8) & 0xFF;
        int ab = ca & 0xFF;
        int br = (cb >> 16) & 0xFF;
        int bg = (cb >> 8) & 0xFF;
        int bb2 = cb & 0xFF;
        int dr = ar - br;
        int dg = ag - bg;
        int db = ab - bb2;
        int dist = dr * dr + dg * dg + db * db;
        int t = tol;
        int thr = t * t * 3;
        return dist <= thr;
    }

    public boolean isOwnBed(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level.getBlockState(pos);
        if (!(state.getBlock() instanceof BedBlock bb)) return false;

        ItemStack head = mc.player.getItemBySlot(EquipmentSlot.HEAD);
        if (head == null || head.isEmpty() || !(head.getItem() instanceof DyeableLeatherItem leather)) return false;

        int helmetColor = leather.getColor(head);
        DyeColor bedDye = bb.getColor();
        if (bedDye == null) return false;
        int bedColor = bedDye.getFireworkColor();


        return isSimilarColor(bedColor, helmetColor, 46); 
    }

    public boolean isBedExposed(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level.getBlockState(pos);
        if (!(state.getBlock() instanceof BedBlock)) return false;

        Direction facing = state.getValue(BedBlock.FACING);
        net.minecraft.world.level.block.state.properties.BedPart part = state.getValue(BedBlock.PART);
        BlockPos otherHalf = part == net.minecraft.world.level.block.state.properties.BedPart.HEAD 
            ? pos.relative(facing.getOpposite()) 
            : pos.relative(facing);

        
        if (isBlockExposed(pos)) return true;
        if (isBlockExposed(otherHalf)) return true;

        return false;
    }

    private boolean isBlockExposed(BlockPos p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level.getBlockState(p.above()).isAir()) return true;
        if (mc.level.getBlockState(p.north()).isAir()) return true;
        if (mc.level.getBlockState(p.south()).isAir()) return true;
        if (mc.level.getBlockState(p.east()).isAir()) return true;
        if (mc.level.getBlockState(p.west()).isAir()) return true;
        return false;
    }

    public BlockPos getClosestObstacle(BlockPos bedPos) {
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level.getBlockState(bedPos);
        if (!(state.getBlock() instanceof BedBlock)) return bedPos;

        Direction facing = state.getValue(BedBlock.FACING);
        BedPart part = state.getValue(BedBlock.PART);

        BlockPos head = part == BedPart.HEAD ? bedPos : bedPos.relative(facing); 
        BlockPos realHead = part == BedPart.HEAD ? bedPos : bedPos.relative(facing);
        BlockPos realFoot = part == BedPart.HEAD ? bedPos.relative(facing.getOpposite()) : bedPos;
        

        BlockPos front = realHead.relative(facing);

        BlockPos back = realFoot.relative(facing.getOpposite());
        
        Vec3 eye = mc.player.getEyePosition(mc.getFrameTime());
        double d1 = eye.distanceTo(Vec3.atCenterOf(front));
        double d2 = eye.distanceTo(Vec3.atCenterOf(back));
        
        return d1 <= d2 ? front : back;
    }

    public BlockPos findTargetBed() {
        Minecraft mc = Minecraft.getInstance();
        BlockPos playerPos = mc.player.blockPosition();
        int r = range.value.intValue();

        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        Vec3 eye = mc.player.getEyePosition(mc.getFrameTime());
        

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    BlockState state = mc.level.getBlockState(pos);
                    
                    if (!(state.getBlock() instanceof BedBlock)) continue;
                    
                    if (isOwnBed(pos)) continue;

                    Vec3 center = Vec3.atCenterOf(pos);
                    double dist = eye.distanceTo(center);
                    if (dist > r) continue;
                    
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    public static void slotBack() {
        Minecraft mc = Minecraft.getInstance();
        if (originSlot != null) {
            mc.player.getInventory().selected = originSlot;
            originSlot = null;
        }
    }
    
    public void reset() {
        Minecraft mc = Minecraft.getInstance();
        if (destroyingPos != null) {
            if (mc.gameMode != null && mc.gameMode.isDestroying()) {
                mc.gameMode.stopDestroyBlock();
            }
            destroyingPos = null;
            destroyingFacing = null;
        }
        target = null;
        slotBack();
    }

    public static void aimToBlock(BlockPos pos, Direction facing) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 eye = mc.player.getEyePosition(mc.getFrameTime());
        
        // Aim at the center of the specific face to ensure server accepts the packet
        Vec3 center = Vec3.atCenterOf(pos);
        
        if (facing != null) {
            double x = pos.getX() + 0.5 + facing.getStepX() * 0.5;
            double y = pos.getY() + 0.5 + facing.getStepY() * 0.5;
            double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.5;

            // Fix for Bed height: Beds are not full blocks (Height ~0.56)
            BlockState state = mc.level.getBlockState(pos);
            if (state.getBlock() instanceof BedBlock) {
                if (facing == Direction.UP) {
                    // Top face: Aim exactly at bed surface
                    y = pos.getY() + 0.5625;
                } else if (facing.getAxis().isHorizontal()) {
                    // Side faces (Front/Back/Left/Right): Aim at middle of the bed's height
                    // Bed height is 0.5625, so middle is ~0.28
                    y = pos.getY() + 0.28125;
                }
            }
            
            center = new Vec3(x, y, z);
        }
        
        Vec2 rp = RotationUtils.aimToPoint(eye, center);
        CameraManager.setRotation(rp.x, rp.y);
    }

    public static void holdBestTool(BlockState blockState) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).isEmpty()) continue;
            if (mc.player.getInventory().getItem(i) == AutoTool.fastestToolHotbar(blockState)) {
                if (originSlot == null) originSlot = mc.player.getInventory().selected;
                mc.player.getInventory().selected = i;
                break;
            }
        }
    }
    
    public static Direction getExposedDirection(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level.getBlockState(pos);
        
        // Prioritize Bed Front/Back faces if it is a bed
        if (state.getBlock() instanceof BedBlock) {
            Direction facing = state.getValue(BedBlock.FACING);
            Direction opposite = facing.getOpposite();
            
            // Check Front (Facing)
            if (mc.level.getBlockState(pos.relative(facing)).isAir()) return facing;
            
            // Check Back (Opposite)
            if (mc.level.getBlockState(pos.relative(opposite)).isAir()) return opposite;
        }

        if (mc.level.getBlockState(pos.above()).isAir()) return Direction.UP;
        if (mc.level.getBlockState(pos.north()).isAir()) return Direction.NORTH;
        if (mc.level.getBlockState(pos.south()).isAir()) return Direction.SOUTH;
        if (mc.level.getBlockState(pos.east()).isAir()) return Direction.EAST;
        if (mc.level.getBlockState(pos.west()).isAir()) return Direction.WEST;
        if (mc.level.getBlockState(pos.below()).isAir()) return Direction.DOWN;
        return Direction.UP; // Default fallback
    }

    public static void destroyTick(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        
        if (destroyingPos == null || !destroyingPos.equals(pos)) {
            destroyingFacing = getExposedDirection(pos);
            destroyingPos = pos;
            
            mc.gameMode.startDestroyBlock(pos, destroyingFacing);
            mc.player.swing(InteractionHand.MAIN_HAND);
        } else {
            if (destroyingFacing == null) destroyingFacing = getExposedDirection(pos);
            
            mc.gameMode.continueDestroyBlock(pos, destroyingFacing);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    @Override
    public void onEnable() {
        target = null;
        destroyingPos = null;
        destroyingFacing = null;
        originSlot = null;
    }

    @Override
    public void onDisable() {
        reset();
        CameraManager.keep = 1;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        BlockPos foundBed = findTargetBed();

        if (foundBed == null) {
            reset();
            return;
        }
        
        BlockPos actualTarget;
        if (isBedExposed(foundBed)) {
            actualTarget = foundBed;
        } else {
            actualTarget = getClosestObstacle(foundBed);
        }

        if (target != null && !target.equals(actualTarget)) {
            reset();
            target = actualTarget;
        } else {
            target = actualTarget;
        }
        
        Direction aimFace = (destroyingPos != null && destroyingPos.equals(target)) ? destroyingFacing : getExposedDirection(target);
        
        aimToBlock(target, aimFace);
        BlockState state = mc.level.getBlockState(target);
        holdBestTool(state);
        destroyTick(target);
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        if (target != null && event.packet instanceof ServerboundInteractPacket) {
            event.cancel = true;
        }
    }
}
