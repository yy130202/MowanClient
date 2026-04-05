package client.feature.impl.render;

import client.event.impl.EventKey;
import client.event.impl.EventPacketReceive;
import client.event.impl.EventPacketSend;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;

public class FreeCam extends Module {

    public static ModeValue mode = new ModeValue("Mode", "Interact", Arrays.asList("Ghost", "Interact"));
    public static NumberValue speed = new NumberValue("Speed", 1.0f, 0.1f, 3.0f);

    private final Minecraft mc = Minecraft.getInstance();
    private RemotePlayer dummyPlayer;
    private GameType originalGameType;
    private int specPlayerIndex = 0;
    
    // For rotation interaction
    private float lastSentYaw;
    private float lastSentPitch;

    public FreeCam() {
        name = "FreeCam";
        category = Category.Render;
        addValues(mode, speed);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;

        originalGameType = mc.gameMode.getPlayerMode();

        if (mode.value.equals("Ghost")) {
            // LocalPlayer doesn't have setGameMode in mappings, use interaction manager or just rely on local mode
            // or maybe it's accessible differently?
            // Actually, we can just rely on mc.gameMode.setLocalMode for client side visual
            mc.gameMode.setLocalMode(GameType.SPECTATOR);
        } else {
            // Interact mode
            // Spawn dummy
            spawnDummy();
        }
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;

        if (dummyPlayer != null) {
            mc.player.setPos(dummyPlayer.position());
            mc.player.setYRot(dummyPlayer.getYRot());
            mc.player.setXRot(dummyPlayer.getXRot());
            mc.player.setYHeadRot(dummyPlayer.getYHeadRot());
            
            mc.level.removeEntity(dummyPlayer.getId(), Entity.RemovalReason.DISCARDED);
            dummyPlayer = null;
        }

        if (originalGameType != null) {
            mc.gameMode.setLocalMode(originalGameType);
        }
        
        mc.player.setDeltaMovement(Vec3.ZERO);
        mc.player.getAbilities().flying = false;
        mc.player.getAbilities().mayfly = false; // Reset if needed, but original might have had it
        // We should restore original abilities if possible, but for now safe default
    }

    @Override
    public void onTick(EventTick event) {
        if (mc.player == null) return;

        if (mode.value.equals("Interact") && dummyPlayer != null) {
            updateDummyInventory();
            updateDummyAction();
            
            // Allow flying
            mc.player.getAbilities().flying = true;
            mc.player.getAbilities().mayfly = true;
        }

        handleMovement();
    }

    private void handleMovement() {
        // Move camera (mc.player)
        double s = speed.value.doubleValue() + 0.052;
        
        moveEntityStrafe(s, mc.player);
        
        Vec3 delta = mc.player.getDeltaMovement();
        double y = 0;
        
        if (mc.options.keyJump.isDown()) y = speed.value.doubleValue();
        if (mc.options.keyShift.isDown()) y = -speed.value.doubleValue();
        
        mc.player.setDeltaMovement(delta.x, y, delta.z);
        
        if (!isInputActive()) {
            mc.player.setDeltaMovement(0, 0, 0);
        }
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        if (mc.player == null) return;
        Packet<?> packet = event.packet;

        if (packet instanceof ServerboundMovePlayerPacket) {
            // Cancel movement packets to stay in place server-side
            event.cancel = true;
            
            // In Interact mode, we might want to send rotations if looking at something?
            // The reference implementation sends Interact rotations but cancels position updates.
            // For now, simple FreeCam usually cancels all player updates.
        }
        if (packet instanceof ServerboundPlayerInputPacket) {
            event.cancel = true;
        }
    }
    
    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (mc.player == null) return;
        Packet<?> packet = event.packet;
        
        if (packet instanceof ClientboundPlayerPositionPacket) {
            // Cancel server setbacks while in freecam to avoid glitching
            // Or handle them by updating dummy?
            // Reference: event.setCancelled(true);
            event.cancel = true;
        }
    }

    @Override
    public void onKey(EventKey event) {
        if (event.action != 1) return; // Press only

        if (event.key == GLFW.GLFW_KEY_LEFT || event.key == GLFW.GLFW_KEY_RIGHT) {
            ArrayList<Player> players = new ArrayList<>();
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Player p && p != mc.player && p != dummyPlayer) {
                    players.add(p);
                }
            }
            players.sort(Comparator.comparing(p -> p.getDisplayName().getString()));

            if (players.isEmpty()) return;

            if (event.key == GLFW.GLFW_KEY_LEFT) {
                specPlayerIndex++;
                if (specPlayerIndex >= players.size()) specPlayerIndex = 0;
            } else {
                specPlayerIndex--;
                if (specPlayerIndex < 0) specPlayerIndex = players.size() - 1;
            }

            Player target = players.get(specPlayerIndex);
            mc.player.setPos(target.position());
            mc.player.setYRot(target.getYRot());
            mc.player.setXRot(target.getXRot());
            mc.player.setYHeadRot(target.getYHeadRot());
        }
    }

    private void spawnDummy() {
        dummyPlayer = new RemotePlayer(mc.level, mc.player.getGameProfile());
        dummyPlayer.setPos(mc.player.position());
        dummyPlayer.setYRot(mc.player.getYRot());
        dummyPlayer.setXRot(mc.player.getXRot());
        dummyPlayer.setYHeadRot(mc.player.getYHeadRot());
        dummyPlayer.getInventory().replaceWith(mc.player.getInventory());
        dummyPlayer.setPose(mc.player.getPose());
        
        try {
             java.lang.reflect.Method method = net.minecraft.client.multiplayer.ClientLevel.class.getDeclaredMethod("addEntity", int.class, Entity.class);
             method.setAccessible(true);
             method.invoke(mc.level, dummyPlayer.getId(), dummyPlayer);
        } catch (Exception e) {
             e.printStackTrace();
        }
    }

    private void updateDummyInventory() {
        // Sync inventory for visuals
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            dummyPlayer.setItemSlot(slot, mc.player.getItemBySlot(slot));
        }
    }
    
    private void updateDummyAction() {
        dummyPlayer.swinging = mc.player.swinging;
        dummyPlayer.swingingArm = mc.player.swingingArm;
        // visual only
    }

    private void moveEntityStrafe(double speed, Entity entity) {
        float yaw = entity.getYRot();
        double forward = 0;
        double strafe = 0;
        
        if (mc.options.keyUp.isDown()) forward++;
        if (mc.options.keyDown.isDown()) forward--;
        if (mc.options.keyLeft.isDown()) strafe++;
        if (mc.options.keyRight.isDown()) strafe--;
        
        if (forward == 0 && strafe == 0) {
            entity.setDeltaMovement(0, entity.getDeltaMovement().y, 0);
            return;
        }
        
        if (forward != 0) {
            if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
            else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
            strafe = 0;
            if (forward > 0) forward = 1;
            else if (forward < 0) forward = -1;
        }
        
        double rad = Math.toRadians(yaw + 90);
        double x = forward * speed * Math.cos(rad) + strafe * speed * Math.sin(rad);
        double z = forward * speed * Math.sin(rad) - strafe * speed * Math.cos(rad);
        
        entity.setDeltaMovement(x, entity.getDeltaMovement().y, z);
    }
    
    private boolean isInputActive() {
        return mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || 
               mc.options.keyLeft.isDown() || mc.options.keyRight.isDown() || 
               mc.options.keyJump.isDown() || mc.options.keyShift.isDown();
    }
}
