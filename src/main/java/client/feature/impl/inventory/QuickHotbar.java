package client.feature.impl.inventory;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.ClickManager;
import client.utils.InventoryUtils;
import client.utils.MSTimer;
import client.value.impl.NumberValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class QuickHotbar extends Module {

    public static MSTimer timer = new MSTimer();

    public static NumberValue swordSlot = new NumberValue("Sword Slot", 1, 0, 9);
    public static NumberValue axeSlot = new NumberValue("Axe Slot", 7, 0, 9);
    public static NumberValue pickaxeSlot = new NumberValue("Pickaxe Slot", 8, 0, 9);
    public static NumberValue shovelSlot = new NumberValue("Shovel Slot", 0, 0, 9);
    public static NumberValue blockSlot = new NumberValue("Block Slot", 2, 0, 9);
    public static NumberValue bowSlot = new NumberValue("Bow Slot", 0, 0, 9);
    public static NumberValue crossbowSlot = new NumberValue("Crossbow Slot", 0, 0, 9);
    public static NumberValue gappleSlot = new NumberValue("Gapple Slot", 0, 0, 9);
    public static NumberValue pearlSlot = new NumberValue("Pearl Slot", 9, 0, 9);
    public static NumberValue potionSlot = new NumberValue("Potion Slot", 0, 0, 9);
    public static NumberValue waterBucketSlot = new NumberValue("Water Bucket Slot", 0, 0, 9);
    public static NumberValue rodSlot = new NumberValue("Rod Slot", 0, 0, 9);

    public QuickHotbar() {
        name = "QuickHotbar";
        category = Category.Inventory;
        addValues(swordSlot, axeSlot, pickaxeSlot, shovelSlot, blockSlot, bowSlot, crossbowSlot, gappleSlot, pearlSlot, potionSlot, waterBucketSlot, rodSlot);
    }

    public static Integer toMCSlotIndex(float in) {
        if ((int) in == 0) return null;
        return (int) in - 1;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (timer.hasTimePassed(ClickManager.genRandomSlotDelayMS())) {
            timer.reset();
        } else return;
        if (mc.screen instanceof InventoryScreen) {

            {
                var index = toMCSlotIndex(swordSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestWeapon();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(axeSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestAxe();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(pickaxeSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestPickaxe();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(shovelSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestShovel();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(blockSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestBlock();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(bowSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestBow();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(crossbowSlot.value);
                if (index != null) {
                    var stack = InventoryUtils.bestCrossbow();
                    if (!stack.isEmpty()) {
                        var slot = InventoryUtils.findSlotByItemStack(stack);
                        if (slot != null) {
                            if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                                return;
                            }
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(pearlSlot.value);
                if (index != null) {
                    var slot = InventoryUtils.findItem(Items.ENDER_PEARL);
                    if (slot != null) {
                        if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                            return;
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(gappleSlot.value);
                if (index != null) {
                    var slot = InventoryUtils.findItem(Items.GOLDEN_APPLE);
                    if (slot == null) slot = InventoryUtils.findItem(Items.ENCHANTED_GOLDEN_APPLE);
                    if (slot != null) {
                        if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                            return;
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(potionSlot.value);
                if (index != null) {
                    var slot = InventoryUtils.findItem(Items.SPLASH_POTION);
                    if (slot == null) slot = InventoryUtils.findItem(Items.POTION);
                    if (slot != null) {
                        if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                            return;
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(waterBucketSlot.value);
                if (index != null) {
                    var slot = InventoryUtils.findItem(Items.WATER_BUCKET);
                    if (slot != null) {
                        if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                            return;
                        }
                    }
                }
            }

            {
                var index = toMCSlotIndex(rodSlot.value);
                if (index != null) {
                    var slot = InventoryUtils.findItem(Items.FISHING_ROD);
                    if (slot != null) {
                        if (slot != mc.player.inventoryMenu.getSlot(36 + index)) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot.index, index, ClickType.SWAP, mc.player);
                        }
                    }
                }
            }
        }
    }
}