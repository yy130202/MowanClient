package client.ui.neo.components;

import client.ui.neo.Colors;
import client.ui.neo.Component;
import client.utils.skia.Ease;
import client.utils.skia.SkiaContext;
import io.github.humbleui.skija.ClipMode;
import io.github.humbleui.skija.Path;
import io.github.humbleui.types.RRect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.LinkedList;
import java.util.List;


public class ScrollViewport extends Component {

    public List<Component> children = new LinkedList<>();
    public Ease hoverAnimation = new Ease();
    public float padding = 10;
    public Ease scrollOffset = new Ease();
    public float maxScrollOffset;
    public float titleHeight;

    public ScrollViewport(float x, float y, float width, float height) {
        super(x, y, width, height);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        hoverAnimation.target = isHovered(mouseX, mouseY) ? 255 : 0;
        hoverAnimation.update();
        scrollOffset.update();

        titleHeight = 0;
        float contentStartY = y + padding + titleHeight;
        float contentHeight = h - padding * 2 - titleHeight;

        float totalContentHeight = 0;
        for (Component child : children) {
            if (child.visible) {
                totalContentHeight += child.h + 4;
            }
        }

        maxScrollOffset = Mth.clamp(totalContentHeight - contentHeight, 0, totalContentHeight - contentHeight);
        scrollOffset.target = Mth.clamp(scrollOffset.target, 0, maxScrollOffset);

        Path path = Path.makeRRect(RRect.makeXYWH(x - 10, y - 2, w + 20, h + 4, Colors.roundRadius));

        SkiaContext.canvas.save();
        SkiaContext.canvas.clipPath(path, ClipMode.INTERSECT, true);

        // 渲染子组件（应用滚动偏移）
        float childY = contentStartY - scrollOffset.current;
        for (Component child : children) {
            if (child.visible) {
                float childBottom = childY + child.h;
                // 只渲染在可见区域内的子组件
                if (childBottom >= y && childY <= y + h) {
                    child.x = x + padding;
                    child.y = childY;
                    child.setClipBounds(y, y + h);
                    child.render(guiGraphics, mouseX, mouseY, partialTick);
                }
                childY += child.h + 4; // 减小子组件间距
            }
        }

        SkiaContext.canvas.restore();
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        // 传递给子组件
        for (Component child : children) {
            if (child.visible) {
                child.mouseClicked(mouseX, mouseY, button);
            }
        }
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        for (Component child : children) {
            if (child.visible) {
                child.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        for (Component child : children) {
            if (child.visible) {
                child.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
            }
        }
    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {

        if (maxScrollOffset > 0) {
            float scrollSpeed = 20;
            scrollOffset.target -= (float) delta * scrollSpeed;
            scrollOffset.target = Mth.clamp(scrollOffset.target, 0, maxScrollOffset);
        }

        for (Component child : children) {
            if (child.visible) {
                child.mouseScrolled(mouseX, mouseY, delta);
            }
        }
    }

    public void addChild(Component child) {
        children.add(child);
        child.x = x + padding;
    }

}