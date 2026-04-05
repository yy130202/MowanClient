package client.feature.impl.player;

import client.event.impl.EventPacketReceive;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;

/**
 * @author 手淫
 * 现在用点积和反余弦求浮漂的运动方向
 * 只要浮漂有向下的运动这个自动钓鱼就能生效
 * 可能能绕天空之城
 */
public class AutoFishing extends Module {

    public static Vec3 down = new Vec3(0, -1, 0).normalize();

    public AutoFishing() {
        name = "UltraAutoFishing";
        category = Category.Player;
    }

    public static boolean isOwnPlayer(FishingHook hook) {
        return Minecraft.getInstance().player.getId() == hook.getPlayerOwner().getId();
    }

    @Override
    public void onPacketReceive(EventPacketReceive e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.packet instanceof ClientboundSetEntityMotionPacket packet) {
            Entity entity = mc.level.getEntity(packet.getId());
            if (entity instanceof FishingHook fishingHook) {
                if (isOwnPlayer(fishingHook)) {
                    Vec3 motion = new Vec3(packet.getXa() / 8000d, packet.getYa() / 8000d, packet.getZa() / 8000d);
                    if (motion.y < -0.2) {
                        if (Math.toDegrees(Math.acos(motion.normalize().dot(down))) < 45) {
                            if (mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND).shouldSwing())
                                mc.player.swing(InteractionHand.MAIN_HAND);
                            if (mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND).shouldSwing())
                                mc.player.swing(InteractionHand.MAIN_HAND);
                        }
                    }
                }
            }
        }
    }
}