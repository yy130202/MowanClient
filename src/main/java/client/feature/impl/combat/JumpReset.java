package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class JumpReset extends Module {
    private static final Minecraft mc = Minecraft.getInstance();
    private final BoolValue Debug = new BoolValue("Debug", false);

    public JumpReset() {
        name = "JumpReset";
        category = Category.Combat;
        addValues(Debug);
    }

    @Override
    public void onTick(EventTick event) {
        if (!enable) return;
        if (mc.player == null) return;
        if (mc.player.hurtTime == 10) {
            if (mc.player.isInFluidType()) return;
            if (mc.player.onGround()) {
                mc.player.jumpFromGround();
                if (Debug.value) {
                    mc.player.sendSystemMessage(Component.literal("跳跃重置"));
                }
            }
        }
    }
}