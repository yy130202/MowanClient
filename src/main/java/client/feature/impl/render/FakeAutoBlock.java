package client.feature.impl.render;

import client.event.impl.EventRenderHand;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CombatManager;
import client.utils.AsyncEntityFilter;
import client.value.impl.BoolValue;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;

/**
 * @author XY
 * @author 豆包
 * @author 手淫
 */
public class FakeAutoBlock extends Module {
    public static BoolValue all = new BoolValue("All", true);

    public FakeAutoBlock() {
        name = "FakeAutoBlock";
        category = Category.Render;
        addValues(all);
    }

    @Override
    public void onRenderHand(EventRenderHand event) {
        if (event.interactionHand != InteractionHand.MAIN_HAND) return;
        if (all.value) {
            if (event.itemStack.getItem() instanceof TieredItem) {
            } else return;
        } else {
            if (event.itemStack.getItem() instanceof SwordItem) {
            } else return;
        }

        Minecraft mc = Minecraft.getInstance();

        boolean rightPress = mc.options.keyUse.isDown();
        boolean auraHasTarget = AsyncEntityFilter.combatPick == CombatManager.aimed;
        boolean auraBothNull = CombatManager.aimed == null && AsyncEntityFilter.combatPick == null;

        if (!auraBothNull && auraHasTarget || rightPress) {

            float progress1 = Mth.sin(event.swingProgress * event.swingProgress * Mth.PI);
            float progress2 = Mth.sin(Mth.sqrt(event.swingProgress) * Mth.PI);

            event.poseStack.pushPose();

            event.poseStack.translate(0.5F, -0.5F, -0.75F);
            event.poseStack.mulPose(Axis.YP.rotationDegrees(45 + progress1 * -20));
            event.poseStack.mulPose(Axis.ZP.rotationDegrees(progress2 * -20));
            event.poseStack.mulPose(Axis.XP.rotationDegrees(progress2 * -80));
            event.poseStack.mulPose(Axis.YP.rotationDegrees(-45));

            event.poseStack.translate(-0.1F, 0.1F, 0.1F);
            event.poseStack.mulPose(Axis.XP.rotationDegrees(-90));
            event.poseStack.mulPose(Axis.YP.rotationDegrees(12.5F));
            event.poseStack.mulPose(Axis.ZP.rotationDegrees(80));

            mc.getItemRenderer().renderStatic(mc.player, event.itemStack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, false, event.poseStack, event.multiBufferSource, mc.level, event.packedLight, 0, mc.player.getId());

            event.poseStack.popPose();

            event.cancel = true;
        }
    }
}