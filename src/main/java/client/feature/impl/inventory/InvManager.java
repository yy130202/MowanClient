package client.feature.impl.inventory;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.feature.impl.misc.ClickManager;
import client.utils.InventoryUtils;
import client.utils.MSTimer;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * @author XY
 * @author 手淫
 * https://minecraft.wiki/w/Java_Edition_protocol/Inventory
 */
public class InvManager extends Module {
    public static MSTimer msTimer = new MSTimer();
    public static NumberValue totalBlocks = new NumberValue("Total Blocks Stack", 2, 1, 9);
    public static NumberValue totalThrowable = new NumberValue("Total Throwable Stack", 2, 1, 9);
    public static NumberValue totalWaterBucket = new NumberValue("Total Water Bucket", 2, 1, 9);

    public InvManager() {
        name = "InvManager";
        category = Category.Inventory;
        addValues(totalBlocks, totalThrowable, totalWaterBucket);
    }

    @Override
    public void onDisable() {
        ModuleManager.getModule(QuickHotbar.class).disable();
    }

    @Override
    public void onEnable() {
        ModuleManager.getModule(QuickHotbar.class).enable();
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (msTimer.hasTimePassed(ClickManager.genRandomSlotDelayMS())) {
            msTimer.reset();
            if (mc.screen instanceof InventoryScreen) {
                for (Slot slot : mc.player.inventoryMenu.slots) {
                    ItemStack itemStack = slot.getItem();
                    if (itemStack.isEmpty()) continue;

                    if (slot.container instanceof Inventory) {
                        if (!InventoryUtils.keepThisItem(itemStack)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, 1, ClickType.THROW, mc.player);
                            break;
                        }
                    }
                }
            }
        }
    }
}