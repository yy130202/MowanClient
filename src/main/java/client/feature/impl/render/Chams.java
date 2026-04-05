package client.feature.impl.render;

import client.event.impl.EventEntityChamsAfter;
import client.event.impl.EventEntityChamsPre;
import client.feature.Category;
import client.feature.Module;
import com.mojang.blaze3d.systems.RenderSystem;

/**
 * @author CCBlueX
 */
public class Chams extends Module {
    public static boolean wtf;//我不知道这个是拿来干嘛的，但是水影也干了

    public Chams() {
        name = "Chams";
        category = Category.Render;
    }

    @Override
    public void onEntityChamsPre(EventEntityChamsPre event) {
        if (!wtf) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(1f, -1000000);
            wtf = true;
        }
    }

    @Override
    public void onEntityChamsAfter(EventEntityChamsAfter event) {
        if (wtf) {
            RenderSystem.polygonOffset(1f, 1000000);//这个1000000是试出来的值，尽量不要动，不然背对着你的贴图会画在最上面
            RenderSystem.disablePolygonOffset();
            wtf = false;
        }
    }
}