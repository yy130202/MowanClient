package client.feature.impl.player;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.InventoryUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

public class MidClickPearl extends Module {
    public static Integer back;

    public MidClickPearl() {
        name = "MidClickPearl";
        category = Category.Player;
    }

    @Override
    public void onDisable() {
        back = null;
    }

    @Override
    public void onEnable() {
        back = null;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyPickItem.isDown() && back == null) {
            Integer itemHotbar = InventoryUtils.findItemHotbar(Items.ENDER_PEARL);
            if (itemHotbar != null) {
                back = mc.player.getInventory().selected;
                mc.player.getInventory().selected = itemHotbar;
                KeyMapping.click(mc.options.keyUse.getKey());
            }
        }
        if (!mc.options.keyPickItem.isDown() && back != null) {
            mc.player.getInventory().selected = back;
            back = null;
        }
    }
}