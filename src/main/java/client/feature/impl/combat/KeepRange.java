package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CombatManager;
import client.feature.impl.misc.KeyManager;
import client.utils.RotationUtils;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;

public class KeepRange extends Module {
    public static NumberValue min = new NumberValue("Min", 1.0f, 0.1f, 5);
    public static NumberValue max = new NumberValue("Max", 3.5f, 0.1f, 5);
    public static BoolValue leftAndRight = new BoolValue("Left&Right", false);

    public KeepRange() {
        name = "KeepRange";
        category = Category.Combat;
        addValues(min, max, leftAndRight);
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (CombatManager.last != null) {
            var v = RotationUtils.distanceToEntityAABBNearest(mc.player, CombatManager.last);
            if (v > min.value && v < max.value) {
                mc.options.keyUp.setDown(false);
                if (leftAndRight.value) {
                    mc.options.keyLeft.setDown(false);
                    mc.options.keyRight.setDown(false);
                }
            } else {
                KeyManager.resetMove();
            }
        } else {
            KeyManager.resetMove();
        }
    }
}