package client.feature.impl.combat;

import client.event.impl.EventRender2D;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CombatManager;
import client.utils.AsyncEntityFilter;
import client.utils.RotationUtils;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class AimAssist extends Module {

    public static NumberValue speed = new NumberValue("Speed", 10, 1, 100);
    public static BoolValue needPressMouse = new BoolValue("NeedPressMouse", true);
    public static BoolValue stopOnDigging = new BoolValue("StopOnDigging", true);
    public static BoolValue stopOnAimed = new BoolValue("StopOnAimed", false);
    public static BoolValue weaponCheck = new BoolValue("WeaponCheck", false);

    public AimAssist() {
        name = "AimAssist";
        category = Category.Combat;
        addValues(speed, needPressMouse, stopOnDigging, stopOnAimed, weaponCheck);
    }

    public static boolean condition() {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.mouseHandler.isMouseGrabbed()) {
            return false;
        }
        if (needPressMouse.value && !mc.options.keyAttack.isDown()) {
            return false;
        }
        if (stopOnDigging.value && mc.gameMode.isDestroying()) {
            return false;
        }
        if (stopOnAimed.value && CombatManager.aimed != null) {
            return false;
        }
        if (weaponCheck.value && !KillAura.holdWeapon()) {
            return false;
        }
        if (AsyncEntityFilter.combatPick == null) {
            return false;
        }

        return true;
    }

    @Override
    public void onRender2D(EventRender2D event) {
        Minecraft mc = Minecraft.getInstance();

        if (!condition()) return;

        var myEye = mc.player.getEyePosition(mc.getFrameTime());
        var tmp = RotationUtils.aimToPoint(myEye, RotationUtils.aabbNearest(myEye, RotationUtils.smoothedEntityAABB(AsyncEntityFilter.combatPick)));
        float shortestYaw = RotationUtils.shortestYaw(mc.player.getYRot(), tmp.x);
        float slowYaw = Mth.clamp(speed.value / mc.getFps(), 0, 1) * RotationUtils.toRelativeYaw(shortestYaw);
        mc.player.setYRot(RotationUtils.patchSensitivity(RotationUtils.toAbsoluteYaw(slowYaw), false));
        float slowPitch = Mth.clamp(speed.value / mc.getFps(), 0, 1) * RotationUtils.toRelativePitch(tmp.y);
        mc.player.setXRot(RotationUtils.patchSensitivity(RotationUtils.toAbsolutePitch(slowPitch), false));
        mc.gameRenderer.pick(mc.getFrameTime());
    }
}