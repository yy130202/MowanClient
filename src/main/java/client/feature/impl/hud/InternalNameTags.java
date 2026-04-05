package client.feature.impl.hud;

import client.event.impl.EventRender2D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.utils.AsyncEntityFilter;
import client.utils.WorldToScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec2;

import java.util.HashMap;

/**
 * @author 手淫
 */
public class InternalNameTags extends Module {

    public static HashMap<LivingEntity, HashMap<Item, ItemStack>> shownItem = new HashMap<>();

    public InternalNameTags() {
        name = "RPGNameTags";
        category = Category.Render;
    }

    public static int getColor(Entity entity) {
        int r = 0, g = 0, b = 64;
        if (entity instanceof LivingEntity le) {
            float percent = le.getHealth() / le.getMaxHealth();
            percent = Mth.clamp(percent, 0, 1);
            r = (int) (255 * (1 - percent));
            g = (int) (255 * percent);
        }
        return FastColor.ARGB32.color(255, r, g, b);
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player.tickCount < 20) {
            shownItem.clear();
            return;
        }
        if (mc.player.tickCount % 20 == 0) {
            for (Entity entity : AsyncEntityFilter.render) {
                if (entity instanceof Player player) {
                    shownItem.putIfAbsent(player, new HashMap<>());
                    var shown = shownItem.get(player);
                    shown.putIfAbsent(player.getItemBySlot(EquipmentSlot.HEAD).getItem(), player.getItemBySlot(EquipmentSlot.HEAD));
                    shown.putIfAbsent(player.getItemBySlot(EquipmentSlot.CHEST).getItem(), player.getItemBySlot(EquipmentSlot.CHEST));
                    shown.putIfAbsent(player.getItemBySlot(EquipmentSlot.LEGS).getItem(), player.getItemBySlot(EquipmentSlot.LEGS));
                    shown.putIfAbsent(player.getItemBySlot(EquipmentSlot.FEET).getItem(), player.getItemBySlot(EquipmentSlot.FEET));
                    shown.putIfAbsent(player.getItemBySlot(EquipmentSlot.HEAD).getItem(), player.getItemBySlot(EquipmentSlot.HEAD));
                    shown.putIfAbsent(player.getMainHandItem().getItem(), player.getMainHandItem());
                    shown.putIfAbsent(player.getOffhandItem().getItem(), player.getOffhandItem());
                }
            }
        }
    }

    @Override
    public void onEnable() {
        WorldToScreen.init();
    }

    @Override
    public void onDisable() {
        shownItem.clear();
    }

    @Override
    public void onRender2D(EventRender2D event) {
        Minecraft mc = Minecraft.getInstance();

        int lineHeight = 8;
        for (Entity entity : AsyncEntityFilter.render) {
            Vec2 toScreen = WorldToScreen.worldToScreen(entity.getEyePosition(mc.getFrameTime()));
            if (toScreen == null) continue;
            int toScreenX = (int) toScreen.x;
            int toScreenY = (int) toScreen.y;

            String name1 = ChatFormatting.stripFormatting(entity.getName().getString());
            event.guiGraphics.drawString(mc.font, name1, toScreenX, toScreenY - lineHeight, getColor(entity));

            if (entity instanceof Player player) {
                if (shownItem.containsKey(player)) {
                    var shown = shownItem.get(player);
                    int offset = 0;
                    for (ItemStack itemStack : shown.values()) {
                        if (itemStack.isEmpty()) continue;//我没想到空气也是一个物品啊

                        int itemStartX = toScreenX + 16 * offset;
                        int itemStartY = toScreenY;

                        event.guiGraphics.renderItem(itemStack, itemStartX, itemStartY);
                        event.guiGraphics.renderItemDecorations(mc.font, itemStack, itemStartX, itemStartY);

                        int mouseX = (int) mc.mouseHandler.xpos() / (int) mc.getWindow().getGuiScale();
                        int mouseY = (int) mc.mouseHandler.ypos() / (int) mc.getWindow().getGuiScale();
                        if (mouseX > itemStartX && mouseX < itemStartX + 16) {
                            if (mouseY > itemStartY && mouseY < itemStartY + 16) {
                                event.guiGraphics.renderComponentTooltip(mc.font, itemStack.getTooltipLines(mc.player, TooltipFlag.ADVANCED), mouseX, mouseY);
                            }
                        }

                        offset++;
                    }
                }

                int i = 0;
                for (MobEffectInstance effect : player.getActiveEffects()) {
                    String formatted = "%s %d %d".formatted(effect.getEffect().getDisplayName().getString(), effect.getAmplifier() + 1, effect.getDuration() / 20);
                    event.guiGraphics.drawString(mc.font, formatted, toScreenX, toScreenY + 16 + lineHeight * i, effect.getEffect().getColor());
                    i++;
                }
            }
        }
    }
}