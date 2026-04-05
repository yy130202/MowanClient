package client.feature.impl.movement;

import client.event.impl.EventAfterAttack;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * @author 手淫
 */
public class KeepSprint extends Module {

    public static MethodHandle canStartSprinting;

    public KeepSprint() {
        name = "KeepSprint";
        category = Category.Movement;
    }

    public static void init() {
        try {
            canStartSprinting = MethodHandles.privateLookupIn(LocalPlayer.class, MethodHandles.lookup()).findVirtual(LocalPlayer.class, "m_264082_", MethodType.methodType(boolean.class)).bindTo(Minecraft.getInstance().player);
            return;
        } catch (Exception e) {
        }
        try {
            canStartSprinting = MethodHandles.privateLookupIn(LocalPlayer.class, MethodHandles.lookup()).findVirtual(LocalPlayer.class, "canStartSprinting", MethodType.methodType(boolean.class)).bindTo(Minecraft.getInstance().player);
            return;
        } catch (Exception e) {
        }
    }

    public static boolean can() {
        try {
            return (boolean) canStartSprinting.invokeExact();
        } catch (Throwable t) {
        }
        return false;
    }

    @Override
    public void onAfterAttack(EventAfterAttack event) {
        Minecraft mc = Minecraft.getInstance();
        if (!can()) return;//然而玩家因其他原因如后退导致没有在疾跑，下面这行也会触发，所以我们要假设玩家只要能疾跑都在疾跑

        //在Player.class.attack()里，只有一行setSprinting()，为setSprinting(false)，且在这行以后，没有任何的isSprinting()，所以这是一个切入点
        //我们只要在Player.class.attack()方法尾部插入event，可以在其被其他代码读取之前修改
        if (!mc.player.isSprinting()) {
            //加回减去的速度
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().multiply(1.0 / 0.6, 1.0, 1.0 / 0.6));
            mc.player.setSprinting(true);
        }
    }

    @Override
    public void onEnable() {
        init();
    }
}