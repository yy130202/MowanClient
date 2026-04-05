package client.feature.impl.hud;

import client.event.impl.EventRender2D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.feature.impl.movement.Blink;
import client.utils.skia.Fonts;
import client.utils.skia.SkiaContext;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import net.minecraft.client.Minecraft;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * @author XY
 */
public class InternalHUD extends Module {

    private List<Module> activeModules = new ArrayList<>();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");


    public ModeValue colorMode = new ModeValue("Color", "Rainbow", List.of("Rainbow", "Chroma", "Astolfo"));
    public NumberValue colorSpeed = new NumberValue("ColorSpeed", 1.0f, 0.5f, 1.5f);
    public NumberValue colorSaturation = new NumberValue("Saturation", 50f, 0f, 100f);
    public NumberValue colorBrightness = new NumberValue("Brightness", 100f, 0f, 100f);
    
    public ModeValue posX = new ModeValue("PosX", "Left", List.of("Left", "Right"));
    public ModeValue posY = new ModeValue("PosY", "Top", List.of("Top", "Bottom"));
    public NumberValue offsetX = new NumberValue("OffsetX", 2f, 0f, 255f);
    public NumberValue offsetY = new NumberValue("OffsetY", 2f, 0f, 255f);
    public NumberValue scale = new NumberValue("Scale", 1.0f, 0.5f, 1.5f);
    public NumberValue backgroundAlpha = new NumberValue("Background", 25f, 0f, 100f);
    
    public BoolValue showBar = new BoolValue("Bar", true);
    public BoolValue shadow = new BoolValue("Shadow", true);
    public BoolValue suffixes = new BoolValue("Suffixes", true);
    public BoolValue lowerCase = new BoolValue("LowerCase", false);
    public BoolValue blinkTimer = new BoolValue("BlinkTimer", true);
    public BoolValue watermark = new BoolValue("Watermark", true);
    public BoolValue obsBypass = new BoolValue("OBS-Bypass", false);

    private OverlayWindow overlayWindow;

    public InternalHUD() {
        name = "HUD";
        category = Category.Render;
        addValues(colorMode, colorSpeed, colorSaturation, colorBrightness, 
                  posX, posY, offsetX, offsetY, scale, backgroundAlpha,
                  showBar, shadow, suffixes, lowerCase, blinkTimer, watermark, obsBypass);
    }

    private String getModuleName(Module module) {
        String moduleName = module.name;
        if (this.lowerCase.value) {
            moduleName = moduleName.toLowerCase(Locale.ROOT);
        }
        return moduleName;
    }

    private String getModuleSuffix(Module module) {
        return ""; 
    }

    private float getModuleWidth(Module module) {
        return this.calculateStringWidth(this.getModuleName(module), this.getModuleSuffix(module));
    }

    private float calculateStringWidth(String string, String suffix) {
        float width = Fonts.hudFont.measureText(string).getWidth();
        if (this.suffixes.value && !suffix.isEmpty()) {
            width += 3 + Fonts.hudFont.measureText(suffix).getWidth();
        }
        return width;
    }

    private float getColorCycle(long time, long offset) {
        long speed = (long) (3000.0 / Math.pow(Math.min(Math.max(0.5f, this.colorSpeed.value), 1.5f), 3.0));
        return 1.0f - (float) (Math.abs(time - offset * 300L) % speed) / (float) speed;
    }

    public Color getColor(long time, long offset) {
        Color color = Color.white;
        switch (this.colorMode.value) {
            case "Rainbow":
                color = Color.getHSBColor(this.getColorCycle(time, offset), 1.0f, 1.0f);
                break;
            case "Chroma":
                color = Color.getHSBColor(this.getColorCycle(time / 3L, 0L), 1.0f, 1.0f);
                break;
            case "Astolfo":
                float cycle = this.getColorCycle(time, offset);
                if (cycle % 1.0f < 0.5f) {
                    cycle = 1.0f - cycle % 1.0f;
                }
                color = Color.getHSBColor(cycle, 1.0f, 1.0f);
                break;
        }
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        return Color.getHSBColor(
                hsb[0],
                hsb[1] * (this.colorSaturation.value / 100.0f),
                hsb[2] * (this.colorBrightness.value / 100.0f)
        );
    }

    @Override
    public void onTick(EventTick event) {
        this.activeModules = ModuleManager.modules.stream()
                .filter(module -> module.enable)
                .sorted(Comparator.comparingDouble(this::getModuleWidth).reversed())
                .collect(Collectors.toList());
        
        if (this.obsBypass.value) {
             if (overlayWindow == null) {
                 overlayWindow = new OverlayWindow();
                 overlayWindow.setVisible(true);
             }
             overlayWindow.updatePosition();
             overlayWindow.repaint();
        } else {
             if (overlayWindow != null) {
                 overlayWindow.dispose();
                 overlayWindow = null;
             }
        }
    }

