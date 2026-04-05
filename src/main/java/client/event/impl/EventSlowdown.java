package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;

public class EventSlowdown extends Event {
    public boolean isUsingItem;

    public EventSlowdown(boolean isUsingItem) {
        this.isUsingItem = isUsingItem;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onSlowdown(this);
        }
    }

    public static boolean a(Boolean isUsingItem) {
        return new EventSlowdown(isUsingItem).isUsingItem;
    }
}