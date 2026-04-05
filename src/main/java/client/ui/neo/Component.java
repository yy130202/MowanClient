package client.ui.neo;

import net.minecraft.client.gui.GuiGraphics;

public abstract class Component {
    public float x, y, w, h;
    public boolean visible = true;
    public float clipTop = Float.NEGATIVE_INFINITY;
    public float clipBottom = Float.POSITIVE_INFINITY;

    public Component(float x, float y, float w, float h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public abstract void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick);

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (visible && isHovered(mouseX, mouseY)) {
            onMouseClicked(mouseX, mouseY, button);
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (visible) {
            onMouseReleased(mouseX, mouseY, button);
        }
    }

    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (visible) {
            onMouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    public void mouseScrolled(double mouseX, double mouseY, double delta) {
        if (visible && isHovered(mouseX, mouseY)) {
            onMouseScrolled(mouseX, mouseY, delta);
        }
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    public void setClipBounds(float top, float bottom) {
        this.clipTop = top;
        this.clipBottom = bottom;
    }

    public abstract void onMouseClicked(double mouseX, double mouseY, int button);

    public abstract void onMouseReleased(double mouseX, double mouseY, int button);

    public abstract void onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY);

    public abstract void onMouseScrolled(double mouseX, double mouseY, double delta);
}