package client.feature.impl.player;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.MSTimer;
import client.value.impl.NumberValue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.concurrent.ThreadLocalRandom;

public class AntiAFK extends Module {

    public static NumberValue delay = new NumberValue("Idle Delay", 5000, 3000, 15000);
    public static MSTimer msTimer = new MSTimer();

    public AntiAFK() {
        name = "AntiAFK";
        category = Category.Player;
        addValues(delay);
    }

    public static boolean idle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyUp.isDown()) return false;
        if (mc.options.keyDown.isDown()) return false;
        if (mc.options.keyLeft.isDown()) return false;
        if (mc.options.keyRight.isDown()) return false;
        if (mc.options.keyAttack.isDown()) return false;
        if (mc.options.keyUse.isDown()) return false;
        if (mc.options.keyJump.isDown()) return false;
        if (mc.options.keyShift.isDown()) return false;
        return true;
    }

    public static void pressMS(KeyMapping key, int ms) {
        key.setDown(true);
        new Thread(() -> {
            try {
                Thread.sleep(ms);
            } catch (Exception e) {
            }
            key.setDown(false);
        }).start();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (!idle()) msTimer.reset();
        if (msTimer.hasTimePassed(delay.value)) {
            msTimer.reset();
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyUp, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyDown, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyLeft, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyRight, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyAttack, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyUse, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyJump, 25);
            if (ThreadLocalRandom.current().nextBoolean()) pressMS(mc.options.keyShift, 25);
        }
    }
}
