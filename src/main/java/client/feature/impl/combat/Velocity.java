package client.feature.impl.combat;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.LinkedBlockingQueue;

public class Velocity extends Module {

    private static final Minecraft mc = Minecraft.getInstance();

    public final ModeValue Mode = new ModeValue("Mode", "JumpReset", java.util.List.of("JumpReset", "NoXZ", "Delay", "Full"));
    public final BoolValue Debug = new BoolValue("Debug", false);
    public final BoolValue AutoRestart = new BoolValue("AutoRestart", true);

    private PacketHandler packetHandler;
    private boolean injected = false;
    private static final LinkedBlockingQueue<Packet<?>> delayedInbound = new LinkedBlockingQueue<>();
    private static final LinkedBlockingQueue<Packet<?>> delayedPingInbound = new LinkedBlockingQueue<>();

    private static final LinkedBlockingQueue<Packet<?>> delayedKnockbackPackets = new LinkedBlockingQueue<>();
    private static final LinkedBlockingQueue<Packet<?>> delayedPingPackets = new LinkedBlockingQueue<>();

    private static boolean holdActive = false;
    private static boolean receiveDamage = false;
    private static int attackQueue = 0;
    private static boolean hasSprintedOnce = false;
    private static int sprintPulseTicks = 0;

    private static net.minecraft.world.level.Level lastLevel = null;
    private boolean pendingRestart = false;

    public Velocity() {
        name = "Velocity";
        category = Category.Combat;
        addValues(Mode, Debug, AutoRestart);
    }

    @Override
    public void onEnable() {
        resetNoxzState();
        resetDelayState();
        lastLevel = mc.level;
        injectPacketHandler();
        pendingRestart = false;
    }

    @Override
    public void onDisable() {
        flushAllDelayedInbound();
        flushDelayedPackets();
        resetNoxzState();
        resetDelayState();
        removePacketHandler();
        lastLevel = null;
    }

