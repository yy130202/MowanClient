package client.ui.neo.components;

import client.feature.Module;
import client.ui.neo.Component;
import net.minecraft.client.gui.GuiGraphics;

import java.util.LinkedList;
import java.util.List;

public class ModuleGrid extends Component {

    public List<Module> modules;
    public List<PanelPlacement> placements = new LinkedList<>();
    public float columnSpacing = 20;
    public float rowSpacing;
    public float columnWidth;

    public ModuleGrid(float x, float y, float width, List<Module> modules) {
        super(x, y, width, 0);
        this.modules = modules;
        relayout();
    }

    public void relayout() {
        placements.clear();

        columnWidth = (w - columnSpacing) / 2f;
        rowSpacing = 25; // 增加行间距，确保模块之间有足够的空间，避免重叠

        float leftColumnHeight = 0;
        float rightColumnHeight = 0;

        for (Module module : modules) {
            // 计算模块面板的高度，默认高度为40，展开时会根据设置项数量增加
            ModulePanel panel = new ModulePanel(0, 0, columnWidth, module);
            PanelPlacement placement = new PanelPlacement(panel);

            if (leftColumnHeight <= rightColumnHeight) {
                placement.offsetX = 0.0f;
                placement.offsetY = leftColumnHeight;
                // 使用固定高度，避免布局混乱
                leftColumnHeight += 40 + rowSpacing;
            } else {
                placement.offsetX = columnWidth + columnSpacing / 2f;
                placement.offsetY = rightColumnHeight;
                // 使用固定高度，避免布局混乱
                rightColumnHeight += 40 + rowSpacing;
            }

            placements.add(placement);
        }

        this.h = Math.max(leftColumnHeight, rightColumnHeight);

        // 按照列和行排序，确保布局整齐
        placements.sort((a, b) -> {
            if (a.offsetX == b.offsetX) {
                return Float.compare(a.offsetY, b.offsetY);
            }
            return Float.compare(a.offsetX, b.offsetX);
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;

        float cullingMargin = 100; // 增加裁剪边距，确保展开的模块能完整显示
        float visibleTop = Float.isFinite(clipTop) ? clipTop - cullingMargin : Float.NEGATIVE_INFINITY;
        float visibleBottom = Float.isFinite(clipBottom) ? clipBottom + cullingMargin : Float.POSITIVE_INFINITY;

        // 重新计算布局，考虑展开的模块
        float currentLeftY = 0;
        float currentRightY = 0;
        
        for (PanelPlacement placement : placements) {
            ModulePanel panel = placement.panel;
            
            // 根据模块是否展开计算实际高度
            float titleHeight = panel.getTitleHeight();
            // 使用与ModulePanel一致的默认高度50
            float minHeaderHeight = 50;
            float headerHeight = Math.max(titleHeight + panel.blockPadding * 2, minHeaderHeight);
            float panelHeight = panel.expanded ? headerHeight + panel.bodyHeight : headerHeight;
            
            // 更新位置
            if (placement.offsetX == 0) {
                // 左列
                panel.x = x + placement.offsetX;
                panel.y = y + currentLeftY;
                currentLeftY += panelHeight + rowSpacing;
            } else {
                // 右列
                panel.x = x + placement.offsetX;
                panel.y = y + currentRightY;
                currentRightY += panelHeight + rowSpacing;
            }
            
            panel.setClipBounds(clipTop, clipBottom);

            float panelBottom = panel.y + panelHeight;
            if (panelBottom < visibleTop || panel.y > visibleBottom) {
                continue;
            }
            panel.render(g, mouseX, mouseY, partialTick);
        }
        
        // 更新总高度
        this.h = Math.max(currentLeftY, currentRightY);
    }

    public void passToChildren(MouseHandler handler) {
        for (PanelPlacement placement : placements) {
            ModulePanel panel = placement.panel;

            panel.x = this.x + placement.offsetX;
            panel.y = this.y + placement.offsetY;

            handler.handle(panel);
        }
    }

    @Override
    public void onMouseClicked(double mouseX, double mouseY, int button) {
        passToChildren(panel -> panel.mouseClicked(mouseX, mouseY, button));
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        passToChildren(panel -> panel.mouseReleased(mouseX, mouseY, button));
    }

    @Override
    public void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        passToChildren(panel -> panel.mouseDragged(mouseX, mouseY, button, deltaX, deltaY));
    }

    @Override
    public void onMouseScrolled(double mouseX, double mouseY, double delta) {
        passToChildren(panel -> panel.mouseScrolled(mouseX, mouseY, delta));
    }

    @FunctionalInterface
    public interface MouseHandler {
        void handle(ModulePanel panel);
    }

    public static class PanelPlacement {
        public ModulePanel panel;
        public float offsetX;
        public float offsetY;

        public PanelPlacement(ModulePanel panel) {
            this.panel = panel;
        }
    }
}