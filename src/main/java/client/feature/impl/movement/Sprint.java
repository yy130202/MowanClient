package client.feature.impl.movement;

import client.event.impl.EventKey;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;

public class Sprint extends Module {
    public Sprint() {
        name = "Sprint";
        category = Category.Movement;
        toggle();
    }

    @Override
    public void onDisable() {
        toggle();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.keySprint.setDown(true);
    }
}