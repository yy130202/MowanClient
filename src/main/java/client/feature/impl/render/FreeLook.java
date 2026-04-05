package client.feature.impl.render;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.Keyboard;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;

public class FreeLook extends Module {

    public static ModeValue mode = new ModeValue("Mode", "Camera", Arrays.asList("Player", "Camera"));
    public static BoolValue togglePerspective = new BoolValue("TogglePerspective", true);
    public static NumberValue sensitivity = new NumberValue("Sensitivity", 8, 0, 10);
    
    // Arrows
    public static BoolValue arrows = new BoolValue("ArrowsControl", true);
    public static NumberValue arrowSpeed = new NumberValue("ArrowSpeed", 4, 0, 10);

    public float cameraYaw;
    public float cameraPitch;
    private CameraType prePers;
    
    private final Minecraft mc = Minecraft.getInstance();

    public FreeLook() {
        name = "FreeLook";
        category = Category.Render;
        addValues(mode, togglePerspective, sensitivity, arrows, arrowSpeed);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        
        cameraYaw = mc.player.getYRot();
        cameraPitch = mc.player.getXRot();
        prePers = mc.options.getCameraType();

        if (prePers != CameraType.THIRD_PERSON_BACK && togglePerspective.value) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }

    @Override
    public void onDisable() {
        if (mc.options.getCameraType() != prePers && togglePerspective.value) {
            mc.options.setCameraType(prePers);
        }
    }

    public boolean playerMode() {
        return enable && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK && mode.value.equals("Player");
    }

    public boolean cameraMode() {
        return enable && mode.value.equals("Camera");
    }

    @Override
    public void onTick(EventTick event) {
        if (mc.player == null) return;

        if (arrows.value) {
            // Check keys directly using GLFW since Keyboard wrapper might not expose all keys or raw check is safer for arrow keys
            // But let's check if Keyboard util has them. Assuming raw GLFW check for now as reference did.
            
            long window = Minecraft.getInstance().getWindow().getWindow();
            
            for (int i = 0; i < (arrowSpeed.value.doubleValue() * 2); i++) {
                boolean left = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS;
                boolean right = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS;
                boolean up = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS;
                boolean down = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS;

                if (mode.value.equals("Player")) {
                    if (left) cameraYaw -= 0.5;
                    if (right) cameraYaw += 0.5;
                    if (up) cameraPitch -= 0.5;
                    if (down) cameraPitch += 0.5;
                } else if (mode.value.equals("Camera")) {
                    float yaw = mc.player.getYRot();
                    float pitch = mc.player.getXRot();

                    if (left) yaw -= 0.5;
                    if (right) yaw += 0.5;
                    if (up) pitch -= 0.5;
                    if (down) pitch += 0.5;

                    mc.player.setYRot(yaw);
                    mc.player.setXRot(pitch);
                }
            }
        }

        mc.player.setXRot(Mth.clamp(mc.player.getXRot(), -90, 90));
        cameraPitch = Mth.clamp(cameraPitch, -90, 90);
    }
}
