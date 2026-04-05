package client.feature.impl.combat;

import client.event.impl.EventAfterAttack;
import client.feature.Category;
import client.feature.Module;
import client.utils.InventoryUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;

public class AutoWeapon extends Module {

    public AutoWeapon() {
        name = "AutoWeapon";
        category = Category.Combat;
    }

    public static ItemStack bestWeaponHotbar() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);

            if (stack.getItem() instanceof SwordItem) {
                float compare = InventoryUtils.weaponScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    @Override
    public void onAfterAttack(EventAfterAttack event) {
        Minecraft mc = Minecraft.getInstance();

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            if (stack == bestWeaponHotbar()) {
                mc.player.getInventory().selected = i;
            }
        }
    }
}