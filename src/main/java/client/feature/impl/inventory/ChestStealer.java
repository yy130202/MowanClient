package client.feature.impl.inventory;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.ClickManager;
import client.utils.InventoryUtils;
import client.utils.MSTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ChestStealer extends Module {
    public static MSTimer msTimer = new MSTimer();

    public ChestStealer() {
        name = "ChestStealer";
        category = Category.Inventory;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (msTimer.hasTimePassed(ClickManager.genRandomSlotDelayMS())) {
            msTimer.reset();
        } else return;
        if (mc.screen instanceof InventoryScreen) return;
        if (mc.screen instanceof CreativeModeInventoryScreen) return;
        if (mc.screen instanceof AbstractContainerScreen<?>) {
            for (Slot slot : mc.player.containerMenu.slots) {
                ItemStack itemStack = slot.getItem();
                if (itemStack.isEmpty()) continue;

                if (slot.container instanceof Inventory) {//豆包
                } else {
                    if (InventoryUtils.keepThisItem(itemStack)) {
                        mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slot.index, 0, ClickType.QUICK_MOVE, mc.player);
                        return;
                    }
                }
            }
            mc.player.closeContainer();
        }
    }
}