package client.ui.neo.components;

import client.feature.Module;
import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import client.value.Value;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;

import java.util.LinkedList;
import java.util.List;

import static client.ui.neo.Colors.*;

public class ModulePanel extends Component {
    public static float sliderMaxWidth = 75;
    public static float dropdownMaxWidth = 75;

    public Module module;
    public List<SettingItem> settingItems = new LinkedList<>();

    public float blockPadding = 5;
    public float bodyHeight = 0;

    public ModulePanel(float x, float y, float width, Module module) {
        super(x, y, width, 0);
        this.module = module;
        buildItems();
    }

    public void buildItems() {
        settingItems.clear();

        float innerWidth = Math.max(80, w - blockPadding * 2);

        Toggle moduleToggle = new Toggle(0, 0, module);

        SettingItem enabledItem = new SettingItem(0, 0, innerWidth, moduleToggle);

        float enabledLabelWidth = Math.min(innerWidth * 0.5f, 125);
        enabledItem.labelWidth = enabledLabelWidth;

        enabledItem.controlWidth = Math.max(innerWidth - enabledLabelWidth - 8, 80);
        settingItems.add(enabledItem);

        moduleToggle.valueAnimation.target = moduleToggle.module.enable ? 255 : 0;
        moduleToggle.popAnimation.current = 0;
        moduleToggle.popAnimation.target = 255;

        for (Value<?> value : module.values) {

            Component control = createControl(innerWidth, value);

            SettingItem item = new SettingItem(0, 0, innerWidth, control);

            float computedLabelWidth = Math.min(innerWidth * 0.5f, 100);
            item.labelWidth = computedLabelWidth;

            float available = Math.max(innerWidth - computedLabelWidth - 8, 72);
            if (control instanceof Slider) {
                item.controlWidth = Math.min(available, sliderMaxWidth);
            } else if (control instanceof Dropdown) {
                item.controlWidth = Math.min(available, dropdownMaxWidth);
            } else {
                item.controlWidth = available;
            }
            settingItems.add(item);
        }

        bodyHeight = blockPadding * 2;
        for (int i = 0; i < settingItems.size(); i++) {
            bodyHeight += settingItems.get(i).itemHeight;
            if (i < settingItems.size() - 1) {
                bodyHeight += 0;
            }
        }

        h = getTitleHeight() + 0 + bodyHeight;

    }

    public Component createControl(float innerWidth, Value<?> value) {
        if (value instanceof BoolValue it) {
            Toggle toggle = new Toggle(0, 0, it);

            toggle.valueAnimation.target = toggle.boolValue.value ? 255 : 0;
            toggle.popAnimation.current = 0;
            toggle.popAnimation.target = 255;

            return toggle;
        }

        if (value instanceof NumberValue it) {
            float sliderWidth = Math.min(innerWidth * 0.25f, sliderMaxWidth);
            Slider slider = new Slider(0, 0, sliderWidth, it);
            slider.setStep();
            slider.setValue(it.value);
            return slider;
        }

        if (value instanceof ModeValue it) {
            float dropdownWidth = Math.min(innerWidth * 0.25f, dropdownMaxWidth);
            Dropdown dropdown = new Dropdown(0, 0, dropdownWidth, 20, it);
            dropdown.setSelectedValue(it.value);
            return dropdown;
        }

        return null;
    }

    public float getTitleHeight() {
        return Fonts.font10.measureText(module.getDisplayName()).getHeight();
    }

    public void layoutItems() {
        float currentY = y + getTitleHeight() + 0 + blockPadding;
        float startX = x + blockPadding;
        float innerWidth = Math.max(90, w - blockPadding * 2);

        for (SettingItem item : settingItems) {
            item.x = startX;
            item.y = currentY;
            item.w = innerWidth;
            currentY += item.itemHeight + 0;
        }
    }

    public boolean expanded = false;

    public float toggleX;
    public float toggleY;
    public float toggleWidth = 25;
    public float toggleHeight = 15;

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        float titleHeight = getTitleHeight();
        float minHeaderHeight = 50;
        float headerHeight = Math.max(titleHeight + blockPadding * 2, minHeaderHeight);
        float totalHeight = expanded ? headerHeight + bodyHeight : headerHeight;

        float cornerRadius = 15;
        
        Skia.drawShadow(x, y, w, totalHeight, cornerRadius, Colors.blurRadius, shadowColor);
        
