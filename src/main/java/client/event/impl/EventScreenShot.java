package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;
import com.mojang.blaze3d.platform.NativeImage;

public class EventScreenShot extends Event {
    public NativeImage nativeImage;

    public EventScreenShot() {
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onScreenShot(this);
        }
    }

    public static NativeImage a() {
        return new EventScreenShot().nativeImage;
    }
}