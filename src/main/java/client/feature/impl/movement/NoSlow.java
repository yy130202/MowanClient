package client.feature.impl.movement;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventPacketSend;
import client.event.impl.EventSlowdown;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.BowItem;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.StreamSupport;

public class NoSlow extends Module {
    private final LinkedBlockingQueue<Packet<?>> movementQueue = new LinkedBlockingQueue<>();
    public NumberValue blinkSlowdownTicks = new NumberValue("BlinkSlowdownTicks", 12.0f, 0.0f, 20.0f);
    public BoolValue postBlinkDelay = new BoolValue("PostBlinkDelay", false);
    private int blinkSlowdownCounter = 0;
    private boolean blinkActive = false;
    private boolean usingActive = false;
    private int postDelayTicks = 0;
    private int maxUseDuration = 0;
    private int useTimer = 0;

    public NoSlow() {
        name = "NoSlow";
        category = Category.Movement;
        addValues(blinkSlowdownTicks, postBlinkDelay);
    }

    @Override
    public void onSlowdown(EventSlowdown event) {
        Minecraft mc = Minecraft.getInstance();
        boolean usingNow = mc.player != null && mc.player.getUseItemRemainingTicks() > 0;
        if (usingNow && mc.player.getUseItem() != null && mc.player.getUseItem().getItem() instanceof BowItem) {
            return;
        }
        if (usingNow && !usingActive) {
            usingActive = true;
            blinkSlowdownCounter = blinkSlowdownTicks.value.intValue();
            blinkActive = false;
            postDelayTicks = 0;
            movementQueue.clear();

            useTimer = 0;
            if (mc.player.getUseItem() != null) {
                maxUseDuration = mc.player.getUseItem().getUseDuration();
            } else {
                maxUseDuration = 32;
            }
        }
        if (usingNow) {
            if (blinkSlowdownCounter > 0) {
                blinkSlowdownCounter--;
            } else {
                blinkActive = true;
                if (mc.options.keyUse.isDown()) {
                    mc.options.keyUse.setDown(false);
                }
            }
        }
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();

        if (usingActive) {
            useTimer++;
        }

        if (blinkActive && useTimer >= maxUseDuration) {
            if (postBlinkDelay.value && postDelayTicks < 1) {
                postDelayTicks++;
                return;
            }
            blinkActive = false;
            releasePackets();
            usingActive = false;
            return;
        }

        if (blinkActive) {
            while (StreamSupport.stream(mc.level.entitiesForRendering().spliterator(), false).anyMatch(entity -> entity instanceof PrimedTnt && mc.player.distanceTo(entity) < 10) && !movementQueue.isEmpty()) {
                release1Tick();
            }

            while (!movementQueue.isEmpty()) {
                long movementCount = movementQueue.stream().filter(p -> p instanceof ServerboundMovePlayerPacket).count();
                if (movementCount < 100) {
                    break;
                }
                release1Tick();
            }
        }
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (event.packet instanceof ClientboundPlayerPositionPacket) {
            releasePackets();
        }
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        if (!blinkActive) return;
        Packet<?> packet = event.packet;

        if (packet instanceof ServerboundUseItemOnPacket || packet instanceof ServerboundUseItemPacket) {
            return;
        }

        if (packet instanceof ServerboundChatPacket) {
            return;
        }

        event.cancel = true;
        movementQueue.offer(packet);
    }

    private void releasePackets() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) {
            movementQueue.clear();
            return;
        }
        try {
            while (!movementQueue.isEmpty()) {
                Packet<?> packet = movementQueue.poll();
                if (packet != null) {
                    mc.getConnection().getConnection().send(packet);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void release1Tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) {
            movementQueue.clear();
            return;
        }
        try {
            while (!movementQueue.isEmpty()) {
                Packet<?> packet = movementQueue.poll();
                if (packet != null) {
                    mc.getConnection().getConnection().send(packet);
                }
                if (packet instanceof ServerboundMovePlayerPacket) {
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }
}
