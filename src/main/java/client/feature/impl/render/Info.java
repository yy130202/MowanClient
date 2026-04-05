package client.feature.impl.render;

import client.event.impl.EventRender2D;
import client.feature.Category;
import client.feature.Module;
import client.utils.skia.Fonts;
import client.utils.skia.SkiaContext;
import io.github.humbleui.skija.Paint;
import net.minecraft.client.Minecraft;

import java.awt.Color;

public class Info extends Module {

    private final String[] messages = {
        "Mowan热注入",
        "私人热注入，写着自己玩的，你要发布也无所谓，反正不关我事",
        "可以发给信任的朋友一起玩",
        "你要是提交我就跑路自己玩😀"
    };

    public Info() {
        name = "Info";
        category = Category.Render;
    }

    @Override
    public void onRender2D(EventRender2D event) {
        if (Minecraft.getInstance().options.hideGui) return;

        float screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        float y = screenHeight - (messages.length * (Fonts.font10.getMetrics().getHeight() + 2)) - 2;
        float x = 2;

        Paint paint = new Paint();
        paint.setColor(Color.RED.getRGB());

        for (String msg : messages) {
            Paint shadowPaint = new Paint();
            shadowPaint.setColor(Color.BLACK.getRGB());
            SkiaContext.canvas.drawString(msg, x + 0.5f, y + 0.5f - Fonts.font10.measureText(msg).getTop(), Fonts.font10, shadowPaint);

            SkiaContext.canvas.drawString(msg, x, y - Fonts.font10.measureText(msg).getTop(), Fonts.font10, paint);
            
            y += Fonts.font10.getMetrics().getHeight() + 2;
        }
    }
}
