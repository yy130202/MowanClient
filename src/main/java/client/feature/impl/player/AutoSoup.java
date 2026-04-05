package client.feature.impl.player;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.InventoryUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

public class AutoSoup extends Module {
    public static Integer back;

    public AutoSoup() {
        name = "AutoSoup";
        category = Category.Player;
    }

    @Override
    public void onEnable() {
        back = null;
    }

    @Override
    public void onDisable() {
        back = null;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (back == null) {
            if (mc.player.tickCount % 10 != 0) return;
            if (mc.player.getHealth() < mc.player.getMaxHealth() / 2) {
                Integer soup = InventoryUtils.findItemHotbar(Items.MUSHROOM_STEW);
                if (soup != null) {
                    back = mc.player.getInventory().selected;
                    mc.player.getInventory().selected = soup;
                    KeyMapping.click(mc.options.keyUse.getKey());
                }
            }
        } else {
            mc.player.getInventory().selected = back;
            back = null;
        }
    }
}