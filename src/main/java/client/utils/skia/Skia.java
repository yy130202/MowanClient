package client.utils.skia;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;

import java.awt.Color;

public class Skia {

    public static void drawShadow(float x, float y, float width, float height, float radius, float blurRadius, Color color) {
        SkiaContext.canvas.save();
        // 必须手动关闭 native 资源，否则会爆内存/句柄
        try (Paint paint = colorToPaint(color);
             ImageFilter filter = ImageFilter.makeBlur(blurRadius, blurRadius, FilterTileMode.DECAL);
             Path path = Path.makeRRect(RRect.makeXYWH(x, y, width, height, radius))) {

            paint.setImageFilter(filter);
            SkiaContext.canvas.clipPath(path, ClipMode.DIFFERENCE, true);
            SkiaContext.canvas.drawRRect(RRect.makeXYWH(x, y, width, height, radius), paint);
        }
        SkiaContext.canvas.restore();
    }

    public static void drawText(String text, float x, float y, float blurRadius, Color color, Font font) {
        try (Paint paint = colorToPaint(color);
             ImageFilter filter = ImageFilter.makeBlur(blurRadius, blurRadius, FilterTileMode.DECAL);
             Paint textPaint = colorToPaint(color)) { // 文本本体的 Paint 也要 close

            paint.setImageFilter(filter);
            Rect bounds = font.measureText(text);
            SkiaContext.canvas.drawString(text, x - bounds.getLeft(), y - bounds.getTop(), font, paint);//glow blur shadow
            SkiaContext.canvas.drawString(text, x - bounds.getLeft(), y - bounds.getTop(), font, textPaint);//text
        }
    }

    public static Paint colorToPaint(Color color) {
        Paint paint = new Paint();
        paint.setARGB(color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue());
        return paint;
    }
}