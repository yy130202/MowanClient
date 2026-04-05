package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;

public class EventEntityChamsAfter extends Event {

    public EventEntityChamsAfter() {
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onEntityChamsAfter(this);
        }
    }

    public static void a() {
        new EventEntityChamsAfter();
    }
}
