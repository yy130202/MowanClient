package client.feature.impl.render;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventRender3D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.Map;

/**
 * @author XY
 */
public class ChestESP extends Module {

    public static Map<BlockPos, BlockPos> openedChests = new HashMap<>();
    public static Map<BlockPos, AABB> renderBoundingBoxes = new HashMap<>();

    public ChestESP() {
        name = "ChestESP";
        category = Category.Render;
    }

    public static Map<BlockPos, AABB> updateChests() {
        var result = new HashMap<BlockPos, AABB>();

        Minecraft mc = Minecraft.getInstance();

        int radius = mc.options.getEffectiveRenderDistance();
        int playerChunkX = mc.player.chunkPosition().x;
        int playerChunkZ = mc.player.chunkPosition().z;

        for (int x = playerChunkX - radius; x <= playerChunkX + radius; x++) {
            for (int z = playerChunkZ - radius; z <= playerChunkZ + radius; z++) {
                if (mc.level.hasChunk(x, z)) {
                    var chunk = mc.level.getChunk(x, z);
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (blockEntity instanceof ChestBlockEntity chestBE) {
                            AABB box = blockAABB(chestBE.getBlockPos());
                            result.putIfAbsent(chestBE.getBlockPos(), box);
                        }
                    }
                }
            }
        }

        return result;
    }

    public static AABB blockAABB(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        VoxelShape shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return new AABB(pos);
        return shape.bounds().move(pos);
    }

    @Override
    public void onEnable() {
        openedChests.clear();
        renderBoundingBoxes.clear();
    }

    @Override
    public void onDisable() {
        openedChests.clear();
        renderBoundingBoxes.clear();
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (event.packet instanceof ClientboundBlockEventPacket blockEventPacket) {
            if (blockEventPacket.getBlock() == Blocks.CHEST || blockEventPacket.getBlock() == Blocks.TRAPPED_CHEST) {
                if (blockEventPacket.getB0() == 1 && blockEventPacket.getB1() == 1) {
                    openedChests.putIfAbsent(blockEventPacket.getPos(), blockEventPacket.getPos());
                }
            }
        }
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.tickCount < 20) {
            openedChests.clear();
            renderBoundingBoxes.clear();
            return;
        }
        if (mc.player.tickCount % 20 == 0) {
            renderBoundingBoxes = updateChests();
        }
    }

    @Override
    public void onRender3D(EventRender3D event) {
        Minecraft mc = Minecraft.getInstance();

        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();

        for (var entry : renderBoundingBoxes.entrySet()) {
            var pos = entry.getKey();
            var aabb = entry.getValue();
            aabb = aabb.move(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            int color = openedChests.containsValue(pos) ? FastColor.ARGB32.color(32, 255, 0, 0) : FastColor.ARGB32.color(32, 0, 255, 0);
            ESP.drawAABBBox(event.poseStack, aabb, color);
        }
    }
}