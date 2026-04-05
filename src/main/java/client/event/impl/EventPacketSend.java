package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;

//注意，我们hook的是mc.getConnection().send()，发包时请用mc.getConnection().getConnection().send()
public class EventPacketSend extends Event {
    public Packet<ServerGamePacketListener> packet;
    public boolean cancel;

    public EventPacketSend(Packet<ServerGamePacketListener> packet) {
        this.packet = packet;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onPacketSend(this);
        }
    }

    public static boolean a(Packet<ServerGamePacketListener> packet) {
        return new EventPacketSend(packet).cancel;
    }
}
