package client.feature.impl.hud;

import client.event.impl.EventResize;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.ui.neo.ClickGUI;
import client.utils.Keyboard;
import client.utils.skia.SkiaContext;
import net.minecraft.client.Minecraft;

public class InternalMenu extends Module {

    public InternalMenu() {
        name = "ClickGUI";
        category = Category.Render;
        keyCode = Keyboard.get("RIGHT_SHIFT");
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new ClickGUI()));
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickGUI) {
        } else toggle();
    }

    @Override
    public void toggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickGUI) return;
        super.toggle();
    }

    @Override
    public void onResize(EventResize event) {
        SkiaContext.setup();
    }
}