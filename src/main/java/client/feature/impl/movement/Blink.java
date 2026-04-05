package client.feature.impl.movement;

import client.event.impl.EventAfterAttack;
import client.event.impl.EventPacketSend;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;

import java.util.concurrent.LinkedBlockingQueue;

public class Blink extends Module {
    public static LinkedBlockingQueue<Packet<ServerGamePacketListener>> sends = new LinkedBlockingQueue<>();

    public Blink() {
        name = "Blink";
        category = Category.Movement;
    }

    public static void flush() {
        while (!sends.isEmpty()) {
            var send = sends.poll();
            Minecraft mc = Minecraft.getInstance();
            mc.getConnection().getConnection().send(send);
        }
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        sends.offer(event.packet);
        event.cancel = true;
    }

    @Override
    public void onAfterAttack(EventAfterAttack event) {
        toggle();
    }

    @Override
    public void onDisable() {
        flush();
    }
}
