package client.feature.impl.movement;

import client.event.impl.EventKey;
import client.event.impl.EventPacketReceive;
import client.feature.Category;
import client.feature.Module;
import client.utils.Keyboard;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author 手淫
 */
public class FireballFly extends Module {
    public static LinkedBlockingQueue<Packet<ClientGamePacketListener>> queue = new LinkedBlockingQueue<>();

    public FireballFly() {
        name = "FireballFly";
        category = Category.Movement;
    }

    @Override
    public void onKey(EventKey event) {
        Minecraft mc = Minecraft.getInstance();

        if (event.key == Keyboard.get("SPACE") && event.action == 1) {

            while (!queue.isEmpty()) {
                var packet = queue.poll();

                if (packet instanceof ClientboundSetEntityMotionPacket motion) {
                    if (motion.getId() == mc.player.getId()) {
                        packet.handle(mc.getConnection());
                        return;
                    }
                }

                if (packet instanceof ClientboundExplodePacket explode) {
                    Vec3 pos = new Vec3(explode.getX(), explode.getY(), explode.getZ());
                    Vec3 power = new Vec3(explode.getKnockbackX(), explode.getKnockbackY(), explode.getKnockbackZ());
                    if (pos.distanceTo(mc.player.position()) < explode.getPower()) {
                        packet.handle(mc.getConnection());
                        return;
                    }
                }

                packet.handle(mc.getConnection());
            }

            toggle();
        }
    }


    @Override
    public void onDisable() {
        while (!queue.isEmpty()) {
            queue.poll().handle(Minecraft.getInstance().getConnection());
        }
    }

    @Override
    public void onPacketReceive(EventPacketReceive it) {
        queue.add(it.packet);
        it.cancel = true;
    }
}