package client.feature.impl.render;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.AsyncEntityFilter;
import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author 手淫
 */
public class GlowESP extends Module {
    public static LinkedBlockingQueue<Runnable> tasks = new LinkedBlockingQueue<>();
    public static GlowTask glowTask;

    public static MethodHandle setSharedFlag;

    public static BoolValue all = new BoolValue("All", true);

    public GlowESP() {
        name = "GlowESP";
        category = Category.Render;
        addValues(all);
    }

    public static void init() {
        try {
            setSharedFlag = MethodHandles.privateLookupIn(Entity.class, MethodHandles.lookup()).findVirtual(Entity.class, "m_20115_", MethodType.methodType(void.class, int.class, boolean.class));
        } catch (Exception e) {
        }
        try {
            setSharedFlag = MethodHandles.privateLookupIn(Entity.class, MethodHandles.lookup()).findVirtual(Entity.class, "setSharedFlag", MethodType.methodType(void.class, int.class, boolean.class));
        } catch (Exception e) {
        }
    }

    @Override
    public void onEnable() {
        init();
        if (glowTask == null) {
            glowTask = new GlowTask();
            glowTask.start();
        }
    }

    @Override
    public void onDisable() {
        if (glowTask != null) {
            glowTask.interrupt();
            glowTask = null;
        }
    }

    @Override
    public void onTick(EventTick event) {
        tasks.offer(() -> {
            Minecraft mc = Minecraft.getInstance();
            for (Entity entity : all.value ? mc.level.entitiesForRendering() : AsyncEntityFilter.render) {
                try {
                    setSharedFlag.bindTo(entity).invokeExact(6, true);
                } catch (Throwable t) {
                }
            }
        });
    }

    public static class GlowTask extends Thread {
        @Override
        public void run() {
            while (!this.isInterrupted()) {
                try {
                    tasks.take().run();//take()自动阻塞线程，此while(true)无高开销
                } catch (Exception e) {
                    this.interrupt();//线程在阻塞时被interrupt会抛出异常，并重置interrupt状态，这里再设一遍
                }
            }
        }
    }
}