        java.awt.Color backgroundColor = expanded ? Colors.withAlpha(java.awt.Color.GRAY, 0.9f) : Colors.withAlpha(background, 0.9f);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, w, totalHeight, cornerRadius), Skia.colorToPaint(backgroundColor));
        
        toggleX = x + w - blockPadding * 2 - toggleWidth;
        toggleY = y + (headerHeight - toggleHeight) / 2;
        
        float textX = x + blockPadding * 2;
        float textY = y + blockPadding + (titleHeight - Fonts.font10.getSize()) / 2;
        float maxTextWidth = toggleX - textX - blockPadding;
        String displayName = module.getDisplayName();
        if (Fonts.font10.measureText(displayName).getWidth() > maxTextWidth) {
            while (Fonts.font10.measureText(displayName + "...").getWidth() > maxTextWidth && displayName.length() > 0) {
                displayName = displayName.substring(0, displayName.length() - 1);
            }
            displayName += "...";
        }
        Skia.drawText(displayName, textX, textY, 0, textPrimary, Fonts.font10);
        
        drawToggleButton(guiGraphics, mouseX, mouseY, partialTick);
        
        if (expanded) {
            updateLayoutItems();
            
            float itemCullMargin = 24;
            float visibleTop = Float.isFinite(clipTop) ? clipTop - itemCullMargin : Float.NEGATIVE_INFINITY;
            float visibleBottom = Float.isFinite(clipBottom) ? clipBottom + itemCullMargin : Float.POSITIVE_INFINITY;

            for (int i = 0; i < settingItems.size(); i++) {
                SettingItem item = settingItems.get(i);
                item.setClipBounds(clipTop, clipBottom);
                float itemTop = item.y;
                float itemBottom = itemTop + item.itemHeight;
                if (itemBottom < visibleTop || itemTop > visibleBottom) {
                    continue;
                }
                item.render(guiGraphics, mouseX, mouseY, partialTick);
            }
        }
    }

    public void updateLayoutItems() {
        float titleHeight = getTitleHeight();
        float minHeaderHeight = 50;
        float headerHeight = Math.max(titleHeight + blockPadding * 2, minHeaderHeight);
        float currentY = y + headerHeight;
        float startX = x + blockPadding;
        float innerWidth = Math.max(90, w - blockPadding * 2);

        for (SettingItem item : settingItems) {
            item.x = startX;
            item.y = currentY;
            item.w = innerWidth;
            currentY += item.itemHeight;
        }
    }

    public void drawToggleButton(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        boolean enabled = module.enable;
        float currentToggleX = x + w - blockPadding * 2 - toggleWidth;
        float currentToggleY = y + (Math.max(getTitleHeight() + blockPadding * 2, 50) - toggleHeight) / 2;
        boolean hovered = mouseX >= currentToggleX && mouseX <= currentToggleX + toggleWidth && mouseY >= currentToggleY && mouseY <= currentToggleY + toggleHeight;
        
        java.awt.Color trackColor = hovered ? Colors.withAlpha(java.awt.Color.GRAY, 0.8f) : Colors.withAlpha(java.awt.Color.GRAY, 0.6f);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(currentToggleX, currentToggleY, toggleWidth, toggleHeight, 7), Skia.colorToPaint(trackColor));
        
        float thumbSize = 10;
        float thumbX = currentToggleX + 2 + (enabled ? toggleWidth - thumbSize - 4 : 0);
        float thumbY = currentToggleY + (toggleHeight - thumbSize) / 2;
        java.awt.Color thumbColor = enabled ? Colors.withAlpha(java.awt.Color.GREEN, 0.9f) : Colors.withAlpha(java.awt.Color.WHITE, 0.9f);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(thumbX, thumbY, thumbSize, thumbSize, 5), Skia.colorToPaint(thumbColor));
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        float titleHeight = getTitleHeight();
        float minHeaderHeight = 50;
        float headerHeight = Math.max(titleHeight + blockPadding * 2, minHeaderHeight);
        float totalHeight = expanded ? headerHeight + bodyHeight : headerHeight;
        
        // 检查是否点击了模块头部区域
        if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + headerHeight) {
            float currentToggleX = x + w - blockPadding * 2 - toggleWidth;
            float currentToggleY = y + (headerHeight - toggleHeight) / 2;
            
            // 检查是否点击了开关按钮
            if (mouseX >= currentToggleX && mouseX <= currentToggleX + toggleWidth && mouseY >= currentToggleY && mouseY <= currentToggleY + toggleHeight) {
                if (button == 0) {
                    module.toggle();
                    
                    for (SettingItem item : settingItems) {
                        if (item.control instanceof Toggle toggle && toggle.module == module) {
                            toggle.valueAnimation.target = module.enable ? 255 : 0;
                            break;
                        }
                    }
                }
                return;
            }
            
            // 检查是否点击了模块头部的其他区域
            if (button == 0) {
                module.toggle();
                
                for (SettingItem item : settingItems) {
                    if (item.control instanceof Toggle toggle && toggle.module == module) {
                        toggle.valueAnimation.target = module.enable ? 255 : 0;
                        break;
                    }
                }
            } else if (button == 1) {
                expanded = !expanded;
                bodyHeight = blockPadding * 2;
                for (int i = 0; i < settingItems.size(); i++) {
                    bodyHeight += settingItems.get(i).itemHeight;
                }
                System.out.println("Right click detected, expanded: " + expanded);
            } else if (button == 2) {
                System.out.println("Middle click to adjust keybind for " + module.name);
            }
            return;
        }
        
        // 检查是否点击了模块的设置区域
        if (expanded && mouseX >= x && mouseX <= x + w && mouseY >= y + headerHeight && mouseY <= y + totalHeight) {
            updateLayoutItems();
            
            // 找到被点击的SettingItem
            SettingItem clickedItem = null;
            for (SettingItem item : settingItems) {
                if (item.isHovered(mouseX, mouseY)) {
                    clickedItem = item;
                    break;
                }
            }
            
            // 如果找到了被点击的SettingItem，处理点击事件
            if (clickedItem != null) {
                clickedItem.mouseClicked(mouseX, mouseY, button);
            }
        }
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            updateLayoutItems();

            for (SettingItem item : settingItems) {
                item.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expanded) {
            updateLayoutItems();
            for (SettingItem item : settingItems) {
                item.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
            }
        }
    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {
        if (expanded) {
            for (SettingItem item : settingItems) {
                item.mouseScrolled(mouseX, mouseY, delta);
            }
        }
    }
}
