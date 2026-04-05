package client.ui.neo;

import net.minecraft.util.Mth;

import java.awt.*;

public class Colors {

    public static Color textPrimary = getColor(255, 255);
    public static Color textSecondary = getColor(180, 180);
    public static Color textTertiary = getColor(140, 140);
    
    // Darker, cleaner track
    public static Color sliderTrackBg = getColor(45, 45, 45);
    // Accent color for thumb (Soft Blue)
    public static Color sliderThumbBg = new Color(100, 149, 237);

    // Smaller radius for cleaner look
    public static int roundRadius = 6;
    public static float blurRadius = 2.5f;

    // Darker background
    public static Color background = getColor(25, 25, 25);
    public static Color shadowColor = new Color(0, 0, 0, 150);
    public static Color lightRect = getColor(255, 255, 255, 15);

    public static Color getColor(Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    public static Color getColor(int brightness) {
        return getColor(brightness, brightness, brightness, 255);
    }

    public static Color getColor(int brightness, int alpha) {
        return getColor(brightness, brightness, brightness, alpha);
    }

    public static Color getColor(int red, int green, int blue) {
        return getColor(red, green, blue, 255);
    }

    public static Color getColor(int red, int green, int blue, int alpha) {
        return new Color(red, green, blue, alpha);
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color withAlpha(Color color, float alpha) {
        return getColor(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 255));
    }

    public static Color blendColors(Color c1, Color c2, float ratio) {
        ratio = Mth.clamp(ratio, 0, 1);
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        int a = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * ratio);
        return new Color(r, g, b, a);
    }
}
