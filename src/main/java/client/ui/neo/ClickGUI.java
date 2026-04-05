package client.ui.neo;

import client.feature.Category;
import client.feature.ModuleManager;
import client.ui.neo.components.Dropdown;
import client.ui.neo.components.ModuleGrid;
import client.ui.neo.components.ScrollViewport;
import client.ui.neo.components.Sidebar;
import client.utils.skia.Fonts;
import client.utils.skia.Skia;
import client.utils.skia.SkiaContext;
import io.github.humbleui.types.RRect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

import static client.ui.neo.Colors.*;

/**
 * @author 玖弦
 * @author 手淫
 * 转载保留作者
 * 真的累死我了
 */
public class ClickGUI extends Screen {
    public static float sidebarWidth = 100;
    public static float headerHeight = 25;

    public static float contentTopMargin = 5;
    public static float contentBottomMargin = 5;
    public static float contentVerticalPadding = 5;
    public static float contentRightPadding = 5;

    public static float windowX;
    public static float windowY;
    public static float windowWidth = 600;
    public static float windowHeight = 300;

    public static float iconSize = 20;

    public static Sidebar sidebar;
    public static Category selectedCategory = Category.Combat;
    public static ScrollViewport scrollViewport;

    public static boolean dragging;
    public static float dragStartX;
    public static float dragStartY;

    public ClickGUI() {
        super(Component.empty());

        sidebar = new Sidebar(windowX, windowY, sidebarWidth, windowHeight, "Mowan", "build:" + "2026.02.23", "");

        createModuleGridCard();
    }

    public static void createModuleGridCard() {
        float cardX = getContentStartX();
        float cardY = getContentStartY();
        float cardWidth = getContentWidth();
        float cardHeight = getContentHeight();

        scrollViewport = new ScrollViewport(cardX, cardY, cardWidth, cardHeight);
        scrollViewport.addChild(new ModuleGrid(0, 0, cardWidth, ModuleManager.getModules(selectedCategory)));
    }

    public static float getContentStartX() {
        return windowX + sidebarWidth;
    }

    public static float getContentStartY() {
        return windowY + headerHeight + contentVerticalPadding + contentTopMargin;
    }

    public static float getContentWidth() {
        return windowWidth - sidebarWidth - contentRightPadding;
    }

    public static float getContentHeight() {
        return windowHeight - headerHeight - contentVerticalPadding * 2 - contentTopMargin - contentBottomMargin;
    }

    public static float getTextY() {
        return getIconY() + (iconSize - Fonts.font10.getSize()) / 2f;
    }

    public static float getTextX() {
        return getIconX() + iconSize + 8;
    }

    public static float getIconY() {
        return windowY + windowHeight - iconSize - 16;
    }

    public static float getIconX() {
        return windowX + 16;
    }

    public static void dispatchToCards(Consumer<ScrollViewport> handler) {
        handler.accept(scrollViewport);
    }

    public static boolean isInWindowHeader(double mouseX, double mouseY) {
        return mouseX >= windowX && mouseX <= windowX + windowWidth && mouseY >= windowY && mouseY <= windowY + headerHeight;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        SkiaContext.draw(() -> {
            Minecraft mc = Minecraft.getInstance();

            SkiaContext.canvas.save();

            var scale = (int) mc.getWindow().getGuiScale();
            SkiaContext.canvas.scale(scale, scale);

            Skia.drawShadow(windowX, windowY, windowWidth, windowHeight, roundRadius, blurRadius, shadowColor);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(windowX, windowY, windowWidth, windowHeight, roundRadius), Skia.colorToPaint(background));

            sidebar.render(g, mouseX, mouseY, partialTick);

            scrollViewport.render(g, mouseX, mouseY, partialTick);

            Dropdown.renderOpenMenus(g, mouseX, mouseY, partialTick);

            SkiaContext.canvas.restore();
        });
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInWindowHeader(mouseX, mouseY)) {
            dragging = true;
            dragStartX = (float) (mouseX - windowX);
            dragStartY = (float) (mouseY - windowY);
        }

        Dropdown.interceptGlobalClick(mouseX, mouseY, button);

        sidebar.mouseClicked(mouseX, mouseY, button);

        dispatchToCards(c -> c.mouseClicked(mouseX, mouseY, button));

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }

        sidebar.mouseReleased(mouseX, mouseY, button);

        dispatchToCards(c -> c.mouseReleased(mouseX, mouseY, button));

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {

            windowX = (float) mouseX - dragStartX;
            windowY = (float) mouseY - dragStartY;

            sidebar.x = windowX;
            sidebar.y = windowY;

            scrollViewport.x = getContentStartX();
            scrollViewport.y = getContentStartY();
            scrollViewport.w = getContentWidth();
            scrollViewport.h = getContentHeight();

            return true;
        }

        dispatchToCards(c -> c.mouseDragged(mouseX, mouseY, button, deltaX, deltaY));

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        dispatchToCards(c -> c.mouseScrolled(mouseX, mouseY, delta));
        return super.mouseScrolled(mouseX, mouseY, delta);
    }
}