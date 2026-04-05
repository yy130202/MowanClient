package client.utils;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class WorldToScreen {

    public static MethodHandle getFovMethod;

    public static void init() {
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(GameRenderer.class, MethodHandles.lookup());
            MethodType type = MethodType.methodType(double.class, Camera.class, float.class, boolean.class);
            getFovMethod = lookup.findVirtual(GameRenderer.class, "m_109141_", type).bindTo(Minecraft.getInstance().gameRenderer);
            return;
        } catch (Exception e) {
        }
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(GameRenderer.class, MethodHandles.lookup());
            MethodType type = MethodType.methodType(double.class, Camera.class, float.class, boolean.class);
            getFovMethod = lookup.findVirtual(GameRenderer.class, "getFov", type).bindTo(Minecraft.getInstance().gameRenderer);
            return;
        } catch (Exception e) {
        }
    }

    public static Vec2 worldToScreen(Vec3 pos) {
        Minecraft mc = Minecraft.getInstance();

        var camPos = mc.getEntityRenderDispatcher().camera.getPosition();
        var camRot = new Quaternionf(mc.getEntityRenderDispatcher().cameraOrientation());
        camRot.conjugate();

        var result = new Vec3(camPos.x - pos.x, camPos.y - pos.y, camPos.z - pos.z).toVector3f();
        result.rotate(camRot);

        int halfWidth = mc.getWindow().getGuiScaledWidth() / 2;
        int halfHeight = mc.getWindow().getGuiScaledHeight() / 2;

        var fov = getFov();
        if (!Float.isNaN(fov)) {
            var halfFovRadians = Mth.DEG_TO_RAD * (fov / 2);
            var tanHalfFov = Mth.sin(halfFovRadians) / Mth.cos(halfFovRadians);
            var scaleFactor = halfHeight / (result.z() * tanHalfFov);
            return result.z() < 0 ? new Vec2(halfWidth + -result.x() * scaleFactor, halfHeight - result.y() * scaleFactor) : null;
        }
        return null;
    }

    public static float getFov() {
        Minecraft mc = Minecraft.getInstance();
        try {
            return (float) (double) getFovMethod.invokeExact(mc.getEntityRenderDispatcher().camera, mc.getFrameTime(), true);
        } catch (Throwable t) {
        }
        return Float.NaN;
    }
}
