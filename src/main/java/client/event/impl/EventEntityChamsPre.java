package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;

public class EventEntityChamsPre extends Event {

    public EventEntityChamsPre() {
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onEntityChamsPre(this);
        }
    }

    public static void a() {
        new EventEntityChamsPre();
    }
}