    @Override
    public void onRender2D(EventRender2D event) {
        if (this.obsBypass.value) return;

        SkiaContext.draw(() -> {
            Minecraft mc = Minecraft.getInstance();
            var windowScale = (int) mc.getWindow().getGuiScale();
            SkiaContext.canvas.save();
            SkiaContext.canvas.scale(windowScale, windowScale);
            
            float s = this.scale.value;
            SkiaContext.canvas.scale(s, s);

            float width = mc.getWindow().getGuiScaledWidth() / s;
            float height = mc.getWindow().getGuiScaledHeight() / s;

            try (Paint bgPaint = new Paint(); 
                 Paint mainPaint = new Paint();
                 Paint shadowPaint = new Paint()) {

                float wmHeight = 0;
                if (this.watermark.value) {
                    String wmText = "Mowan" + " | " + mc.getFps() + " FPS | " + LocalTime.now().format(TIME_FORMATTER);
                    if (this.lowerCase.value) wmText = wmText.toLowerCase(Locale.ROOT);
                    
                    float wmX = 4;
                    float wmY = 4;
                    wmHeight = Fonts.font10.getMetrics().getHeight();
                    
                    Color wmColor = getColor(System.currentTimeMillis(), 0);
                    
                    if (this.shadow.value) {
                         shadowPaint.setColor(new Color(0,0,0, 150).getRGB());
                         Rect wmBounds = Fonts.font10.measureText(wmText);
                         SkiaContext.canvas.drawString(wmText, wmX + 0.5f - wmBounds.getLeft(), wmY + 0.5f - wmBounds.getTop(), Fonts.font10, shadowPaint);
                    }
                    mainPaint.setColor(wmColor.getRGB());
                    Rect wmBounds = Fonts.font10.measureText(wmText);
                    SkiaContext.canvas.drawString(wmText, wmX - wmBounds.getLeft(), wmY - wmBounds.getTop(), Fonts.font10, mainPaint);
                }

                float fontHeight = Fonts.hudFont.getMetrics().getHeight();
                float xPos = this.offsetX.value;
                float yPos = this.offsetY.value;
                
                boolean right = this.posX.value.equals("Right");
                boolean bottom = this.posY.value.equals("Bottom");
                
                if (right) {
                    xPos = width - xPos;
                }
                if (bottom) {
                    yPos = height - yPos - fontHeight;
                } else if (this.watermark.value && !right) {
                    yPos += wmHeight + 6; 
                }

                long time = System.currentTimeMillis();
                long offset = 0L;

                for (Module module : this.activeModules) {
                    String name = getModuleName(module);
                    float modWidth = getModuleWidth(module);
                    
                    float drawX = right ? xPos - modWidth : xPos;
                    float drawY = yPos;
                    
                    Color color = getColor(time, offset);
                    mainPaint.setColor(color.getRGB());

                    int bgAlpha = (int) (this.backgroundAlpha.value * 2.55f);

                    if (bgAlpha > 0) {
                        bgPaint.setColor(new Color(0, 0, 0, Math.min(255, Math.max(0, bgAlpha))).getRGB());
                        SkiaContext.canvas.drawRRect(RRect.makeXYWH(
                                drawX - (right ? 2 : 2), 
                                drawY - 2, 
                                modWidth + 4, 
                                fontHeight + 2, 
                                0 
                        ), bgPaint);
                    }
                    
                    if (this.showBar.value) {
                        float barWidth = 1.5f;
                        float barX = right ? drawX + modWidth + 2 : drawX - 2 - barWidth;
                        SkiaContext.canvas.drawRRect(RRect.makeXYWH(
                                barX, 
                                drawY - 2, 
                                barWidth, 
                                fontHeight + 2, 
                                0
                        ), mainPaint);
                    }

                    Rect textBounds = Fonts.hudFont.measureText(name);
                    if (this.shadow.value) {
                        shadowPaint.setColor(new Color(0, 0, 0, 150).getRGB());
                        SkiaContext.canvas.drawString(name, drawX + 0.5f - textBounds.getLeft(), drawY + 0.5f - textBounds.getTop(), Fonts.hudFont, shadowPaint);
                    }
                    SkiaContext.canvas.drawString(name, drawX - textBounds.getLeft(), drawY - textBounds.getTop(), Fonts.hudFont, mainPaint);

                    float step = fontHeight + 2;
                    if (bottom) {
                        yPos -= step;
                    } else {
                        yPos += step;
                    }
                    offset++;
                }

                if (this.blinkTimer.value) {
                     Module blinkMod = ModuleManager.getModule(Blink.class);
                     if (blinkMod != null && blinkMod.enable && !Blink.sends.isEmpty()) {
                         String blinkText = String.valueOf(Blink.sends.size());
                         float bW = Fonts.font10.measureText(blinkText).getWidth();
                         float bX = (width / 2) - (bW / 2);
                         float bY = (height / 2) + 15;
                         
                         mainPaint.setColor(getColor(time, 0).getRGB());
                         Rect bBounds = Fonts.font10.measureText(blinkText);
                         SkiaContext.canvas.drawString(blinkText, bX - bBounds.getLeft(), bY - bBounds.getTop(), Fonts.font10, mainPaint);
                     }
                }
            }

            SkiaContext.canvas.restore();
        });
    }


