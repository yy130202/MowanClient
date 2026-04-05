package client.feature.impl.misc;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CombatManager;
import client.utils.MSTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Field;

public class BulletTime extends Module {
    public static MSTimer effectTimer = new MSTimer();

    public static Field timer;
    public static Field msPerTick;
    public static Timer gameTimer;

    public BulletTime() {
        name = "KillEffect";
        category = Category.Misc;
    }

    public static void init() {
        try {
            timer = Minecraft.class.getDeclaredField("f_90991_");
            timer.setAccessible(true);

            msPerTick = Timer.class.getDeclaredField("f_92521_");
            msPerTick.setAccessible(true);
        } catch (Exception e) {
        }
        try {
            timer = Minecraft.class.getDeclaredField("timer");
            timer.setAccessible(true);

            msPerTick = Timer.class.getDeclaredField("msPerTick");
            msPerTick.setAccessible(true);
        } catch (Exception e) {
        }
        try {
            gameTimer = (Timer) timer.get(Minecraft.getInstance());
        } catch (Exception e) {
        }
    }

    public static void set(float i) {
        try {
            msPerTick.set(gameTimer, i);
        } catch (Exception e) {
        }
    }

    public static float get() {
        try {
            return msPerTick.getFloat(gameTimer);
        } catch (Exception e) {
        }
        return Float.NaN;
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        if (event.packet instanceof ClientboundRemoveEntitiesPacket packet) {
            if (effectTimer.hasTimePassed(5000)) {
                if (CombatManager.aimed instanceof LivingEntity it) {
                    for (var id : packet.getEntityIds()) {
                        if (id == it.getId()) {
                            effectTimer.reset();
                            set(250);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onTick(EventTick event) {
        if (Float.isNaN(get())) return;

        if (effectTimer.hasTimePassed(10000)) {
            if (CombatManager.aimed instanceof LivingEntity it) {
                if (it.isDeadOrDying()) {
                    effectTimer.reset();
                    set(250);
                }
            }
        }
        if (effectTimer.hasTimePassed(500)) {//ignore half sec of start
            if (get() > 50) {
                set(get() * 0.8f);
            }
            if (get() < 50) {
                set(50);
            }
        }
    }

    @Override
    public void onEnable() {
        init();
    }
}
