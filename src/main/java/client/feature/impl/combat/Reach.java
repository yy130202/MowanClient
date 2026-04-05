package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.ForgeMod;

public class Reach extends Module {

    public static NumberValue range = new NumberValue("Reach", 3, 3, 10);

    public Reach() {
        name = "Reach";
        category = Category.Combat;
        addValues(range);
    }

    public static void setReach(float r) {
        Minecraft.getInstance().player.getAttributes().getInstance(ForgeMod.ENTITY_REACH.get()).setBaseValue(r);
    }

    @Override
    public void onTick(EventTick event) {
        if (Minecraft.getInstance().player.tickCount % 20 == 0) {
            setReach(range.value);
        }
    }

    @Override
    public void onDisable() {
        setReach(3);
    }

}