package client.feature.impl.misc;

import client.event.impl.EventCamera;
import client.event.impl.EventMoveInput;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.RotationUtils;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;

/**
 * @author 手淫
 */
public class CameraManager extends Module {
    public static Float camYaw;
    public static Float camPitch;

    public static Float prevMouseX;//只是用来计算mouseDelta
    public static Float prevMouseY;//只是用来计算mouseDelta

    public static int keep;

    public static NumberValue easeSpeed = new NumberValue("EaseSpeed", 1, 0, 1);

    public CameraManager() {
        name = "CameraManager";
        category = Category.Misc;
        addValues(easeSpeed);
        toggle();
    }

    public static void setRotation(float targetYaw, float targetPitch) {
        Minecraft mc = Minecraft.getInstance();


        if (camYaw == null || camPitch == null) {
            camYaw = mc.player.getYRot();
            camPitch = mc.player.getXRot();
            prevMouseX = (float) mc.mouseHandler.xpos();
            prevMouseY = (float) mc.mouseHandler.ypos();
        }


        targetYaw = RotationUtils.shortestYaw(mc.player.getYRot(), targetYaw);

        float deltaYaw = targetYaw - mc.player.getYRot();
        float deltaPitch = targetPitch - mc.player.getXRot();
        float moveYaw = deltaYaw * easeSpeed.value;
        float movePitch = deltaPitch * easeSpeed.value;

        mc.player.setYRot(RotationUtils.patchSensitivity(mc.player.getYRot() + moveYaw, true));
        mc.player.setXRot(RotationUtils.patchSensitivity(mc.player.getXRot() + movePitch, true));
        mc.gameRenderer.pick(mc.getFrameTime());


        keep = 10;
    }

    public static void resetRotation() {
        Minecraft mc = Minecraft.getInstance();

        if (camYaw != null) mc.player.setYRot(RotationUtils.shortestYaw(mc.player.getYRot(), camYaw));
        if (camPitch != null) mc.player.setXRot(RotationUtils.limitPitch90(camPitch));
        camYaw = null;
        camPitch = null;
    }

    public static float direction(float rotationYaw, float moveForward, float moveStrafing) {
        if (moveForward < 0F) rotationYaw += 180F;

        float tmp = 1F;

        if (moveForward < 0F) tmp = -0.5F;
        else if (moveForward > 0F) tmp = 0.5F;

        if (moveStrafing < 0F) rotationYaw += 90F * tmp;
        else if (moveStrafing > 0F) rotationYaw -= 90F * tmp;

        return rotationYaw;
    }

    @Override
    public void onTick(EventTick event) {
        if (keep > 0) {
            keep--;
        } else {
            resetRotation();
        }
    }

    @Override
    public void onCamera(EventCamera e) {
        Minecraft mc = Minecraft.getInstance();

        if (camYaw != null) e.yaw = camYaw;
        if (camPitch != null) e.pitch = RotationUtils.limitPitch90(camPitch);

        if (mc.mouseHandler.isMouseGrabbed()) {
            if (camYaw == null) return;
            if (camPitch == null) return;

            if (prevMouseX == null) prevMouseX = (float) mc.mouseHandler.xpos();
            if (prevMouseY == null) prevMouseY = (float) mc.mouseHandler.ypos();

            var deltaX = (float) mc.mouseHandler.xpos() - prevMouseX;
            var deltaY = (float) mc.mouseHandler.ypos() - prevMouseY;

            var slowX = deltaX * RotationUtils.getGCD(true);
            var slowY = deltaY * RotationUtils.getGCD(true);

            e.yaw = camYaw += slowX;
            e.pitch = RotationUtils.limitPitch90(camPitch += slowY);

            prevMouseX = (float) mc.mouseHandler.xpos();
            prevMouseY = (float) mc.mouseHandler.ypos();

        }
    }

    @Override
    public void onMoveInput(EventMoveInput event) {
        if (camYaw == null) return;
        if (camPitch == null) return;

        if (event.keyboardInput.forwardImpulse == 0 && event.keyboardInput.leftImpulse == 0) return;

        float originDirection = RotationUtils.limitYaw180(direction(RotationUtils.limitYaw180(camYaw), event.keyboardInput.forwardImpulse, event.keyboardInput.leftImpulse));

        float calcDiff = Float.MAX_VALUE;

        for (float tryForward = -1F; tryForward <= 1F; tryForward += 1F) {
            for (float tryLeft = -1F; tryLeft <= 1F; tryLeft += 1F) {
                if (tryLeft == 0F && tryForward == 0F) continue;

                float tryDirection = RotationUtils.limitYaw180(direction(RotationUtils.limitYaw180(Minecraft.getInstance().player.getYRot()), tryForward, tryLeft));
                float directionDiff = Math.abs(originDirection - tryDirection);

                if (directionDiff < calcDiff) {
                    calcDiff = directionDiff;
                    event.keyboardInput.forwardImpulse = tryForward;
                    event.keyboardInput.leftImpulse = tryLeft;
                }
            }
        }
    }
}