package client.ui.neo.components;

import client.feature.Category;
import client.ui.neo.ClickGUI;
import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Ease;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;

import static client.ui.neo.Colors.blurRadius;

public class SidebarItem extends Component {
    public Category category;

    public Ease hoverAnimation = new Ease();
    public Ease selectAnimation = new Ease();

    public SidebarItem(float x, float y, float width, float height, Category category) {
        super(x, y, width, height);
        this.category = category;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        hoverAnimation.target = isHovered(mouseX, mouseY) ? 255 : 0;
        hoverAnimation.update();
        selectAnimation.target = category == ClickGUI.selectedCategory ? 255 : 0;
        selectAnimation.update();

        float hoverProgress = hoverAnimation.current / 255f;
        float selectProgress = selectAnimation.current / 255f;

        float finalHoverAlpha = hoverProgress * (1f - selectProgress * 0.75f);

        if (selectProgress > 0) {
            Color selectedBgColor = Colors.withAlpha(Colors.textPrimary, selectProgress * 0.01f);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, w, h, 8), Skia.colorToPaint(selectedBgColor));
        }

        if (finalHoverAlpha > 0) {
            Color hoverBgColor = Colors.withAlpha(Colors.textPrimary, finalHoverAlpha * 0.01f);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, w, h, 6.0f), Skia.colorToPaint(hoverBgColor));
        }

        float iconX = x + 8;
        float iconH = Fonts.font10.measureText(category.displayName.substring(0, 1)).getHeight();
        float iconY = y + h / 2f - iconH / 2f;
        Color iconColor = Colors.blendColors(
                Colors.textTertiary,
                Colors.textPrimary,
                selectProgress
        );
        Skia.drawText(category.displayName.substring(0, 1), iconX, iconY, blurRadius, iconColor, Fonts.font10);

        float textX = x + 25;
        float textH = Fonts.font10.measureText(category.displayName).getHeight();
        float textY = y + h / 2f - textH / 2f;
        Color textColor = Colors.blendColors(
                Colors.textTertiary,
                Colors.textPrimary,
                selectProgress
        );
        Skia.drawText(category.displayName, textX, textY, blurRadius, textColor, Fonts.font10);
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            ClickGUI.selectedCategory = category;
            ClickGUI.createModuleGridCard();

            Sidebar.selectedItem = this;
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