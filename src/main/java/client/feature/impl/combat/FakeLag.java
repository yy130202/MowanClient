package client.feature.impl.combat;

import client.event.impl.*;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CombatManager;
import client.feature.impl.render.ESP;
import client.utils.AsyncEntityFilter;
import client.utils.BlinkingPlayer;
import client.value.impl.NumberValue;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.status.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

public class FakeLag extends Module {

    public static final Set<Class<?>> whitelist = new HashSet<>() {{
        add(ClientIntentionPacket.class);
        add(ServerboundStatusRequestPacket.class);
        add(ServerboundPingRequestPacket.class);
        add(ServerboundHelloPacket.class);
        add(ServerboundKeyPacket.class);
    }};

    private final Queue<Packet<?>> packets = new ConcurrentLinkedQueue<>();
    
    public NumberValue maxTicks = new NumberValue("MaxTicks", 10.0F, 10.0F, 20.0F);
    public NumberValue releaseSpeed = new NumberValue("ReleaseSpeed", 10.0F, 1.0F, 20.0F);

    private boolean disabling = false;
    private RemotePlayer fakePlayer;
    private int releasedTicks = 0;
    private int ticksExisted = 0;
    private int attackCooldown = 0;
    
    private boolean blinking = false; 

    public FakeLag() {
        name = "FakeLag";
        category = Category.Combat;
        addValues(maxTicks, releaseSpeed);
    }

    private long getBlinkTicks() {
        return this.packets.stream().filter(packet -> packet instanceof ServerboundMovePlayerPacket).count();
    }

    private void handleMove(ServerboundMovePlayerPacket packet) {
        if (this.fakePlayer != null) {
            this.fakePlayer.lerpTo(
                    packet.getX(this.fakePlayer.getX()),
                    packet.getY(this.fakePlayer.getY()),
                    packet.getZ(this.fakePlayer.getZ()),
                    packet.getYRot(this.fakePlayer.getYRot()),
                    packet.getXRot(this.fakePlayer.getXRot()),
                    3,
                    true 
            );
            if (packet.hasRotation()) {
                this.fakePlayer.setYRot(packet.getYRot(this.fakePlayer.getYRot()));
                this.fakePlayer.setYHeadRot(packet.getYRot(this.fakePlayer.getYRot()));
                this.fakePlayer.setXRot(packet.getXRot(this.fakePlayer.getXRot()));
            }
        }
    }

    private void releaseTick() {
        Minecraft mc = Minecraft.getInstance();
        while (!this.packets.isEmpty()) {
            Packet<?> poll = this.packets.poll();
            if (mc.getConnection() != null) mc.getConnection().getConnection().send(poll);
            
            if (poll instanceof ServerboundMovePlayerPacket m) {
                this.releasedTicks++;
                this.handleMove(m);
                break;
            }
        }
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        this.packets.clear();
        this.disabling = false;
        this.releasedTicks = 0;
        this.ticksExisted = 0;
        this.attackCooldown = 0;
        if (mc.player != null) {
            this.fakePlayer = new BlinkingPlayer(mc.player);
            this.fakePlayer.setSprinting(mc.player.isSprinting());
            mc.level.addPlayer(-1338, this.fakePlayer);
            this.fakePlayer.setInvisible(true);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (this.fakePlayer != null) {
            mc.level.removeEntity(this.fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
            this.fakePlayer = null;
        }
        this.releaseAllPackets();
    }

    private void releaseAllPackets() {
        Minecraft mc = Minecraft.getInstance();
        while (!this.packets.isEmpty()) {
            Packet<?> packet = this.packets.poll();
            if (mc.getConnection() != null) mc.getConnection().getConnection().send(packet);
        }
    }
    
    private int shouldReleaseForAuraTarget() {
        Module aura = client.feature.ModuleManager.getModule(KillAura.class);
        if (aura == null || !aura.enable) {
            return 0;
        }

        Entity auraTarget = AsyncEntityFilter.combatPick;
        if (auraTarget == null) {
            return 0;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player.distanceTo(auraTarget) > 3.0) {
            return 0;
        }

        if (this.fakePlayer == null) {
            return 0;
        }

        double distance = this.fakePlayer.distanceTo(auraTarget);

        if (distance > 6.0) {
            return 1;
        }

        if (this.attackCooldown <= 0) {
            return 2;
        }

        return 0;
    }

    private boolean isAuraAttacking() {
        Module aura = client.feature.ModuleManager.getModule(KillAura.class);
        if (aura == null || !aura.enable) {
            return false;
        }

        Entity auraTarget = AsyncEntityFilter.combatPick;
        if (auraTarget == null) {
            return false;
        }

        if (this.fakePlayer == null) {
            return false;
        }

        double distance = this.fakePlayer.distanceTo(auraTarget);

        return distance <= 3.0;
    }

    @Override
    public void onRender3D(EventRender3D event) {
        renderFakePlayerBox(event);
    }
    
    private void renderFakePlayerBox(EventRender3D event) {
        if (this.fakePlayer == null) return;

        Minecraft mc = Minecraft.getInstance();
        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        PoseStack poseStack = event.poseStack;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionShader);

        RenderSystem.setShaderColor(0.8f, 0.6f, 1.0f, 0.25f);

        poseStack.pushPose();
        Vec3 fakePlayerPos = this.fakePlayer.position();
        double renderX = fakePlayerPos.x() - cameraPos.x();
        double renderY = fakePlayerPos.y() - cameraPos.y();
        double renderZ = fakePlayerPos.z() - cameraPos.z();
        poseStack.translate(renderX, renderY, renderZ);

        AABB fakePlayerBox = new AABB(-0.3, 0, -0.3, 0.3, 1.8, 0.3);
        
        int color = FastColor.ARGB32.color((int)(0.25f * 255), (int)(0.8f * 255), (int)(0.6f * 255), (int)(1.0f * 255));
        ESP.drawAABBBox(poseStack, fakePlayerBox, color);

        poseStack.popPose();

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {

            this.ticksExisted++;

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            if (this.isAuraAttacking()) {
                this.attackCooldown = 10;
            }
            this.releasedTicks = 0;

            int releaseReason = this.shouldReleaseForAuraTarget();
            if (releaseReason > 0) {
                while ((float)this.releasedTicks < this.releaseSpeed.value
                        && !this.packets.isEmpty()) {
                    this.releaseTick();
                }
            }

            while ((float)this.releasedTicks < this.releaseSpeed.value
                    && (float)this.getBlinkTicks() >= this.maxTicks.value
                    && !this.packets.isEmpty()) {
                this.releaseTick();
            }

            if (this.disabling) {
                while ((float)this.releasedTicks < this.releaseSpeed.value && !this.packets.isEmpty()) {
                    this.releaseTick();
                }
            }
        }
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        Minecraft mc = Minecraft.getInstance();
        
        if (mc.player != null && !event.cancel) {
            if (whitelist.contains(event.packet.getClass())) {
                return;
            }

            event.cancel = true;
            this.packets.offer(event.packet);
        }
    }
    
    @Override
    public void onPacketReceive(EventPacketReceive event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            if (event.packet instanceof ClientboundPlayerPositionPacket || mc.player.isDeadOrDying()) {
                 if (this.enable) {
                     this.toggle();
                 }
            }
        }
    }
}
