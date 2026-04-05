package client.ui.neo.components;

import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Ease;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import client.value.impl.NumberValue;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import static client.ui.neo.Colors.blurRadius;
import static client.ui.neo.Colors.roundRadius;

public class Slider extends Component {

    public NumberValue numberValue;

    public Ease fillAnimation = new Ease();
    public Ease hoverAnimation = new Ease();

    public boolean dragging;

    public float trackHeight = 2.5f;
    public float thumbSize = 10;
    public float trackHorizontalPadding = 5;

    public Slider(float x, float y, float width, NumberValue numberValue) {
        super(x, y, width, 20);
        this.numberValue = numberValue;
        float trackWidth = getTrackWidth();
        float progressWidth = getProgress() * trackWidth;
        this.fillAnimation.current = progressWidth;
        this.fillAnimation.target = progressWidth;
    }

    public float getProgress() {
        if (numberValue.max == numberValue.min) return 0;
        return (numberValue.value - numberValue.min) / (numberValue.max - numberValue.min);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        boolean hovered = isHovered(mouseX, mouseY);

        // 更新动画
        hoverAnimation.target = hovered ? 255 : 0;
        hoverAnimation.update();
        fillAnimation.update();

        float hoverProgress = hoverAnimation.current / 255;
        float trackWidth = getTrackWidth();
        fillAnimation.current = Math.max(0, Math.min(trackWidth, fillAnimation.current));

        float trackX = x + trackHorizontalPadding;
        float trackY = y + 8;
        float valueHeight;
        valueHeight = Fonts.font10.measureText("0").getHeight() + 2;
        float computedHeight = trackHeight + valueHeight + 2;
        this.h = Math.max(computedHeight, thumbSize + 8);


        // 绘制 Track 背景
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(trackX, trackY, trackWidth, trackHeight, roundRadius), Skia.colorToPaint(Colors.sliderTrackBg));

        // 绘制 Fill（纯色）
        float fillWidth = fillAnimation.current;
        if (fillWidth > 0.1f) {
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(trackX, trackY, fillWidth, trackHeight, roundRadius), Skia.colorToPaint(Colors.textSecondary));
        }

        // 计算 Thumb 位置
        float thumbX = trackX + fillAnimation.current - thumbSize / 2f;
        float thumbY = trackY + (trackHeight - thumbSize) / 2f;

        // Hover 或拖拽时放大
        float thumbScale = 1 + (hoverProgress + (dragging ? 0.25f : 0)) * 0.25f;
        float thumbDrawSize = thumbSize * thumbScale;
        float thumbOffset = (thumbDrawSize - thumbSize) / 2f;

        // 绘制 Thumb
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(thumbX - thumbOffset, thumbY - thumbOffset, thumbDrawSize, thumbDrawSize, thumbDrawSize / 2f), Skia.colorToPaint(Colors.sliderThumbBg));

        String valueText = String.format("%.0f", numberValue.value);
        float textWidth = Fonts.font10.measureText(valueText).getWidth();
        float textX = x + w - textWidth;
        float textY = trackY + trackHeight + 2.0f;
        Skia.drawText(valueText, textX, textY, blurRadius, Colors.textSecondary, Fonts.font10);
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = true;
            updateValueFromMouse(mouseX);
        }
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
        }
    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            updateValueFromMouse(mouseX);
        }
    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {

    }

    public void updateValueFromMouse(double mouseX) {
        float trackWidth = getTrackWidth();
        float relativeX = (float) ((mouseX - (x + trackHorizontalPadding)) / trackWidth);
        float progress = Math.max(0.0f, Math.min(1.0f, relativeX));
        float newValue = numberValue.min + progress * (numberValue.max - numberValue.min);
        setValue(snapToStep(newValue));
    }

    public void setValue(float newValue) {
        newValue = Mth.clamp(newValue, numberValue.min, numberValue.max);
        numberValue.value = newValue;
        float trackWidth = getTrackWidth();
        this.fillAnimation.target = getProgress() * trackWidth;
    }

    public void setStep() {
        numberValue.value = snapToStep(numberValue.value);
        float trackWidth = getTrackWidth();
        float progressWidth = getProgress() * trackWidth;
        this.fillAnimation.target = progressWidth;
        this.fillAnimation.current = progressWidth;
    }

    public float snapToStep(float value) {
        float clamped = Math.max(numberValue.min, Math.min(numberValue.max, value));
        float offset = clamped - numberValue.min;
        float steps = Math.round(offset / 0.01f);
        float snapped = numberValue.min + steps * 0.01f;
        return Math.max(numberValue.min, Math.min(numberValue.max, snapped));
    }

    public void setWidth(float width) {
        this.w = width;
        float trackWidth = getTrackWidth();
        float progressWidth = getProgress() * trackWidth;
        this.fillAnimation.current = progressWidth;
        this.fillAnimation.target = progressWidth;
    }

    public float getTrackWidth() {
        return Math.max(0.0f, w - trackHorizontalPadding * 2.0f);
    }
}