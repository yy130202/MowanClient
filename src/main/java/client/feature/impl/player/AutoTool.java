package client.feature.impl.player;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AutoTool extends Module {
    public static BoolValue needShift = new BoolValue("NeedShift", true);
    public static BoolValue switchBack = new BoolValue("SwitchBack", true);
    public static Integer back;

    public AutoTool() {
        name = "AutoTool";
        category = Category.Player;
        addValues(needShift, switchBack);
    }

    public static ItemStack fastestToolHotbar(BlockState blockState) {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);

            float compare = getItemDestroySpeed(stack, blockState);
            if (compare > score) {
                score = compare;
                best = stack;
            }
        }

        return best;
    }

    public static float getItemDestroySpeed(ItemStack itemStack, BlockState blockState) {
        float baseSpeed = itemStack.getDestroySpeed(blockState);
        int enchantLevel = 1 + EnchantmentHelper.getTagEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, itemStack);
        return baseSpeed * enchantLevel;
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

        if (!mc.gameMode.isDestroying() && switchBack.value && back != null) {
            mc.player.getInventory().selected = back;
            back = null;
            return;
        }

        if (needShift.value && !mc.options.keyShift.isDown()) return;

        if (mc.gameMode.isDestroying() && mc.hitResult instanceof BlockHitResult hitResult) {

            if (switchBack.value && back == null) back = mc.player.getInventory().selected;

            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.isEmpty()) continue;
                if (stack == fastestToolHotbar(mc.level.getBlockState(hitResult.getBlockPos()))) {
                    mc.player.getInventory().selected = i;
                }
            }
        }
    }
}