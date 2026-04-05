package client.feature.impl.inventory;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.ClickManager;
import client.utils.InventoryUtils;
import client.utils.MSTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AutoArmor extends Module {
    public static MSTimer msTimer = new MSTimer();

    public AutoArmor() {
        name = "AutoArmor";
        category = Category.Inventory;
    }

    public static int slotOfArmorType(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 5;
            case CHEST -> 6;
            case LEGS -> 7;
            case FEET -> 8;
            default -> throw new IllegalArgumentException();
        };
    }

    public static void goWearBest(EquipmentSlot armorType) {
        Minecraft mc = Minecraft.getInstance();
        Slot currentWearSlot = mc.player.inventoryMenu.getSlot(slotOfArmorType(armorType));
        ItemStack currentWearStack = currentWearSlot.getItem();
        if (currentWearStack.isEmpty()) {
            Slot bestSlot = InventoryUtils.findSlotByItemStack(InventoryUtils.bestArmor(armorType));
            if (bestSlot != null) {
                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, bestSlot.index, 0, ClickType.QUICK_MOVE, mc.player);
            }
        } else {
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, currentWearSlot.index, 1, ClickType.THROW, mc.player);
        }
    }

    public static boolean wearBestNow(EquipmentSlot armorType) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player.inventoryMenu.getSlot(slotOfArmorType(armorType)).getItem() == InventoryUtils.bestArmor(armorType);
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (msTimer.hasTimePassed(ClickManager.genRandomSlotDelayMS())) {
            msTimer.reset();
        } else return;
        if (mc.screen instanceof InventoryScreen) {
        } else return;
        for (EquipmentSlot armorType : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            if (!wearBestNow(armorType)) {
                goWearBest(armorType);
                return;
            }
        }
    }
}