package client.ui.swing;

import client.feature.Module;
import client.utils.Keyboard;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.*;

public class BindScreen extends Screen {
    public Module module;

    public BindScreen(Module module) {
        super(Component.empty());
        this.module = module;
        this.minecraft = Minecraft.getInstance();//神秘勿删
    }

    @Override
    public void render(GuiGraphics guiGraphics, int x, int y, float tick) {
        Minecraft mc = Minecraft.getInstance();
        Window mcWindow = mc.getWindow();
        var mcw = mcWindow.getGuiScaledWidth();
        var mch = mcWindow.getGuiScaledHeight();
        renderBackground(guiGraphics);
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.scale(4, 4, 1);
        guiGraphics.drawCenteredString(mc.font, "Press...", mcw / 2 / 4, mch / 2 / 4, Color.white.getRGB());
        pose.popPose();
        super.render(guiGraphics, x, y, tick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == Keyboard.get("ESCAPE")) {
            this.module.keyCode = 0;
        } else {
            this.module.keyCode = keyCode;
        }
        this.onClose();
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
