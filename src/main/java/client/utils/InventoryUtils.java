package client.utils;

import client.feature.impl.inventory.InvManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.FallingBlock;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * @author 手淫
 * https://minecraft.wiki/w/Java_Edition_protocol/Inventory
 * 优先用Slot，Slot=ItemStack+Item+ItemStack的索引
 */
public class InventoryUtils {
    public static Slot findSlotByItemStack(ItemStack itemStack) {
        Minecraft mc = Minecraft.getInstance();

        for (Slot slot : mc.player.containerMenu.slots) {
            if (slot.getItem() == itemStack) {
                return slot;
            }
        }

        return null;
    }

    public static List<ItemStack> dupItemFinder() {
        List<ItemStack> result = new LinkedList<>();

        Map<Item, ItemStack> record = new HashMap<>();

        Minecraft mc = Minecraft.getInstance();

        for (Slot slot : mc.player.containerMenu.slots) {
            ItemStack stack = slot.getItem();
            Item item = stack.getItem();
            if (stack.isEmpty()) continue;
            if (stack.isEnchanted()) continue;//bug found by 豆包, apply hotfix

            if (record.containsKey(item)) {
                result.add(stack);
            } else {
                record.put(item, stack);
            }
        }

        return result;
    }

    public static int totalThrowable() {
        Minecraft mc = Minecraft.getInstance();
        int result = 0;

        for (Slot slot : mc.player.inventoryMenu.slots) {
            ItemStack itemStack = slot.getItem();
            if (itemStack.isEmpty()) continue;

            if (itemStack.getItem() instanceof SnowballItem || itemStack.getItem() instanceof EggItem) {
                result += itemStack.getCount();
            }
        }

        return result;
    }

    public static int totalGoodBlocks() {
        Minecraft mc = Minecraft.getInstance();
        int result = 0;

        for (Slot slot : mc.player.inventoryMenu.slots) {
            ItemStack itemStack = slot.getItem();
            if (itemStack.isEmpty()) continue;

            if (isGoodBlockItem(itemStack)) {
                result += itemStack.getCount();
            }
        }

        return result;
    }

    public static int totalWaterBucket() {
        Minecraft mc = Minecraft.getInstance();
        int result = 0;

        for (Slot slot : mc.player.inventoryMenu.slots) {
            ItemStack itemStack = slot.getItem();
            if (itemStack.isEmpty()) continue;

            if (itemStack.getItem() == Items.WATER_BUCKET) {
                result += itemStack.getCount();
            }
        }

        return result;
    }

