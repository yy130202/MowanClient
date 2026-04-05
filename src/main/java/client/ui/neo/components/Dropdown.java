package client.ui.neo.components;

import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Ease;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import client.value.impl.ModeValue;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;

import static client.ui.neo.Colors.*;

public class Dropdown extends Component {
    public static Dropdown dropdown;
    public static Color hover = getColor(250, 250);
    public static float optionHeight = 15;
    public static float menuGap = 5;
    public static float textPadding = 10;
    public ModeValue modeValue;
    public boolean isOpen;

    public Ease openAnimation = new Ease();
    public Ease hoverAnimation = new Ease();

    public Dropdown(float x, float y, float width, float height, ModeValue modeValue) {
        super(x, y, width, height);
        this.modeValue = modeValue;
    }

    public static void renderOpenMenus(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (dropdown != null)
            dropdown.renderMenuLayer(g, mouseX, mouseY, partialTick);
    }

    public static void interceptGlobalClick(double mouseX, double mouseY, int button) {
        if (dropdown != null && dropdown.isOpen) {
            dropdown.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;

        hoverAnimation.target = hovered ? 100 : 0;
        hoverAnimation.update();
        openAnimation.update();

        float hoverProgress = hoverAnimation.current / 100f;
        float openProgress = openAnimation.current / 255f;

        if (isOverButton(mouseX, mouseY)) openAnimation.target = 255;
        else openAnimation.target = 0;

        SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, w, h, roundRadius), Skia.colorToPaint(lightRect));
        Skia.drawShadow(x, y, w, h, blurRadius, roundRadius, shadowColor);
        if (hoverProgress > 0.001f || isOverButton(mouseX, mouseY)) {
            Color overlayColor = Colors.withAlpha(lightRect, lightRect.getAlpha() * openProgress / 255f);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, w, h, roundRadius), Skia.colorToPaint(overlayColor));
        }


        String displayText = modeValue.value;
        float textX = x + textPadding;
        float textH = Fonts.font10.measureText(displayText).getHeight();
        float textY = y + h / 2f - textH / 2f;
        Skia.drawText(displayText, textX, textY, blurRadius, Colors.textPrimary, Fonts.font10);

    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            boolean overButton = isOverButton(mouseX, mouseY);
            if (overButton) {
                // 直接切换到下一个模式，而不是打开菜单
                modeValue.nextMode();
            }
        }
    }

    private boolean isOverButton(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {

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

    public void setSelectedValue(String value) {
        if (modeValue.modes.contains(value)) {
            modeValue.value = value;
        }
    }

    public void toggleOpen() {
        if (isOpen) {
            closeDropdown();
        } else {
            openDropdown();
        }
    }

    public void openDropdown() {
        if (dropdown != null && dropdown != this) {
            dropdown.closeDropdown();
        }
        isOpen = true;
        dropdown = this;
        openAnimation.target = 255;
    }

    public void closeDropdown() {
        isOpen = false;
        if (dropdown == this) {
            dropdown = null;
        }
        openAnimation.target = 0.0f;
    }

    public boolean isPointInsideMenu(double mouseX, double mouseY) {
        float menuY = getMenuY();
        float menuHeight = optionHeight * modeValue.modes.size();
        return mouseX >= x && mouseX <= x + w && mouseY >= menuY && mouseY <= menuY + menuHeight;
    }

    public float getMenuY() {
        return y + h + menuGap;
    }

    public void renderMenuLayer(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (!isOpen || modeValue.modes.isEmpty()) return;
        float openProgress = openAnimation.current / 255.0f;
        float menuY = getMenuY();
        float menuHeight = optionHeight * modeValue.modes.size();

        SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, menuY, w, menuHeight, roundRadius), Skia.colorToPaint(background));
        Skia.drawShadow(x, menuY, w, menuHeight, roundRadius, blurRadius, shadowColor);

        for (int i = 0; i < modeValue.modes.size(); i++) {
            float optionY = menuY + i * optionHeight;
            boolean hovered = mouseX >= x && mouseX <= x + w &&
                    mouseY >= optionY && mouseY <= optionY + optionHeight;
            boolean selected = modeValue.modes.get(i).equals(modeValue.value);

            if (selected || hovered) {
                float highlightRadius = Math.max(roundRadius - 2.0f, 1.0f);
                SkiaContext.canvas.drawRRect(RRect.makeXYWH(x + 2, optionY + 2, w - 4, optionHeight - 4, highlightRadius), Skia.colorToPaint(background));
                Skia.drawShadow(x + 2, optionY + 2, w - 4, optionHeight - 4,
                        highlightRadius, roundRadius, hover);
            }

            float textH = Fonts.font10.measureText(modeValue.modes.get(i)).getHeight();
            float textY = optionY + optionHeight / 2.0f - textH / 2.0f;
            Color c = Colors.withAlpha(Colors.textPrimary, openProgress);
            Skia.drawText(modeValue.modes.get(i), x + textPadding, textY, blurRadius, c, Fonts.font10);
        }
    }
}