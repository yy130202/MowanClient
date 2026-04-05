package client.ui.neo.components;

import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.ui.swing.BindScreen;
import client.utils.Keyboard;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class SettingItem extends Component {
    public Component control;

    public float itemHeight = 20;
    public float labelWidth = 120;
    public float controlWidth = 150;
    public float labelSpacing = 5;
    public float rightPadding = 5;

    public SettingItem(float x, float y, float width, Component control) {
        super(x, y, width, 24);
        this.control = control;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        this.h = itemHeight;

        float labelArea = Math.min(labelWidth, w * 0.5f);
        float maxLabelArea = Math.max(labelArea - 4, 0);
        float controlStartX = x + labelArea + labelSpacing;
        float usableWidth = Math.max(w - (controlStartX - x) - rightPadding, 50);
        float effectiveControlWidth = Math.min(controlWidth, usableWidth);

        if (control != null) {
            float minWidth;
            if (control instanceof Slider) {
                minWidth = 90;
            } else if (control instanceof Dropdown) {
                minWidth = 50;
            } else {
                minWidth = 60;
            }
            if (effectiveControlWidth < minWidth) {
                effectiveControlWidth = Math.min(minWidth, usableWidth);
            }

            float intrinsicWidth;
            if (control.w > 0) {
                intrinsicWidth = control.w;
            } else {
                intrinsicWidth = minWidth;
            }
            float controlWidthToUse = control instanceof Toggle ? intrinsicWidth : effectiveControlWidth;
            float controlX = x + w - rightPadding - controlWidthToUse;
            float controlY = y + (itemHeight - control.h) / 2f;

            control.x = controlX;
            control.y = controlY;

            if (control instanceof Toggle) {
            } else {
                control.w = controlWidthToUse;
            }
        }

        float labelX = x + 4;
        String text = control instanceof Slider slider ? slider.numberValue.name : control instanceof Dropdown dropdown ? dropdown.modeValue.name : control instanceof Toggle toggle ? toggle.module != null ? toggle.module.getDisplayName() : toggle.boolValue != null ? toggle.boolValue.name : "wtf?" : "wtf2";
        float tw = Fonts.font10.measureText(text).getWidth();
        float labelHeight = Fonts.font10.measureText(text).getHeight();
        float labelY = y + (itemHeight - labelHeight) / 2f;

        Skia.drawText(text, labelX, labelY, Colors.blurRadius, Colors.textPrimary, Fonts.font10);
        if (control instanceof Toggle it) {
            if (it.module != null && it.module.keyCode != 0) {
                Skia.drawText("Bind:" + Keyboard.get(it.module.keyCode), x + tw + 15, labelY, Colors.blurRadius, Colors.textTertiary, Fonts.font10);
            }
        }


        if (control != null) {
            control.render(guiGraphics, mouseX, mouseY, partialTick);
        }

    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        updateControlPosition();
        control.mouseClicked(mouseX, mouseY, button);
        if (control instanceof Toggle it && button == 2) {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                mc.setScreen(new BindScreen(it.module));
            });
        }
    }

    // 将 render 中的位置计算逻辑提取出来
    public void updateControlPosition() {
        float labelArea = Math.min(labelWidth, w * 0.5f);
        float controlStartX = x + labelArea + labelSpacing;
        float usableWidth = Math.max(w - (controlStartX - x) - rightPadding, 50);
        float effectiveControlWidth = Math.min(controlWidth, usableWidth);

        if (control != null) {
            // ... 复用 render 中的宽度限制逻辑 ...
            float minWidth;
            if (control instanceof Slider) minWidth = 90;
            else if (control instanceof Dropdown) minWidth = 50;
            else minWidth = 60;

            if (effectiveControlWidth < minWidth) effectiveControlWidth = Math.min(minWidth, usableWidth);

            boolean shouldStretch = !(control instanceof Toggle);
            float intrinsicWidth = control.w > 0 ? control.w : minWidth;
            float controlWidthToUse = shouldStretch ? effectiveControlWidth : intrinsicWidth;

            // 更新坐标
            control.x = x + w - rightPadding - controlWidthToUse;
            control.y = y + (itemHeight - control.h) / 2f;

            if (shouldStretch) control.w = controlWidthToUse;
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible) {
            return;
        }

        if (isHovered(mouseX, mouseY)) {
            onMouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        if (control != null) {
            control.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (control != null) {
            control.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {

    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        // 使用itemHeight来检查鼠标是否悬停在组件上，而不是使用h属性
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + itemHeight;
    }


}