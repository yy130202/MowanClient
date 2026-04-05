package client.feature.impl.movement;

import client.event.impl.EventMoveInput;
import client.event.impl.EventPacketReceive;
import client.event.impl.EventPacketSend;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class InvMove extends Module {

    public static BoolValue sneak = new BoolValue("Sneak", true);

    private final Minecraft mc = Minecraft.getInstance();
    private final Queue<ServerboundContainerClickPacket> clickQueue = new ConcurrentLinkedQueue<>();
    private boolean keysPressed = false;
    private ServerboundPlayerCommandPacket pendingStatus = null;
    private int delayTicks = 0;
    private boolean wasSprintingBeforeGui = false;
    private boolean isInGui = false;

    public InvMove() {
        name = "InvMove";
        category = Category.Movement;
        addValues(sneak);
    }

    @Override
    public void onDisable() {
        clickQueue.clear();
        pendingStatus = null;
        delayTicks = 0;
        keysPressed = false;
        if (isInGui && mc.player != null && wasSprintingBeforeGui) {
            mc.player.setSprinting(true);
        }
        isInGui = false;
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        Packet<?> packet = event.packet;

        if (packet instanceof ServerboundPlayerCommandPacket) {
            ServerboundPlayerCommandPacket statusPacket = (ServerboundPlayerCommandPacket) packet;
            if (statusPacket.getAction() == ServerboundPlayerCommandPacket.Action.OPEN_INVENTORY) {
                event.cancel = true;
                pendingStatus = statusPacket;
            }
        } else if (packet instanceof ServerboundContainerClosePacket) {
            ServerboundContainerClosePacket closePacket = (ServerboundContainerClosePacket) packet;
            int windowId = getWindowIdFromClosePacket(closePacket);
            if (pendingStatus != null && windowId == 0) {
                pendingStatus = null;
                event.cancel = true;
            }
        } else if (packet instanceof ServerboundContainerClickPacket) {
            ServerboundContainerClickPacket clickPacket = (ServerboundContainerClickPacket) packet;
            if (clickPacket.getContainerId() == 0) {
                if ((clickPacket.getButtonNum() == 2 || clickPacket.getButtonNum() == 3) && clickPacket.getSlotNum() == -999) {
                    event.cancel = true;
                    return;
                }
                if (pendingStatus != null) {
                    releaseMovementKeys();
                    event.cancel = true;
                    clickQueue.offer(clickPacket);
                }
            }

            if (pendingStatus != null) {
                mc.getConnection().send(pendingStatus);
                pendingStatus = null;
            }
        }
    }

    @Override
    public void onMoveInput(EventMoveInput event) {
        if (!isMovementAllowed()) {
            if (isInGui) {
                wasSprintingBeforeGui = false;
                isInGui = false;
            }
            return;
        }

        if (!isInGui) {
            isInGui = true;
            if (mc.player != null) {
                wasSprintingBeforeGui = mc.player.isSprinting();
                if (mc.player.isSprinting()) {
                    mc.player.setSprinting(false);
                }
            }
        }

        event.keyboardInput.forwardImpulse = calculateForwardMovement();
        event.keyboardInput.leftImpulse = calculateStrafeMovement();
        event.keyboardInput.jumping = isKeyActive(mc.options.keyJump);
        event.keyboardInput.shiftKeyDown = sneak.value && isKeyActive(mc.options.keyShift);
    }

    @Override
    public void onTick(EventTick event) {
        if (mc.player == null) return;

        while (!clickQueue.isEmpty()) {
            ServerboundContainerClickPacket packet = clickQueue.poll();
            if (packet != null && mc.getConnection() != null) {
                mc.getConnection().send(packet);
            }

            if (isMovementAllowed()) {
                if (canInvWalk() && delayTicks == 0) {
                    if (!keysPressed) {
                        keysPressed = true;
                    }
                } else {
                    if (keysPressed) {
                        keysPressed = false;
                    }
                    if (pendingStatus != null) {
                        mc.getConnection().send(pendingStatus);
                        pendingStatus = null;
                    }
                    if (delayTicks > 0) {
                        delayTicks--;
                    }
                }
            } else if (keysPressed) {
                keysPressed = false;
            }
        }

        if (isMovementAllowed() && mc.player.isSprinting()) {
            mc.player.setSprinting(false);
        }

        adjustPlayerRotation();
    }

    private void releaseMovementKeys() {
        keysPressed = false;
    }

    private boolean isKeyActive(KeyMapping keyMapping) {
        return InputConstants.isKeyDown(
                mc.getWindow().getWindow(),
                keyMapping.getKey().getValue()
        );
    }

    private boolean isKeyActive(int keyCode) {
        return InputConstants.isKeyDown(
                mc.getWindow().getWindow(),
                keyCode
        );
    }

    private boolean isMovementAllowed() {
        Screen currentScreen = mc.screen;
        return mc.player != null && currentScreen != null &&
                !(currentScreen instanceof ChatScreen) &&
                (isContainerScreen(currentScreen) || isClickGuiScreen(currentScreen));
    }

    private boolean isContainerScreen(Screen screen) {
        return screen instanceof AbstractContainerScreen;
    }

    private boolean isClickGuiScreen(Screen screen) {
        String className = screen.getClass().getSimpleName();
        return className.contains("ClickGUI") || className.contains("ClickGui");
    }

    private boolean canInvWalk() {
        if (!(mc.screen instanceof AbstractContainerScreen)) return false;
        if (mc.screen instanceof CreativeModeInventoryScreen) return false;
        if (!(mc.screen instanceof InventoryScreen)) return false;
        return pendingStatus != null && clickQueue.isEmpty();
    }

    private float calculateForwardMovement() {
        if (isKeyActive(mc.options.keyUp)) {
            return 1.0F;
        } else {
            return isKeyActive(mc.options.keyDown) ? -1.0F : 0.0F;
        }
    }

    private float calculateStrafeMovement() {
        if (isKeyActive(mc.options.keyLeft)) {
            return 1.0F;
        } else {
            return isKeyActive(mc.options.keyRight) ? -1.0F : 0.0F;
        }
    }

    private void adjustPlayerRotation() {
        float currentPitch = mc.player.getXRot();
        float currentYaw = mc.player.getYRot();

        if (isKeyActive(GLFW.GLFW_KEY_UP)) { // 265
            mc.player.setXRot(Math.max(currentPitch - 5.0F, -90.0F));
        }

        if (isKeyActive(GLFW.GLFW_KEY_DOWN)) { // 264
            mc.player.setXRot(Math.min(currentPitch + 5.0F, 90.0F));
        }

        if (isKeyActive(GLFW.GLFW_KEY_LEFT)) { // 263
            mc.player.setYRot(currentYaw - 5.0F);
        }

        if (isKeyActive(GLFW.GLFW_KEY_RIGHT)) { // 262
            mc.player.setYRot(currentYaw + 5.0F);
        }
    }

    private int getWindowIdFromClosePacket(ServerboundContainerClosePacket packet) {
        try {
            String[] possibleFieldNames = {"containerId", "field_149556_a", "a"};

            for (String fieldName : possibleFieldNames) {
                try {
                    Field field = ServerboundContainerClosePacket.class.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return field.getInt(packet);
                } catch (NoSuchFieldException ignored) {
                }
            }

            Field[] fields = ServerboundContainerClosePacket.class.getDeclaredFields();
            for (Field field : fields) {
                if (field.getType() == int.class) {
                    field.setAccessible(true);
                    return field.getInt(packet);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }
}
