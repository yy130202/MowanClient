package client.ui.neo.components;

import client.feature.Category;
import client.ui.neo.ClickGUI;
import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import net.minecraft.client.gui.GuiGraphics;

import java.util.LinkedList;
import java.util.List;

import static client.ui.neo.Colors.blurRadius;

public class Sidebar extends Component {
    public static String logoText;
    public static String title;
    public static String subtitle;

    public static SidebarItem selectedItem;
    public static List<SidebarItem> items = new LinkedList<>();

    public static float padding = 5;
    public static float logoOffsetX = 10;
    public static float logoOffsetY = 10;

    public Sidebar(float x, float y, float width, float height, String logoText, String title, String subtitle) {
        this(x, y, width, height);
        Sidebar.logoText = logoText;
        Sidebar.title = title;
        Sidebar.subtitle = subtitle;
    }

    public Sidebar(float x, float y, float width, float height) {
        super(x, y, width, height);

        items.clear();
        for (Category category : Category.values()) {
            boolean selected = ClickGUI.selectedCategory == category;
            SidebarItem item = new SidebarItem(0, 0, 0, 0, category);
            items.add(item);

            if (selected) {
                selectedItem = item;
            }
        }
    }

    public static float getLogoH() {
        return Fonts.font10.measureText(logoText).getHeight();
    }

    public static float getSubtitleH() {
        return Fonts.font10.measureText(subtitle).getHeight() + 2;
    }

    public static float getSubY(float currentY) {
        return getLogoY(currentY) + getTitleH() + 2;
    }

    public static float getTitleH() {
        return Fonts.font10.measureText(title).getHeight();
    }

    public static float getLogoY(float currentY) {
        return currentY + logoOffsetY;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        float currentY = y + padding;

        currentY = renderHeader(currentY);

        for (SidebarItem item : items) {
            item.x = x + padding;
            item.y = currentY;
            item.w = w - padding * 2;
            item.h = 20;
            item.render(guiGraphics, mouseX, mouseY, partialTick);
            currentY += 20;
        }
    }

    public float renderHeader(float currentY) {
        Skia.drawText(logoText, getLogoX(), getLogoY(currentY), blurRadius, Colors.textPrimary, Fonts.font10);
        Skia.drawText(title, getTitleX(), getLogoY(currentY), blurRadius, Colors.textSecondary, Fonts.font10);
        Skia.drawText(subtitle, getTitleX(), getSubY(currentY), blurRadius, Colors.textTertiary, Fonts.font10);
        return currentY + logoOffsetY + getTitleH() + getSubtitleH() + 8;
    }

    public float getTitleX() {
        return getLogoX() + Fonts.font10.measureText(logoText).getWidth() + 8;
    }

    public float getLogoX() {
        return x + padding + logoOffsetX;
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        for (SidebarItem item : items) {
            item.mouseClicked(mouseX, mouseY, button);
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