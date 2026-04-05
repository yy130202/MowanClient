package client.feature.impl.misc;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventRender3D;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.render.ChestESP;
import client.feature.impl.render.ESP;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

public class NoPacketInbound extends Module {
    public static LinkedBlockingQueue<Packet<ClientGamePacketListener>> inbounds = new LinkedBlockingQueue<>();
    public static Map<Integer, AABB> rPlayers = new ConcurrentHashMap<>();
    public static Map<BlockPos, AABB> rBlocks = new ConcurrentHashMap<>();

    public NoPacketInbound() {
        name = "ColorBlindParty";
        category = Category.Misc;
    }

    @Override
    public void onEnable() {
        rPlayers.clear();
        rBlocks.clear();
    }

    @Override
    public void onRender3D(EventRender3D event) {
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (AABB aabb : rPlayers.values()) {
            ESP.drawAABBBox(event.poseStack, aabb.move(-cameraPos.x, -cameraPos.y, -cameraPos.z), FastColor.ARGB32.color(64, 0, 255, 0));
        }
        for (AABB aabb : rBlocks.values()) {
            ESP.drawAABBBox(event.poseStack, aabb.move(-cameraPos.x, -cameraPos.y, -cameraPos.z), FastColor.ARGB32.color(32, 255, 0, 0));
        }
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (event.packet instanceof ClientboundSoundPacket) return;//胜利提示音
        if (event.packet instanceof ClientboundAnimatePacket) return;//挥手动画
        if (event.packet instanceof ClientboundSetScorePacket) return;//对方真血
        if (event.packet instanceof ClientboundAddEntityPacket) return;//对方死亡掉落物
        if (event.packet instanceof ClientboundPlayerChatPacket) return;//聊天
        if (event.packet instanceof ClientboundSystemChatPacket) return;//聊天
        if (event.packet instanceof ClientboundDamageEventPacket) return;//我方受伤事件
        if (event.packet instanceof ClientboundSoundEntityPacket) return;//胜利提示音
        if (event.packet instanceof ClientboundSetTitleTextPacket) return;//胜利标题
        if (event.packet instanceof ClientboundDisguisedChatPacket) return;//聊天
        if (event.packet instanceof ClientboundHurtAnimationPacket) return;//对方受伤动画
        if (event.packet instanceof ClientboundSetEntityDataPacket) return;//我方血量
        if (event.packet instanceof ClientboundLevelParticlesPacket) return;//测试服碰撞箱粒子
        if (event.packet instanceof ClientboundRemoveEntitiesPacket) return;//敌人死亡
        if (event.packet instanceof ClientboundDisconnectPacket) {//踢出
            toggle();
            return;
        }
        if (event.packet instanceof ClientboundRespawnPacket) {//重生
            toggle();
            return;
        }
        if (event.packet instanceof ClientboundGameEventPacket packet && packet.getEvent() == ClientboundGameEventPacket.IMMEDIATE_RESPAWN) {//重生
            toggle();
            return;
        }
        if (event.packet instanceof ClientboundSectionBlocksUpdatePacket packet) {
            packet.runUpdates((pos, state) -> {
                if (state.isAir()) {
                    rBlocks.put(pos, ChestESP.blockAABB(pos));
                }
            });
        }
        if (event.packet instanceof ClientboundBlockUpdatePacket packet) {
            if (packet.getBlockState().isAir()) {
                rBlocks.put(packet.getPos(), ChestESP.blockAABB(packet.getPos()));
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (event.packet instanceof ClientboundMoveEntityPacket packet) {
            Entity packetEntity = packet.getEntity(mc.level);
            if (packetEntity != null) {
                if (packet.hasPosition()) {
                    rPlayers.put(packetEntity.getId(), Objects.requireNonNullElseGet(rPlayers.get(packetEntity.getId()), packetEntity::getBoundingBox).move(packet.getXa() / 4096d, packet.getYa() / 4096d, packet.getZa() / 4096d));
                }
            }
        }
        if (event.packet instanceof ClientboundTeleportEntityPacket packet) {
            AABB aabb = mc.level.getEntity(packet.getId()).getBoundingBox();
            var halfLengthX = (aabb.maxX - aabb.minX) / 2;
            var lengthY = aabb.maxY - aabb.minY;
            var halfLengthZ = (aabb.maxZ - aabb.minZ) / 2;
            rPlayers.put(packet.getId(), new AABB(packet.getX() - halfLengthX, packet.getY(), packet.getZ() - halfLengthZ, packet.getX() + halfLengthX, packet.getY() + lengthY, packet.getZ() + halfLengthZ));
        }
        inbounds.offer(event.packet);
        event.cancel = true;
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        while (!inbounds.isEmpty()) {
            inbounds.poll().handle(connection);
        }
    }
}