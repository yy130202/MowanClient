package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;

public class EventPacketReceive extends Event {
    public Packet<ClientGamePacketListener> packet;
    public boolean cancel;

    public EventPacketReceive(Packet<ClientGamePacketListener> packet) {
        this.packet = packet;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onPacketReceive(this);
        }
    }

    public static boolean a(Packet<ClientGamePacketListener> packet) {
        return new EventPacketReceive(packet).cancel;
    }
}
