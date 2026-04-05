package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class EventRenderHand extends Event {
    public PoseStack poseStack;
    public MultiBufferSource multiBufferSource;
    public InteractionHand interactionHand;
    public ItemStack itemStack;
    public float swingProgress;
    public int packedLight;
    public boolean cancel;

    public EventRenderHand(PoseStack poseStack, MultiBufferSource multiBufferSource, InteractionHand interactionHand, ItemStack itemStack, float swingProgress, int packedLight) {
        this.poseStack = poseStack;
        this.multiBufferSource = multiBufferSource;
        this.interactionHand = interactionHand;
        this.itemStack = itemStack;
        this.swingProgress = swingProgress;
        this.packedLight = packedLight;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onRenderHand(this);
        }
    }

    public static boolean a(PoseStack poseStack, MultiBufferSource multiBufferSource, InteractionHand interactionHand, ItemStack itemStack, Float swingProgress, Integer packedLight) {
        return new EventRenderHand(poseStack, multiBufferSource, interactionHand, itemStack, swingProgress, packedLight).cancel;
    }
}