    public static boolean keepThisItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) return false;
        if (whitelistItem(itemStack.getItem())) return true;
        if (blacklistItem(itemStack.getItem())) return false;
        if (itemStack.getItem() instanceof SwordItem && itemStack != InventoryUtils.bestWeapon()) return false;
        if (itemStack.getItem() instanceof AxeItem && itemStack != InventoryUtils.bestAxe()) return false;
        if (itemStack.getItem() instanceof PickaxeItem && itemStack != InventoryUtils.bestPickaxe()) return false;
        if (itemStack.getItem() instanceof ShovelItem && itemStack != InventoryUtils.bestShovel()) return false;
        if (itemStack.getItem() instanceof HoeItem && itemStack != InventoryUtils.bestHoe()) return false;
        if (itemStack.getItem() instanceof BowItem && itemStack != InventoryUtils.bestBow()) return false;
        if (itemStack.getItem() instanceof CrossbowItem && itemStack != InventoryUtils.bestCrossbow()) return false;
        if (itemStack.getItem() instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == EquipmentSlot.HEAD && itemStack != InventoryUtils.bestArmor(EquipmentSlot.HEAD))
            return false;
        if (itemStack.getItem() instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == EquipmentSlot.CHEST && itemStack != InventoryUtils.bestArmor(EquipmentSlot.CHEST))
            return false;
        if (itemStack.getItem() instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == EquipmentSlot.LEGS && itemStack != InventoryUtils.bestArmor(EquipmentSlot.LEGS))
            return false;
        if (itemStack.getItem() instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == EquipmentSlot.FEET && itemStack != InventoryUtils.bestArmor(EquipmentSlot.FEET))
            return false;
        if (itemStack.getItem() instanceof BlockItem && !isGoodBlockItem(itemStack)) return false;
        if (itemStack.getItem() instanceof BlockItem)
            return totalGoodBlocks() <= InvManager.totalBlocks.value * 64;
        if (itemStack.getItem() instanceof SnowballItem || itemStack.getItem() instanceof EggItem)
            return totalThrowable() <= InvManager.totalThrowable.value * 16;
        if (itemStack.getItem() == Items.WATER_BUCKET)
            return totalWaterBucket() <= InvManager.totalWaterBucket.value;
        return !dupItemFinder().contains(itemStack);
    }

    public static boolean whitelistItem(Item item) {
        if (item == Items.ENCHANTED_GOLDEN_APPLE) return true;
        if (item == Items.TOTEM_OF_UNDYING) return true;
        if (item == Items.GOLDEN_APPLE) return true;

        if (item == Items.ENDER_PEARL) return true;
        if (item == Items.CHORUS_FRUIT) return true;

        if (item instanceof ArrowItem) return true;
        if (item instanceof PotionItem) return true;
        if (item instanceof EnchantedBookItem) return true;
        if (item instanceof SmithingTemplateItem) return true;
        return false;
    }

    public static boolean blacklistItem(Item item) {
        if (item == Items.CARROT_ON_A_STICK) return true;
        if (item == Items.WARPED_FUNGUS_ON_A_STICK) return true;
        if (item == Items.RAIL) return true;
        if (item == Items.POWERED_RAIL) return true;
        if (item == Items.DETECTOR_RAIL) return true;
        if (item == Items.ACTIVATOR_RAIL) return true;
        if (item == Items.MINECART) return true;
        if (item == Items.HOPPER_MINECART) return true;
        if (item == Items.CHEST_MINECART) return true;
        if (item == Items.FURNACE_MINECART) return true;
        if (item == Items.TNT_MINECART) return true;
        if (item == Items.GOAT_HORN) return true;

        if (item == Items.LEATHER_HORSE_ARMOR) return true;
        if (item == Items.IRON_HORSE_ARMOR) return true;
        if (item == Items.GOLDEN_HORSE_ARMOR) return true;
        if (item == Items.DIAMOND_HORSE_ARMOR) return true;

        if (item == Items.POISONOUS_POTATO) return true;
        if (item == Items.ROTTEN_FLESH) return true;
        if (item == Items.SPIDER_EYE) return true;

        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            if (tab.getIconItem().getItem() == Items.IRON_INGOT) {
                for (ItemStack displayItem : tab.getDisplayItems()) {
                    if (displayItem.getItem() == item) return true;
                }
            }
        }
        return false;
    }

    public static ItemStack bestBlock() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (isGoodBlockItem(stack)) {
                float compare = stack.getCount();
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static ItemStack bestBow() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof BowItem) {
                float compare = bowScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static float bowScore(ItemStack stack) {
        float score = 0;

        if (stack.getItem() instanceof BowItem) {
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack);
        }

        return score;
    }

    public static ItemStack bestCrossbow() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof CrossbowItem) {
                float compare = crossbowScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static float crossbowScore(ItemStack stack) {
        float score = 0;

        if (stack.getItem() instanceof CrossbowItem) {
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.QUICK_CHARGE, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.MULTISHOT, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.PIERCING, stack);
        }

        return score;
    }


    public static ItemStack bestAxe() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof AxeItem) {
                float compare = toolScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static ItemStack bestPickaxe() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof PickaxeItem) {
                float compare = toolScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static ItemStack bestShovel() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof ShovelItem) {
                float compare = toolScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static ItemStack bestHoe() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof HoeItem) {
                float compare = toolScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static float toolScore(ItemStack stack) {
        float score = 0;
        Item item = stack.getItem();
        if (item instanceof DiggerItem diggerItem) {
            score += diggerItem.getTier().getSpeed();
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, stack);
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.SHARPNESS, stack);
        }
        return score;
    }

    public static ItemStack bestWeapon() {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        var slots = new LinkedList<Slot>();
        for (int i = 36; i < 45; i++) {
            slots.add(mc.player.inventoryMenu.getSlot(i));
        }
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof SwordItem) {
                float compare = weaponScore(stack);
                if (compare > score) {
                    score = compare;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static float weaponScore(ItemStack stack) {
        float score = 0;

        for (var modifier : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
            score += modifier.getAmount();
        }

        score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.SHARPNESS, stack);

        return score;
    }

    //盔甲额外遍历盔甲槽
    public static ItemStack bestArmor(EquipmentSlot armorType) {
        float score = 0;
        ItemStack best = ItemStack.EMPTY;

        Minecraft mc = Minecraft.getInstance();

        LinkedList<Slot> slots = new LinkedList<>();
        slots.add(mc.player.inventoryMenu.getSlot(5));
        slots.add(mc.player.inventoryMenu.getSlot(6));
        slots.add(mc.player.inventoryMenu.getSlot(7));
        slots.add(mc.player.inventoryMenu.getSlot(8));
        slots.addAll(mc.player.containerMenu.slots);
        for (Slot slot : slots) {
            ItemStack stack = slot.getItem();

            if (stack.getItem() instanceof ArmorItem armor) {
                if (armor.getEquipmentSlot() == armorType) {
                    float compare = armorScore(stack);
                    if (compare > score) {
                        score = compare;
                        best = stack;
                    }
                }
            }
        }

        return best;
    }

    public static float armorScore(ItemStack stack) {
        float score = 0;

        if (stack.getItem() instanceof ArmorItem armorItem) {
            score += armorItem.getDefense();
            score += armorItem.getToughness();
            score += EnchantmentHelper.getTagEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, stack);
        }

        return score;
    }

    public static Slot findItem(Item item) {
        Minecraft mc = Minecraft.getInstance();

        for (Slot slot : mc.player.containerMenu.slots) {
            ItemStack itemStack = slot.getItem();
            if (itemStack.getItem() == item) {
                return slot;
            }
        }

        return null;
    }

    public static Integer findItemHotbar(Item item) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).getItem() == item) return i;
        }
        return null;
    }

    public static boolean isGoodBlockItem(ItemStack itemStack) {
        if (itemStack.getItem() instanceof BlockItem it) {
            if (it.getBlock() instanceof FallingBlock) {
            } else {
                if (it.getBlock().defaultBlockState().isSolid()) {
                    return itemStack.getCount() >= 8;
                }
            }
        }
        return false;
    }
}