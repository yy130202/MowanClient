package client.ui.neo.components;

import client.feature.Module;
import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Ease;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import client.value.impl.BoolValue;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;

import static client.ui.neo.Colors.roundRadius;

public class Toggle extends Component {

    public BoolValue boolValue;
    public Module module;

    public Ease valueAnimation = new Ease();
    public Ease hoverAnimation = new Ease();
    public Ease popAnimation = new Ease();

    public float trackWidth = 25;
    public float trackHeight = 15;
    public float thumbSize = 10;

    public Toggle(float x, float y, Module module) {
        super(x, y, 25, 15);
        this.module = module;
        this.valueAnimation.current = module.enable ? 255 : 0;
        this.valueAnimation.target = module.enable ? 255 : 0;
    }

    public Toggle(float x, float y, BoolValue boolValue) {
        super(x, y, 25, 15);
        this.boolValue = boolValue;
        this.valueAnimation.current = boolValue.value ? 255 : 0;
        this.valueAnimation.target = boolValue.value ? 255 : 0;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        boolean hovered = isHovered(mouseX, mouseY);

        hoverAnimation.target = hovered ? 255 : 0;
        hoverAnimation.update();
        valueAnimation.update();
        popAnimation.update();

        float valueProgress = valueAnimation.current / 255f;
        float hoverProgress = hoverAnimation.current / 255f;
        float popProgress = popAnimation.current / 255f;

        float thumbX = x + 2 + valueProgress * (trackWidth - thumbSize - 4);
        float thumbY = y + (trackHeight - thumbSize) / 2f;

        float popScale = 1 + popProgress * 0.15f;
        float popOffset = (thumbSize * popScale - thumbSize) / 2f;

        Color trackColorOff = Colors.withAlpha(Colors.textTertiary, 0.25f);
        Color trackColorOn = Colors.withAlpha(Colors.textTertiary, 0.75f);
        Color trackColor = Colors.blendColors(trackColorOff, trackColorOn, valueProgress);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, trackWidth, trackHeight, roundRadius), Skia.colorToPaint(trackColor));
        if (valueProgress > 0.01f) {
            Color glowColor = Colors.withAlpha(Colors.textTertiary, 0.25f * valueProgress);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x - 1, y - 1, trackWidth + 2, trackHeight + 2, roundRadius + 1), Skia.colorToPaint(glowColor));
        }

        if (hoverProgress > 0.01f) {
            Color hoverColor = Colors.withAlpha(Colors.textPrimary, hoverProgress * 0.1f);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, trackWidth, trackHeight, roundRadius), Skia.colorToPaint(hoverColor));
        }

        float thumbDrawX = thumbX - popOffset;
        float thumbDrawY = thumbY - popOffset;
        float thumbDrawSize = thumbSize * popScale;

        Color color = Colors.withAlpha(Colors.getColor(0, 0, 0), 0.2f);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(thumbDrawX + 0.5f, thumbDrawY + 1, thumbDrawSize, thumbDrawSize, thumbDrawSize / 2f), Skia.colorToPaint(color));

        Color thumbColor = Colors.getColor(255, 255, 255);
        SkiaContext.canvas.drawRRect(RRect.makeXYWH(thumbDrawX, thumbDrawY, thumbDrawSize, thumbDrawSize, thumbDrawSize / 2f), Skia.colorToPaint(thumbColor));

    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (module != null) {
                module.toggle();
                this.valueAnimation.target = module.enable ? 255 : 0;
            } else {
                boolValue.value = !boolValue.value;
                this.valueAnimation.target = boolValue.value ? 255 : 0;
            }
            this.popAnimation.current = 0;
            this.popAnimation.target = 255;
        }
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {

    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {

    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {

    }
}