    @Override
    public void onTick(EventTick event) {
        if (!enable) return;
        if (mc.player == null) return;

        if (pendingRestart) {
            pendingRestart = false;
            return;
        }

        if (mc.level != lastLevel) {
            if (Debug.value && mc.player != null) {
                mc.player.sendSystemMessage(
                        Component.literal("§c[Velocity] 检测到世界切换，释放所有延迟包")
                );
            }
            flushAllDelayedInbound();
            flushDelayedPackets();
            resetNoxzState();
            resetDelayState();
            lastLevel = mc.level;
            removePacketHandler();
            injectPacketHandler();

            if (AutoRestart.value) {
                disable();
                enable();
                pendingRestart = true;
            }
            return;
        }

        String mode = Mode.value;

        if (mode.equals("JumpReset")) {
            handleJumpReset();
        }
        else if (mode.equals("NoXZ")) {
            handleNoxzTick();
        }
        else if (mode.equals("Delay")) {
            handleDelayTick();
        }
        else if (mode.equals("Full")) {
            handleFullTick();
        }
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (!enable) return;
        net.minecraft.network.protocol.Packet<?> packet = event.packet;
        String mode = Mode.value;

        if (mode.equals("Delay") || mode.equals("Full")) {
            if (packet instanceof ClientboundPingPacket) {
                delayedPingPackets.offer(packet);
                if (Debug.value && mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("§e[" + mode + "] 拦截Ping包 (总计: " + delayedPingPackets.size() + ")")
                    );
                }
                event.cancel = true;
                return;
            }
            if (packet instanceof ClientboundSetEntityMotionPacket p) {
                if (mc.player != null && p.getId() == mc.player.getId()) {
                    delayedKnockbackPackets.offer(packet);
                    if (Debug.value) {
                        mc.player.sendSystemMessage(
                                Component.literal("§e[" + mode + "] 拦截击退包 (总计: " + delayedKnockbackPackets.size() + ")")
                        );
                    }
                    event.cancel = true;
                    return;
                }
            }
            if (packet instanceof ClientboundExplodePacket) {
                delayedKnockbackPackets.offer(packet);
                if (Debug.value && mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("§e[" + mode + "] 拦截爆炸包 (总计: " + delayedKnockbackPackets.size() + ")")
                    );
                }
                event.cancel = true;
                return;
            }
        }

        else if (mode.equals("NoXZ")) {
            if (packet instanceof ClientboundSetEntityMotionPacket p) {
                if (mc.player != null && p.getId() == mc.player.getId()) {
                    if (!holdActive) {
                        var ds = mc.player.getLastDamageSource();
                        if (ds != null && ds.getEntity() instanceof LivingEntity && !mc.player.isSprinting()) {
                            holdActive = true;
                            hasSprintedOnce = false;
                        }
                    }
                    if (holdActive) {
                        delayedInbound.offer(packet);
                        event.cancel = true;
                        return;
                    } else {
                        if (mc.player.isSprinting() && receiveDamage) {
                            receiveDamage = false;
                            attackQueue = 3;
                        }
                    }
                }
            }

            if (packet instanceof ClientboundExplodePacket) {
                if (!holdActive && mc.player != null) {
                    var ds = mc.player.getLastDamageSource();
                    if (ds != null && ds.getEntity() instanceof LivingEntity && !mc.player.isSprinting()) {
                        holdActive = true;
                        hasSprintedOnce = false;
                    }
                }
                if (holdActive) {
                    delayedInbound.offer(packet);
                    event.cancel = true;
                    return;
                }
            }

            if (packet instanceof ClientboundPingPacket) {
                if (holdActive) {
                    delayedPingInbound.offer(packet);
                    event.cancel = true;
                    return;
                }
            }
        }
    }

    private void handleJumpReset() {
        if (mc.player.hurtTime == 10) {
            if (mc.player.isInFluidType()) return;

            if (mc.player.onGround()) {
                mc.player.jumpFromGround();

                if (Debug.value && mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("Jump")
                    );
                }
            }
        }
    }

    private void handleDelayTick() {
        if (!enable) return;
        if (!injected) injectPacketHandler();
        if (mc.level == null || mc.player == null) return;

        if (hasAttackedPlayer()) {
            int totalPackets = delayedKnockbackPackets.size() + delayedPingPackets.size();
            if (totalPackets > 0) {
                flushDelayedPackets();

                if (Debug.value && mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("§a[Delay] 释放了 " + totalPackets + " 个延迟包")
                    );
                }
            }
        }
    }

    private void handleFullTick() {
        if (!enable) return;
        if (!injected) injectPacketHandler();
        if (mc.level == null || mc.player == null) return;
        if (Debug.value && mc.player != null) {
            int totalPackets = delayedKnockbackPackets.size() + delayedPingPackets.size();
            if (totalPackets > 0 && totalPackets % 20 == 0) {
                mc.player.sendSystemMessage(
                        Component.literal("§e[Full] 当前延迟包数量: " + totalPackets)
                );
            }
        }
    }

    private boolean hasAttackedPlayer() {
        if (mc.player == null) return false;

        if (mc.player.attackAnim > 0 && mc.player.attackAnim < 0.5f) {
            for (var entity : mc.level.entitiesForRendering()) {
                if (entity instanceof Player && entity != mc.player) {
                    float distance = mc.player.distanceTo(entity);
                    if (distance <= 4.0f && mc.player.hasLineOfSight(entity)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void flushDelayedPackets() {
        var listener = mc.getConnection();
        if (listener == null) return;

        try {
            while (!delayedKnockbackPackets.isEmpty()) {
                @SuppressWarnings("unchecked")
                var p = (net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener>) delayedKnockbackPackets.poll();
                if (p != null) {
                    try {
                        p.handle(listener);
                    } catch (Exception e) {
                        if (Debug.value) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            while (!delayedPingPackets.isEmpty()) {
                @SuppressWarnings("unchecked")
                var p = (net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener>) delayedPingPackets.poll();
                if (p != null) {
                    try {
                        p.handle(listener);
                    } catch (Exception e) {
                        if (Debug.value) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        } catch (Exception e) {
            if (Debug.value) {
                e.printStackTrace();
            }
        }
    }

    private void resetDelayState() {
        delayedKnockbackPackets.clear();
        delayedPingPackets.clear();
    }

    private void injectPacketHandler() {
        if (mc.getConnection() != null && !injected) {
            try {
                var channel = mc.getConnection().getConnection().channel();
                if (channel.pipeline().get("velocity_noxz_handler") == null) {
                    packetHandler = new PacketHandler();
                    channel.pipeline().addBefore("packet_handler", "velocity_noxz_handler", packetHandler);
                    injected = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void removePacketHandler() {
        if (mc.getConnection() != null && injected) {
            try {
                var channel = mc.getConnection().getConnection().channel();
                if (channel.pipeline().get("velocity_noxz_handler") != null) {
                    channel.pipeline().remove("velocity_noxz_handler");
                }
            } catch (Exception ignored) {
            }
            injected = false;
            packetHandler = null;
        }
    }

    private void resetNoxzState() {
        holdActive = false;
        receiveDamage = false;
        attackQueue = 0;
        delayedInbound.clear();
        delayedPingInbound.clear();
        hasSprintedOnce = false;
    }

    private void flushDelayedPingInbound() {
        var listener = mc.getConnection();
        if (listener == null) return;
        try {
            while (!delayedPingInbound.isEmpty()) {
                @SuppressWarnings("unchecked")
                var p = (net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener>) delayedPingInbound.poll();
                if (p != null) {
                    try {
                        p.handle(listener);
                    } catch (Exception e) {
                        if (Debug.value) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void flushAllDelayedInbound() {
        var listener = mc.getConnection();
        if (listener == null) return;
        try {
            while (!delayedInbound.isEmpty()) {
                @SuppressWarnings("unchecked")
                var p = (net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener>) delayedInbound.poll();
                if (p != null) {
                    try {
                        p.handle(listener);
                    } catch (Exception e) {
                        if (Debug.value) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        flushDelayedPingInbound();
    }

    private void handleNoxzTick() {
        if (!enable) return;
        if (!injected) injectPacketHandler();
        if (mc.level == null) return;

        if (sprintPulseTicks > 0 && mc.player != null) {
            sprintPulseTicks--;
            if (sprintPulseTicks == 0) {
                mc.options.keyUp.setDown(false);
                mc.player.setSprinting(false);
            }
        }

        Entity target = null;
        double minDist = 4.0;
        for (var e : mc.level.entitiesForRendering()) {
            if (e instanceof LivingEntity && e != mc.player) {
                float dist = mc.player.distanceTo(e);
                if (dist <= 3.0f && mc.player.hasLineOfSight(e)) {
                    if (dist < minDist) {
                        minDist = dist;
                        target = e;
                    }
                }
            }
        }

        if (holdActive && mc.player.isSprinting()) {
            flushAllDelayedInbound();
            holdActive = false;
            if (receiveDamage) {
                receiveDamage = false;
                attackQueue = 3;
            }
        }

        if (holdActive && target != null && !hasSprintedOnce) {
            mc.options.keyUp.setDown(true);
            mc.player.setSprinting(true);
            hasSprintedOnce = true;
            sprintPulseTicks = 1;
        }

        if (attackQueue > 0 && target != null) {
            while (attackQueue > 0) {
                float[] rot = getRotationTo(target);
                sendRotationPacket(rot[0], rot[1]);
                mc.getConnection().send(ServerboundInteractPacket.createAttackPacket(target, false));
                mc.player.setDeltaMovement(mc.player.getDeltaMovement().multiply(0.6, 1, 0.6));
                mc.player.setSprinting(false);
                mc.player.swing(InteractionHand.MAIN_HAND);
                attackQueue--;
            }
        }
    }

    private float[] getRotationTo(Entity entity) {
        var player = mc.player;
        if (player == null) return new float[]{player.getYRot(), player.getXRot()};
        var playerEye = player.getEyePosition();
        var targetPos = entity.getBoundingBox().getCenter();
        double dx = targetPos.x - playerEye.x;
        double dy = targetPos.y - playerEye.y;
        double dz = targetPos.z - playerEye.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, distXZ)));
        yaw = wrapDegrees(yaw);
        pitch = Math.max(-90.0f, Math.min(90.0f, pitch));
        return new float[]{yaw, pitch};
    }

    private float wrapDegrees(float degrees) {
        degrees = degrees % 360.0f;
        if (degrees >= 180.0f) {
            degrees -= 360.0f;
        }
        if (degrees < -180.0f) {
            degrees += 360.0f;
        }
        return degrees;
    }

    private void sendRotationPacket(float yaw, float pitch) {
        var player = mc.player;
        if (player == null || mc.getConnection() == null) return;
        mc.getConnection().send(new ServerboundMovePlayerPacket.PosRot(
                player.getX(),
                player.getY(),
                player.getZ(),
                yaw,
                pitch,
                player.onGround()
        ));
    }

    private class PacketHandler extends io.netty.channel.ChannelDuplexHandler {
        @Override
        public void channelRead(io.netty.channel.ChannelHandlerContext ctx, Object msg) throws Exception {
            super.channelRead(ctx, msg);
        }
    }
}
