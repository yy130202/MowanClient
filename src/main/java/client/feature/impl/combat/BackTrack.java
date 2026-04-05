package client.feature.impl.combat;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventRender3D;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.render.ESP;
import client.utils.AsyncEntityFilter;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author 手淫
 * loyisa 0vl
 * thanks 张德帅
 */
public class BackTrack extends Module {
    public static AABB server;

    public static NumberValue fakeBodyInCombatRange = new NumberValue("FakeBodyInCombatRange", 5, 0, 10);
    public static NumberValue fakeBodyTooNear = new NumberValue("FakeBodyTooNear", 0, 0, 2);
    public static NumberValue fakeBodyTooNearIgnoreDiff = new NumberValue("FakeBodyTooNearIgnoreDiff", 1, 0, 2);
    public static NumberValue realBodyTooFar = new NumberValue("RealBodyTooFar", 10, 0, 10);

    public static BoolValue stopOnFlag = new BoolValue("StopOnFlag", true);

    public static LinkedBlockingQueue<Packet<ClientGamePacketListener>> receives = new LinkedBlockingQueue<>();

    public BackTrack() {
        name = "BackTrack";
        category = Category.Combat;
        addValues(fakeBodyInCombatRange, fakeBodyTooNear, fakeBodyTooNearIgnoreDiff, realBodyTooFar, stopOnFlag);
    }

    public static int getColor() {
        Entity currentTarget = AsyncEntityFilter.combatPick;
        if (currentTarget instanceof LivingEntity entity) {
            if (entity.hurtTime > 0) {
                return FastColor.ARGB32.color(128, 255, 0, 0);
            }
        }
        return FastColor.ARGB32.color(128, 0, 255, 0);
    }

    public static boolean canWork() {
        Minecraft mc = Minecraft.getInstance();
        Entity currentTarget = AsyncEntityFilter.combatPick;
        if (currentTarget != null) {
            Vec3 meCenter = mc.player.getBoundingBox().getCenter();
            double toFakeBody = meCenter.distanceTo(currentTarget.getBoundingBox().getCenter());
            boolean fakeBodyInRange = toFakeBody < fakeBodyInCombatRange.value;
            if (server == null) {
                return mc.player.swinging && fakeBodyInRange;
            } else {
                double toRealBody = meCenter.distanceTo(server.getCenter());
                boolean fakeBodyNearerThanRealBody = toFakeBody < toRealBody || Math.max(toFakeBody, toRealBody) - Math.min(toFakeBody, toRealBody) < fakeBodyTooNearIgnoreDiff.value;
                boolean fakeBodySuperNear = toFakeBody < fakeBodyTooNear.value;
                boolean realBodySuperFar = toRealBody > realBodyTooFar.value;
                return mc.player.swinging && fakeBodyInRange && fakeBodyNearerThanRealBody && !fakeBodySuperNear && !realBodySuperFar;
            }
        }
        return false;
    }

    public static void flushAll() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        while (!receives.isEmpty()) {
            receives.poll().handle(connection);
        }
        server = null;
    }

    public static void checkWhileFlushing() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        while (!receives.isEmpty()) {
            receives.poll().handle(connection);
            if (canWork()) return;
        }
        server = null;
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mc.player == null) return;

        if (canWork()) {
            Entity currentTarget = AsyncEntityFilter.combatPick;

            if (event.packet instanceof ClientboundMoveEntityPacket packet) {
                if (packet.getEntity(mc.level) == currentTarget) {
                    if (packet.hasPosition()) {
                        server = Objects.requireNonNullElseGet(server, currentTarget::getBoundingBox).move(packet.getXa() / 4096d, packet.getYa() / 4096d, packet.getZa() / 4096d);
                    }
                }
            }
            if (event.packet instanceof ClientboundTeleportEntityPacket packet) {
                if (packet.getId() == currentTarget.getId()) {
                    AABB aabb = currentTarget.getBoundingBox();
                    var halfLengthX = (aabb.maxX - aabb.minX) / 2;
                    var lengthY = aabb.maxY - aabb.minY;
                    var halfLengthZ = (aabb.maxZ - aabb.minZ) / 2;
                    //注意!!!Y不是center!!!
                    server = new AABB(packet.getX() - halfLengthX, packet.getY(), packet.getZ() - halfLengthZ, packet.getX() + halfLengthX, packet.getY() + lengthY, packet.getZ() + halfLengthZ);
                }
            }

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
            if (event.packet instanceof ClientboundPlayerPositionPacket) {//回弹
                if (stopOnFlag.value) {
                    receives.offer(event.packet);
                    event.cancel = true;
                    toggle();
                    return;
                }
            }
            if (event.packet instanceof ClientboundRemoveEntitiesPacket packet) {//敌人死亡
                for (Integer entityId : packet.getEntityIds()) {
                    if (entityId == currentTarget.getId()) {
                        receives.offer(event.packet);
                        event.cancel = true;
                        toggle();
                        return;
                    }
                }
            }
            if (event.packet instanceof ClientboundDisconnectPacket) {//踢出
                receives.offer(event.packet);
                event.cancel = true;
                toggle();
                return;
            }
            if (event.packet instanceof ClientboundRespawnPacket) {//重生
                receives.offer(event.packet);
                event.cancel = true;
                toggle();
                return;
            }
            if (event.packet instanceof ClientboundGameEventPacket packet && packet.getEvent() == ClientboundGameEventPacket.IMMEDIATE_RESPAWN) {//重生
                receives.offer(event.packet);
                event.cancel = true;
                toggle();
                return;
            }
            receives.offer(event.packet);
            event.cancel = true;
        } else {
            receives.offer(event.packet);
            event.cancel = true;
            mc.execute(() -> checkWhileFlushing());
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> flushAll());
    }

    @Override
    public void onRender3D(EventRender3D event) {
        if (server == null) return;
        ESP.renderAABB(event.poseStack, server, getColor());
    }
}