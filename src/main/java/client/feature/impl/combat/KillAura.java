package client.feature.impl.combat;

import client.feature.impl.movement.Scaffold;
import client.event.impl.EventRender2D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.feature.impl.misc.CameraManager;
import client.feature.impl.misc.ClickManager;
import client.feature.impl.combat.Reach;
import client.utils.AsyncEntityFilter;
import client.utils.RotationUtils;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

public class KillAura extends Module {
    public KillAura() {
        name = "KillAura";
        category = Category.Combat;
        addValues(Reach.range);
    }

    public static boolean holdWeapon() {
        Minecraft mc = Minecraft.getInstance();
        ItemStack handItem = mc.player.getInventory().getSelected();
        if (handItem.isEmpty()) return false;
        if (handItem.getItem() instanceof BowItem) return false;
        if (handItem.getItem() instanceof CrossbowItem) return false;
        boolean damageable = handItem.getItem().isDamageable(handItem);
        boolean stackable = handItem.isStackable();
        boolean enchanted = handItem.isEnchanted();
        return damageable || !stackable || enchanted;
    }

    public static void aimToEntity(Entity target) {
        Minecraft mc = Minecraft.getInstance();

        var myEye = mc.player.getEyePosition(mc.getFrameTime());
        var smoothAABB = target.getBoundingBox().move((target.getX() - target.xOld) * mc.getFrameTime(), (target.getY() - target.yOld) * mc.getFrameTime(), (target.getZ() - target.zOld) * mc.getFrameTime());
        var basic = RotationUtils.aimToPoint(myEye, RotationUtils.aabbNearest(myEye, smoothAABB));

        CameraManager.setRotation(basic.x, basic.y);
    }

    @Override
    public void onRender2D(EventRender2D event) {
        Minecraft mc = Minecraft.getInstance();

        if (Scaffold.currentWork != null) return;

        if (!mc.mouseHandler.isMouseGrabbed()) return;

        if (AsyncEntityFilter.combatPick != null) {
            aimToEntity(AsyncEntityFilter.combatPick);
            ClickManager.requestClick();
        }
    }

    @Override
    public void onDisable() {
        CameraManager.keep = 1;
    }

    @Override
    public void onEnable() {
        ModuleManager.getModule(Reach.class).enable();
    }
}


















