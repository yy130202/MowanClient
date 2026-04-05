package client.feature.impl.misc;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.MSTimer;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.ThreadLocalRandom;

public class ClickManager extends Module {
    public static NumberValue minClick = new NumberValue("MinCPS", 10, 1, 30);
    public static NumberValue maxClick = new NumberValue("MaxCPS", 20, 1, 30);
    public static NumberValue minSlot = new NumberValue("MinSlotClickDelay", 200, 1, 1000);
    public static NumberValue maxSlot = new NumberValue("MaxSlotClickDelay", 300, 1, 1000);

    public static BoolValue cooldown = new BoolValue("1.9+ Combat Cooldown", false);

    public static MSTimer timer = new MSTimer();

    public static VarHandle missTime;

    public ClickManager() {
        name = "ClickManager";
        category = Category.Misc;
        addValues(minClick, maxClick, minSlot, maxSlot, cooldown);
        toggle();
    }

    public static void initNoClickDelay() {
        try {
            missTime = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup()).findVarHandle(Minecraft.class, "f_91078_", int.class);
            return;
        } catch (Exception e) {
        }
        try {
            missTime = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup()).findVarHandle(Minecraft.class, "missTime", int.class);
            return;
        } catch (Exception e) {
        }
    }

    public static void noClickDelay() {
        missTime.set(Minecraft.getInstance(), 0);
    }

    public static void requestRightClick() {
        Minecraft mc = Minecraft.getInstance();
        if (ClickManager.timer.hasTimePassed(ClickManager.genRandomDelayMS())) {
            if (!mc.player.isUsingItem()) {
                KeyMapping.click(mc.options.keyUse.getKey());
                ClickManager.timer.reset();
            }
        }
    }

    public static void requestClick() {
        Minecraft mc = Minecraft.getInstance();
        if (cooldown.value) {
            if (mc.player.getAttackStrengthScale(0) == 1f) {
                KeyMapping.click(mc.options.keyAttack.getKey());
            }
        } else {
            if (ClickManager.timer.hasTimePassed(ClickManager.genRandomDelayMS())) {
                KeyMapping.click(mc.options.keyAttack.getKey());
                ClickManager.timer.reset();
            }
        }
    }

    public static float genRandomSlotDelayMS() {
        if (minSlot.value > maxSlot.value) minSlot.value = maxSlot.value;
        if (maxSlot.value < minSlot.value) maxSlot.value = minSlot.value;
        if (minSlot.value.equals(maxSlot.value)) return minSlot.value;
        if (maxSlot.value.equals(minSlot.value)) return maxSlot.value;
        return ThreadLocalRandom.current().nextFloat(minSlot.value, maxSlot.value);
    }

    public static float genRandomDelayMS() {
        if (minClick.value > maxClick.value) minClick.value = maxClick.value;
        if (maxClick.value < minClick.value) maxClick.value = minClick.value;
        if (minClick.value.equals(maxClick.value)) return minClick.value;
        if (maxClick.value.equals(minClick.value)) return maxClick.value;
        return 1000f / ThreadLocalRandom.current().nextFloat(minClick.value, maxClick.value);
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyShift.isDown()) {
            if (mc.hitResult instanceof EntityHitResult) {
                noClickDelay();
            }
        } else {
            noClickDelay();
        }
    }

    @Override
    public void onEnable() {
        initNoClickDelay();
    }
}