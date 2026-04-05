package client.feature;

import client.event.impl.*;
import client.value.Value;

import java.util.LinkedList;
import java.util.List;

public abstract class Module {
    public String name;
    public String displayName;
    public Category category;
    public List<Value<?>> values = new LinkedList<>();
    public boolean enable;
    public int keyCode;

    public Module() {
        // Constructor to initialize displayName with name by default
    }

    public String getDisplayName() {
        return displayName == null ? name : displayName;
    }

    public void addValues(Value<?>... values) {
        this.values.addAll(List.of(values));
        // Ensure displayName is set if not already
        if (this.displayName == null) {
            this.displayName = this.name;
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onAfterAttack(EventAfterAttack event) {
    }

    public void onCamera(EventCamera event) {
    }

    public void onEntityChamsPre(EventEntityChamsPre event) {
    }

    public void onEntityChamsAfter(EventEntityChamsAfter event) {
    }

    public void onKey(EventKey event) {
    }

    public void onModuleToggle(EventModuleToggle event) {
    }

    public void onMoveInput(EventMoveInput event) {
    }

    public void onPacketReceive(EventPacketReceive event) {
    }

    public void onPacketSend(EventPacketSend event) {
    }

    public void onRender2D(EventRender2D event) {
    }

    public void onRender3D(EventRender3D event) {
    }

    public void onTick(EventTick event) {
    }

    public void onResize(EventResize event) {
    }

    public void onRenderHand(EventRenderHand event) {
    }

    public void onSlowdown(EventSlowdown event) {
    }

    public void onStuck(EventStuck event) {
    }

    public void onScreenShot(EventScreenShot event) {
    }

    public void enable() {
        if (enable) return;
        enable = true;
        onEnable();

        EventModuleToggle.a(this);
    }

    public void disable() {
        if (!enable) return;
        enable = false;
        onDisable();

        EventModuleToggle.a(this);
    }

    public void toggle() {
        if (enable) {
            disable();
        } else {
            enable();
        }
    }
}