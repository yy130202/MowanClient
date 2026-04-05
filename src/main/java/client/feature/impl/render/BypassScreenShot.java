package client.feature.impl.render;

import client.event.impl.EventScreenShot;
import client.feature.Category;
import client.feature.Module;
import com.mojang.blaze3d.platform.NativeImage;

public class BypassScreenShot extends Module {
    public BypassScreenShot() {
        name = "BypassScreenShot";
        category = Category.Render;
        toggle();
    }

    @Override
    public void onScreenShot(EventScreenShot event) {
        event.nativeImage = new NativeImage(0, 0, false);
    }
}