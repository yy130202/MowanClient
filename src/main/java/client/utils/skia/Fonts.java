package client.utils.skia;

import client.utils.StackTraceGrabber;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMgr;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.Typeface;

import javax.swing.*;

public class Fonts {

    public static Font font10;
    public static Font font10Bold;
    public static Font hudFont;
    public static Font hudFontBold;

    static {
        init();
    }

    public static void init() {
        try {
            // 尝试使用系统字体，避免直接读取文件导致的路径问题
            // Try to use system font to avoid path issues
            // 优先使用 Microsoft YaHei 以支持中文
            Typeface typeface = FontMgr.getDefault().matchFamilyStyle("Microsoft YaHei", FontStyle.NORMAL);
            if (typeface == null) {
                typeface = FontMgr.getDefault().matchFamilyStyle("SimHei", FontStyle.NORMAL);
            }
            if (typeface == null) {
                typeface = FontMgr.getDefault().matchFamilyStyle("Arial Unicode MS", FontStyle.NORMAL);
            }
            if (typeface == null) {
                // 如果找不到中文字体，使用默认字体
                // If Chinese font not found, use default
                typeface = FontMgr.getDefault().matchFamilyStyle(null, FontStyle.NORMAL);
            }
            
            if (typeface != null) {
                font10 = new Font(typeface, 10);
            } else {
                // 极度降级情况
                throw new RuntimeException("Failed to initialize any Skija font.");
            }

            Typeface boldTypeface = FontMgr.getDefault().matchFamilyStyle("Microsoft YaHei", FontStyle.BOLD);
            if (boldTypeface == null) boldTypeface = FontMgr.getDefault().matchFamilyStyle(null, FontStyle.BOLD);
            if (boldTypeface == null) boldTypeface = typeface;
            font10Bold = new Font(boldTypeface, 10);

            // HUD 专用字体
            Typeface hudTypeface = FontMgr.getDefault().matchFamilyStyle("Segoe UI", FontStyle.NORMAL);
            if (hudTypeface == null) hudTypeface = FontMgr.getDefault().matchFamilyStyle("Verdana", FontStyle.NORMAL);
            if (hudTypeface == null) hudTypeface = typeface;
            hudFont = new Font(hudTypeface, 9); // 稍微小一点，更精致
            
            Typeface hudBoldTypeface = FontMgr.getDefault().matchFamilyStyle("Segoe UI", FontStyle.BOLD);
            if (hudBoldTypeface == null) hudBoldTypeface = FontMgr.getDefault().matchFamilyStyle("Verdana", FontStyle.BOLD);
            if (hudBoldTypeface == null) hudBoldTypeface = boldTypeface != null ? boldTypeface : hudTypeface;
            hudFontBold = new Font(hudBoldTypeface, 9);

        } catch (Throwable t) {
            t.printStackTrace(); // 打印到控制台/日志
            JOptionPane.showMessageDialog(null, "Font Init Failed: " + StackTraceGrabber.grab(t));
            // 抛出异常以终止启动，或者初始化一个空对象防止后续 NPE（虽然 Font 方法会报错）
            throw new RuntimeException(t);
        }
    }
}
