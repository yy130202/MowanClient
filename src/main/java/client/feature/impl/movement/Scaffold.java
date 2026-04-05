package client.feature.impl.movement;

import client.event.impl.EventTick;
import client.feature.impl.movement.*;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CameraManager;
import client.utils.RotationUtils;
import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.LinkedList;
import java.util.List;

/**
 * @author 豆包
 * @author 手淫
 */
public class Scaffold extends Module {

    public static BoolValue snap = new BoolValue("Snap", false);
    public static Integer back;

    public static BlockWithFace currentWork;

    public static MethodHandle startUseItem;

    public Scaffold() {
        name = "Scaffold";
        category = Category.Movement;
        addValues(snap);
    }

    public static void init() {
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup());
            MethodType type = MethodType.methodType(void.class);
            startUseItem = lookup.findVirtual(Minecraft.class, "m_91277_", type).bindTo(Minecraft.getInstance());
            return;
        } catch (Exception e) {
        }
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup());
            MethodType type = MethodType.methodType(void.class);
            startUseItem = lookup.findVirtual(Minecraft.class, "startUseItem", type).bindTo(Minecraft.getInstance());
            return;
        } catch (Exception e) {
        }
    }

    public static Integer findBlockHotBar() {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < 9; i++) {
            if (isGoodBlockItem(mc.player.getInventory().getItem(i))) {
                return i;
            }
        }
        return null;
    }

    public static boolean isGoodBlockItem(ItemStack itemStack) {
        if (itemStack.getItem() instanceof BlockItem it) {
            if (it.getBlock() instanceof FallingBlock) {
            } else {
                if (it.getBlock().defaultBlockState().isSolid()) {
                    return true;
                }
            }
        }
        return false;
    }

    //豆包
    public static boolean isFaceVisible(BlockPos pos, Direction face) {
        Minecraft mc = Minecraft.getInstance();

        BlockState state = mc.level.getBlockState(pos);
        Vec3 myEye = mc.player.getEyePosition(mc.getFrameTime());

        // 获取方块的边界盒
        VoxelShape shape = state.getShape(mc.level, pos);
        if (shape.isEmpty()) return false;//有异常
        AABB aabb = shape.bounds();

        // 计算面的中心位置
        Vec3 faceCenter = getFaceCenter(pos, aabb, face);

        // 创建从玩家眼睛到面中心的射线
        Vec3 direction = faceCenter.subtract(myEye).normalize();
        double maxDistance = mc.player.getBlockReach();
        Vec3 endPos = myEye.add(direction.scale(maxDistance));

        // 进行射线追踪
        BlockHitResult hitResult = mc.level.clip(new ClipContext(new Vec3(myEye.x, myEye.y, myEye.z), new Vec3(endPos.x, endPos.y, endPos.z), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));

        // 如果击中的是当前方块，并且是同一个面，返回true
        BlockPos hitPos = hitResult.getBlockPos();
        Direction hitFace = hitResult.getDirection();

        return hitPos.equals(pos) && hitFace == face;
    }

    //豆包
    public static Vec3 getFaceCenter(BlockPos pos, AABB aabb, Direction face) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        // 根据面的方向调整坐标到面的中心
        double centerX = x + aabb.minX + (aabb.maxX - aabb.minX) / 2;
        double centerY = y + aabb.minY + (aabb.maxY - aabb.minY) / 2;
        double centerZ = z + aabb.minZ + (aabb.maxZ - aabb.minZ) / 2;
        return switch (face) {
            case WEST -> new Vec3(x + aabb.minX, centerY, centerZ);
            case EAST -> new Vec3(x + aabb.maxX, centerY, centerZ);
            case DOWN -> new Vec3(centerX, y + aabb.minY, centerZ);
            case UP -> new Vec3(centerX, y + aabb.maxY, centerZ);
            case NORTH -> new Vec3(centerX, centerY, z + aabb.minZ);
            case SOUTH -> new Vec3(centerX, centerY, z + aabb.maxZ);
        };
    }

    public static BlockWithFace shortest(List<BlockWithFace> list) {
        Minecraft mc = Minecraft.getInstance();

        if (list.isEmpty()) return null;

        BlockWithFace shortest = list.get(0);
        for (var item : list) {
            if (mc.player.position().distanceTo(item.faceCenter) < mc.player.position().distanceTo(shortest.faceCenter)) {
                BlockHitResult hitResult = mc.level.clip(new ClipContext(mc.player.getEyePosition(mc.getFrameTime()), item.faceCenter, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
                if (hitResult.getBlockPos() == item.pos && hitResult.getDirection() == item.face) {
                    shortest = item;
                }
            }
        }

        return shortest;
    }

    public static List<BlockWithFace> analyze() {
        Minecraft mc = Minecraft.getInstance();

        LinkedList<BlockWithFace> result = new LinkedList<>();

        int[][] coordinates = genOffsets(mc.player.getBlockReach());

        for (int[] coordinate : coordinates) {
            BlockPos target = Eagle.getBlockPosUnderPlayer().offset(coordinate[0], coordinate[1], coordinate[2]);
            BlockState targetState = mc.level.getBlockState(target);

            if (!targetState.isAir()) {
                for (Direction direction : List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN)) {
                    //面可见
                    if (isFaceVisible(target, direction)) {
                        Vec3 faceCenter = getFaceCenter(target, targetState.getShape(mc.level, target).bounds(), direction);
                        result.add(new BlockWithFace(target, targetState, direction, faceCenter));
                    }
                }
            }
        }

        return result;
    }

    public static int[][] genOffsets(double max) {
        List<int[]> result = new LinkedList<>();
        result.add(new int[]{0, 0, 0});

        for (int k = 1; k <= max; k++) {
            for (int y = 0; y >= -k; y--) {
                result.add(new int[]{0, y, 0});

                result.add(new int[]{-k, y, 0});
                result.add(new int[]{k, y, 0});
                result.add(new int[]{0, y, k});
                result.add(new int[]{0, y, -k});

                result.add(new int[]{k, y, k});
                result.add(new int[]{k, y, -k});
                result.add(new int[]{-k, y, k});
                result.add(new int[]{-k, y, -k});
            }
        }

        return result.toArray(new int[0][0]);
    }

    public static void findAndHoldGoodBlock() {
        Minecraft mc = Minecraft.getInstance();
        var found = findBlockHotBar();
        if (found != null) {
            mc.player.getInventory().selected = found;
        }
    }

    public static void start() {
        Minecraft mc = Minecraft.getInstance();

        if (!Eagle.getBlockStateUnderPlayer().isAir()) {
            currentWork = null;
            return;
        }
        if (!Eagle.holdingGoodBlock()) {
            findAndHoldGoodBlock();
            currentWork = null;
            return;
        }

        currentWork = shortest(analyze());
        if (currentWork != null) {
            //算转头
            var tmp = RotationUtils.aimToPoint(mc.player.getEyePosition(mc.getFrameTime()), currentWork.faceCenter);
            //转过去
            CameraManager.setRotation(tmp.x, tmp.y);
            if (snap.value) CameraManager.keep = 1;
            //右键
            try {
                startUseItem.invokeExact();
            } catch (Throwable e) {
            }
        }
    }

    public static void slotBack() {
        Minecraft mc = Minecraft.getInstance();
        if (back != null) {
            mc.player.getInventory().selected = back;
            back = null;
        }
    }

    @Override
    public void onDisable() {
        currentWork = null;
        slotBack();
        CameraManager.keep = 1;
    }

    @Override
    public void onEnable() {
        init();
        currentWork = null;
        back = Minecraft.getInstance().player.getInventory().selected;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DeathScreen || mc.screen instanceof LevelLoadingScreen || mc.screen instanceof ReceivingLevelScreen || mc.screen instanceof ProgressScreen) {
            toggle();
        }
        start();
    }

    public static class BlockWithFace {
        public BlockPos pos;
        public BlockState state;
        public Direction face;
        public Vec3 faceCenter;

        public BlockWithFace(BlockPos pos, BlockState state, Direction face, Vec3 faceCenter) {
            this.pos = pos;
            this.state = state;
            this.face = face;
            this.faceCenter = faceCenter;
        }
    }
}