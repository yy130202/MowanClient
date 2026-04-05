package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;

public class EventKey extends Event {

    public int key;
    public int scanCode;
    public int action;
    public int modifiers;

    public EventKey(int key, int scanCode, int action, int modifiers) {
        this.key = key;
        this.scanCode = scanCode;
        this.action = action;
        this.modifiers = modifiers;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onKey(this);
        }
    }

    public static void a(Integer key, Integer scanCode, Integer action, Integer modifiers) {
        new EventKey(key, scanCode, action, modifiers);
    }
}
