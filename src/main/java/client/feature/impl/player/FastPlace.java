package client.feature.impl.player;

import client.feature.impl.movement.*;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;

import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public class FastPlace extends Module {
    public static BoolValue holdBlocksOnly = new BoolValue("HoldBlocksOnly", true);

    public static VarHandle rightClickDelay;

    public FastPlace() {
        name = "FastPlace";
        category = Category.Player;
        addValues(holdBlocksOnly);
    }

    public static void init() {
        try {
            rightClickDelay = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup()).findVarHandle(Minecraft.class, "f_91011_", int.class);
            return;
        } catch (Exception e) {
        }
        try {
            rightClickDelay = MethodHandles.privateLookupIn(Minecraft.class, MethodHandles.lookup()).findVarHandle(Minecraft.class, "rightClickDelay", int.class);
            return;
        } catch (Exception e) {
        }
    }

    public static void resetPlaceDelay() {
        rightClickDelay.set(Minecraft.getInstance(), 0);
    }

    @Override
    public void onTick(EventTick event) {
        if (holdBlocksOnly.value) {
            if (Eagle.holdingGoodBlock()) {
                resetPlaceDelay();
            }
        } else {
            resetPlaceDelay();
        }
    }

    @Override
    public void onEnable() {
        init();
    }
}
