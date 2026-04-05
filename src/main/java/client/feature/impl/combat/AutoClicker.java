package client.feature.impl.combat;

import client.feature.impl.movement.*;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.ClickManager;
import client.feature.impl.movement.Eagle;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.ItemStack;

public class AutoClicker extends Module {

    public static BoolValue left = new BoolValue("Left", true);
    public static BoolValue right = new BoolValue("Right", true);
    public static BoolValue leftOnlyWeapon = new BoolValue("LeftOnlyWeapon", false);
    public static BoolValue rightOnlyHoldBlocks = new BoolValue("RightOnlyHoldBlocks", true);
    public static NumberValue breakDelay = new NumberValue("BreakDelay", 0f, 0f, 10f);

    private int breakDelayTimer = 0;
    private boolean wasBreaking = false;

    public AutoClicker() {
        name = "AutoClicker";
        category = Category.Combat;
        addValues(left, right, leftOnlyWeapon, rightOnlyHoldBlocks, breakDelay);
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        

        if (breakDelayTimer > 0) {
            breakDelayTimer--;
        }


        boolean isBreaking = false;
        if (mc.gameMode != null && mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
             if (mc.options.keyAttack.isDown()) {
                 isBreaking = true;
             }
        }
        

        if (wasBreaking && !isBreaking) {
            if (breakDelay.value > 0) {
                breakDelayTimer = breakDelay.value.intValue();
            }
        }
        wasBreaking = isBreaking;

        if (left.value) {
            if (mc.options.keyAttack.isDown()) {
                if (breakDelayTimer <= 0) {
                    boolean shouldClick = true;
                    
                    if (leftOnlyWeapon.value) {
                         if (!KillAura.holdWeapon()) {
                             shouldClick = false;
                         }
                    }
                    
                    if (shouldClick) {
                        ClickManager.requestClick();
                    }
                }
            }
        }

        if (right.value) {
            if (mc.options.keyUse.isDown()) {
                boolean shouldRightClick = true;
                
                if (mc.player.getMainHandItem().getItem() instanceof ExperienceBottleItem || mc.player.getOffhandItem().getItem() instanceof ExperienceBottleItem) {
                }
                
                if (rightOnlyHoldBlocks.value) {
                    boolean offhandIsBlock = Scaffold.isGoodBlockItem(mc.player.getOffhandItem());
                    boolean mainhandIsProjectile = isProjectile(mc.player.getMainHandItem());
                    
                    if (offhandIsBlock && mainhandIsProjectile) {
                        shouldRightClick = false;
                    } else {
                        if (!Eagle.holdingGoodBlock()) {
                            shouldRightClick = false;
                        }
                    }
                }
                
                if (shouldRightClick) {
                    ClickManager.requestRightClick();
                }
            }
        }
    }
    
    private boolean isProjectile(ItemStack item) {
        if (item.isEmpty()) return false;
        return item.getItem() instanceof EggItem || 
               item.getItem() instanceof SnowballItem || 
               item.getItem() instanceof EnderpearlItem ||
               item.getItem() instanceof SplashPotionItem ||
               item.getItem() instanceof LingeringPotionItem;
    }
}
