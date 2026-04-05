package client.feature.impl.misc;

import client.event.impl.EventPacketReceive;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 氯雷他定
 * thanks!!!
 */
public class TrueHealth extends Module {
    public static Map<String, Integer> healths = new HashMap<>();

    public TrueHealth() {
        name = "TrueHealth";
        category = Category.Misc;
        toggle();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.tickCount < 20) {
            healths.clear();
            return;
        }
        for (Player p : mc.level.players()) {
            if (p != mc.player) {
                Integer health = healths.get(p.getName().getString());
                if (health != null && health != 0) {
                    p.setHealth(health);
                }
            }
        }
    }

    @Override
    public void onPacketReceive(EventPacketReceive event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.packet instanceof ClientboundSetScorePacket packet) {
            if ("belowHealth".equals(packet.getObjectiveName()) || "health".equals(packet.getObjectiveName())) {
                healths.put(packet.getOwner(), packet.getScore());
            }
        }
    }
}