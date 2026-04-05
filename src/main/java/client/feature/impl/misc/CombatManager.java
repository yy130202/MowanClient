package client.feature.impl.misc;

import client.event.impl.EventAfterAttack;
import client.event.impl.EventRender2D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.hud.InternalNameTags;
import client.utils.AsyncEntityFilter;
import client.utils.RotationUtils;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

import java.awt.*;

public class CombatManager extends Module {
    public static Entity last;
    public static Entity aimed;
    public static NumberValue fov = new NumberValue("FOV", 360, 1, 360);
    public static BoolValue targetHUD = new BoolValue("TargetHUD", true);

    public CombatManager() {
        name = "CombatManager";
        category = Category.Misc;
        addValues(fov, targetHUD);
        toggle();
    }

    @Override
    public void onRender2D(EventRender2D event) {//豆包
        Minecraft mc = Minecraft.getInstance();
        if (!targetHUD.value) return;
        if (AsyncEntityFilter.combatPick instanceof LivingEntity target) {
        } else return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int basicX = screenWidth / 2;
        int basicY = screenHeight / 2 - 16;

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        ResourceLocation skinLocation = mc.getEntityRenderDispatcher().getRenderer(target).getTextureLocation(target);
        RenderSystem.setShaderTexture(0, skinLocation);

        PoseStack poseStack = event.guiGraphics.pose();
        poseStack.pushPose();

        poseStack.scale(2, 2, 1);
        event.guiGraphics.blit(skinLocation, basicX / 2, basicY / 2, 8, 8, 8, 8, 64, 64);

        poseStack.popPose();

        String name = ChatFormatting.stripFormatting(target.getName().getString());
        event.guiGraphics.drawString(mc.font, name, basicX + 16, basicY, Color.white.getRGB());
        String health = "%.1f/%.1f".formatted(target.getHealth(), target.getMaxHealth());
        event.guiGraphics.drawString(mc.font, health, basicX + 16, basicY + 8, InternalNameTags.getColor(target));
    }

    @Override
    public void onAfterAttack(EventAfterAttack event) {
        last = event.entity;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (last != null) {
            if (RotationUtils.distanceToEntityAABBNearest(mc.player, last) > mc.player.getBlockReach()) {
                last = null;
            }
        }
        if (last != null) {
            if (RotationUtils.fovCalc(mc.player, last) > fov.value) {//我们逃逸
                last = null;
            }
        }
        if (mc.hitResult instanceof EntityHitResult hitResult) {
            aimed = hitResult.getEntity();
        } else {
            aimed = null;
        }
    }

    @Override
    public void onDisable() {
        toggle();
    }
}