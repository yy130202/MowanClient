package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.CameraManager;
import client.utils.AsyncEntityFilter;
import client.utils.InventoryUtils;
import client.utils.MSTimer;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

public class AutoThrow extends Module {

    public static NumberValue cooldown = new NumberValue("Cooldown (ms)", 500, 100, 2000);
    public static BoolValue offhandMode = new BoolValue("Offhand Mode", false);

    public static BoolValue snowball = new BoolValue("Snowball", true);
    public static BoolValue egg = new BoolValue("Egg", true);
    public static BoolValue rod = new BoolValue("Fishing Rod", false);

    public static MSTimer timer = new MSTimer();

    public static Integer back;
    public static int status;

    public AutoThrow() {
        name = "AutoThrow";
        category = Category.Combat;
        addValues(cooldown, offhandMode, snowball, egg, rod);
    }

    public static boolean offhandHasThrownItem() {
        Minecraft mc = Minecraft.getInstance();

        if (snowball.value && mc.player.getOffhandItem().getItem() == Items.SNOWBALL) return true;
        if (egg.value && mc.player.getOffhandItem().getItem() == Items.EGG) return true;
        if (rod.value && mc.player.getOffhandItem().getItem() == Items.FISHING_ROD) return true;

        return false;
    }

    public static Integer hotbarHasThrownItem() {
        Minecraft mc = Minecraft.getInstance();

        if (snowball.value) {
            Integer find = InventoryUtils.findItemHotbar(Items.SNOWBALL);
            if (find != null) return find;
        }
        if (egg.value) {
            Integer find = InventoryUtils.findItemHotbar(Items.EGG);
            if (find != null) return find;
        }
        if (rod.value) {
            Integer find = InventoryUtils.findItemHotbar(Items.FISHING_ROD);
            if (find != null) return find;
        }

        return null;
    }

    public static void slotBack() {
        Minecraft mc = Minecraft.getInstance();
        if (back != null) {
            mc.player.getInventory().selected = back;
            back = null;
        }
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();

        if (offhandMode.value) {
            if (mc.screen instanceof InventoryScreen) {
                if (mc.player.getOffhandItem().isEmpty()) {
                    Slot thrown = null;
                    if (snowball.value) thrown = InventoryUtils.findItem(Items.SNOWBALL);
                    if (thrown == null) if (egg.value) thrown = InventoryUtils.findItem(Items.EGG);
                    if (thrown == null) if (rod.value) thrown = InventoryUtils.findItem(Items.FISHING_ROD);
                    if (thrown != null) {
                        Slot finalThrown = thrown;
                        mc.execute(() -> {//豆包，神秘问题
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, finalThrown.index, 0, ClickType.PICKUP, mc.player);
                            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, 45, 0, ClickType.PICKUP, mc.player);
                        });
                    }
                }
            }
        }

        if (offhandMode.value) {
            if (!offhandHasThrownItem()) return;
        } else {
            if (hotbarHasThrownItem() == null) return;
        }

        switch (status) {
            case 0 -> {
                if (timer.hasTimePassed(cooldown.value)) {
                    if (AsyncEntityFilter.combatPick != null) {
                        timer.reset();

                        KillAura.aimToEntity(AsyncEntityFilter.combatPick);
                        CameraManager.keep = 1;

                        if (offhandMode.value) {
                            KeyMapping.click(mc.options.keyUse.getKey());
                        } else {
                            Integer slot = hotbarHasThrownItem();
                            if (slot != null) {
                                back = mc.player.getInventory().selected;
                                mc.player.getInventory().selected = slot;
                                KeyMapping.click(mc.options.keyUse.getKey());
                            }
                        }

                        status = 1;
                    }
                }
            }
            case 1 -> {
                if (mc.player.getInventory().getSelected().getItem() == Items.FISHING_ROD) {
                    if (timer.hasTimePassed(cooldown.value / 2)) {
                        slotBack();
                        status = 0;
                    }
                } else {
                    slotBack();
                    status = 0;
                }
            }
        }
    }

    @Override
    public void onEnable() {
        status = 0;
        timer.reset();
    }

    @Override
    public void onDisable() {
        status = 0;
        timer.reset();
        slotBack();
    }
}