    private class OverlayWindow extends JWindow {
        public OverlayWindow() {
            setBackground(new Color(0, 0, 0, 0));
            setAlwaysOnTop(true);
            setFocusableWindowState(false);
            setType(Type.UTILITY);
        }

        public void updatePosition() {
             Minecraft mc = Minecraft.getInstance();
             Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
             if (getWidth() != screenSize.width || getHeight() != screenSize.height) {
                 setBounds(0, 0, screenSize.width, screenSize.height);
             }
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            

            g2d.setBackground(new Color(0, 0, 0, 0));
            g2d.clearRect(0, 0, getWidth(), getHeight());

            Minecraft mc = Minecraft.getInstance();

            float s = scale.value;
            g2d.scale(s, s);

            
            float width = getWidth() / s;
            float height = getHeight() / s;


            float wmHeight = 0;
            if (watermark.value) {
                String wmText = "Mowan" + " | " + mc.getFps() + " FPS | " + LocalTime.now().format(TIME_FORMATTER);
                if (lowerCase.value) wmText = wmText.toLowerCase(Locale.ROOT);
                
                float wmX = 4;
                float wmY = 4 + g2d.getFontMetrics().getAscent();
                wmHeight = g2d.getFontMetrics().getHeight();
                
                Color wmColor = getColor(System.currentTimeMillis(), 0);
                
                if (shadow.value) {
                     g2d.setColor(new Color(0,0,0, 150));
                     g2d.drawString(wmText, wmX + 0.5f, wmY + 0.5f);
                }
                g2d.setColor(wmColor);
                g2d.drawString(wmText, wmX, wmY);
            }

            float fontHeight = g2d.getFontMetrics().getHeight();
            float xPos = offsetX.value;
            float yPos = offsetY.value;
            
            boolean right = posX.value.equals("Right");
            boolean bottom = posY.value.equals("Bottom");
            
            if (right) {
                xPos = width - xPos;
            }
            if (bottom) {
                yPos = height - yPos - fontHeight;
            } else if (watermark.value && !right) {
                yPos += wmHeight + 6; 
            }

            long time = System.currentTimeMillis();
            long offset = 0L;

            for (Module module : activeModules) {
                String name = getModuleName(module);
                float modWidth = g2d.getFontMetrics().stringWidth(name);
                if (suffixes.value && !getModuleSuffix(module).isEmpty()) {
                    modWidth += 3 + g2d.getFontMetrics().stringWidth(getModuleSuffix(module));
                }
                
                float drawX = right ? xPos - modWidth : xPos;
                float drawY = yPos;
                float textY = drawY + g2d.getFontMetrics().getAscent();
                
                Color color = getColor(time, offset);
                int bgAlpha = (int) (backgroundAlpha.value * 2.55f);

                if (bgAlpha > 0) {
                    g2d.setColor(new Color(0, 0, 0, Math.min(255, Math.max(0, bgAlpha))));
                    g2d.fillRect((int)(drawX - (right ? 2 : 2)), (int)(drawY - 2), (int)(modWidth + 4), (int)(fontHeight + 2));
                }
                
                if (showBar.value) {
                    float barWidth = 1.5f;
                    float barX = right ? drawX + modWidth + 2 : drawX - 2 - barWidth;
                    g2d.setColor(color);
                    g2d.fillRect((int)barX, (int)(drawY - 2), (int)barWidth, (int)(fontHeight + 2));
                }

                if (shadow.value) {
                    g2d.setColor(new Color(0, 0, 0, 150));
                    g2d.drawString(name, drawX + 0.5f, textY + 0.5f);
                }
                g2d.setColor(color);
                g2d.drawString(name, drawX, textY);

                float step = fontHeight + 2;
                if (bottom) {
                    yPos -= step;
                } else {
                    yPos += step;
                }
                offset++;
            }
        }
    }
}
