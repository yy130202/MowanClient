package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;

public class EventResize extends Event {
    public EventResize() {
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onResize(this);
        }
    }

    public static void a() {
        new EventResize();
    }
}
