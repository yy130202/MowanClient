package client.feature.impl.hud;

import client.event.impl.EventRender2D;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.utils.skia.Fonts;
import client.utils.skia.SkiaContext;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.util.*;
import java.util.stream.Collectors;


public class ModernHUD extends Module {

    private final ModeValue sortMode = new ModeValue("Sort", "Biggest", List.of("Alphabetical", "Biggest", "Smallest"));
    private final ModeValue colorMode = new ModeValue("Color", "Rainbow", List.of("Rainbow", "Chroma", "Astolfo"));
    private final NumberValue animationSpeed = new NumberValue("AnimSpeed", 0.2f, 0.05f, 1.0f);
    private final NumberValue backgroundAlpha = new NumberValue("BgAlpha", 100f, 0f, 255f);
    private final BoolValue background = new BoolValue("Background", true);
    private final NumberValue scale = new NumberValue("Scale", 1.0f, 0.5f, 1.5f);
    private final NumberValue xOffset = new NumberValue("XOffset", 4f, 0f, 200f);
    private final NumberValue yOffset = new NumberValue("YOffset", 4f, 0f, 200f);
    private final BoolValue suffix = new BoolValue("Suffix", true);

    private final Map<Module, Float> animations = new HashMap<>();
    private List<Module> renderModules = new ArrayList<>();

    public ModernHUD() {
        name = "ModernHUD";
        category = Category.Render;
        addValues(sortMode, colorMode, animationSpeed, background, backgroundAlpha, scale, xOffset, yOffset, suffix);
    }

    private float getModuleWidth(Module module) {
        String name = module.getDisplayName();
        if (suffix.value) {
        }
        return Fonts.hudFont.measureText(name).getWidth();
    }

    private float lerp(float start, float end, float delta) {
        return start + (end - start) * delta;
    }

    @Override
    public void onTick(EventTick event) {
        List<Module> currentActive = ModuleManager.modules.stream()
                .filter(m -> m.enable)
                .collect(Collectors.toList());

        for (Module module : ModuleManager.modules) {
            boolean isActive = module.enable;
            float target = isActive ? 1.0f : 0.0f;
            float current = animations.getOrDefault(module, 0.0f);

            if (Math.abs(current - target) < 0.01f) {
                current = target;
            } else {
                current = lerp(current, target, animationSpeed.value.floatValue());
            }

            animations.put(module, current);
        }

        renderModules = ModuleManager.modules.stream()
                .filter(m -> animations.getOrDefault(m, 0.0f) > 0.01f)
                .sorted((m1, m2) -> {
                    switch (sortMode.value) {
                        case "Alphabetical":
                            return m1.name.compareTo(m2.name);
                        case "Biggest":
                            return Float.compare(getModuleWidth(m2), getModuleWidth(m1));
                        case "Smallest":
                            return Float.compare(getModuleWidth(m1), getModuleWidth(m2));
                        default:
                            return 0;
                    }
                })
                .collect(Collectors.toList());
    }

    private Color getColor(int index, long time) {
        switch (colorMode.value) {
            case "Rainbow":
                return Color.getHSBColor((float) ((time + index * 100) % 2000) / 2000f, 0.6f, 1f);
            case "Chroma":
                 return Color.getHSBColor((float) ((time) % 2000) / 2000f, 0.6f, 1f);
            case "Astolfo":
                 float speed = 3000f;
                 float y = (System.currentTimeMillis() % speed) / speed;
                 return Color.getHSBColor(y, 0.5f, 1f);
            default:
                return Color.WHITE;
        }
    }

    @Override
    public void onRender2D(EventRender2D event) {
        SkiaContext.draw(() -> {
            Minecraft mc = Minecraft.getInstance();
            var windowScale = (int) mc.getWindow().getGuiScale();
            SkiaContext.canvas.save();
            SkiaContext.canvas.scale(windowScale, windowScale);

            float s = this.scale.value.floatValue();
            SkiaContext.canvas.scale(s, s);

            float screenWidth = mc.getWindow().getGuiScaledWidth() / s;
            float screenHeight = mc.getWindow().getGuiScaledHeight() / s;

            float x = screenWidth - xOffset.value.floatValue(); 
            float y = yOffset.value.floatValue();
            float fontHeight = Fonts.hudFont.getMetrics().getHeight();

            try (Paint bgPaint = new Paint();
                 Paint textPaint = new Paint();
                 Paint shadowPaint = new Paint()) {

                shadowPaint.setColor(new Color(0, 0, 0, 150).getRGB());

                long time = System.currentTimeMillis();
                int index = 0;

                for (Module module : renderModules) {
                    float anim = animations.getOrDefault(module, 0.0f);
                    if (anim <= 0.01f) continue;

                    String text = module.getDisplayName();
                    float width = getModuleWidth(module);
                    
                    float slideOffset = (1.0f - anim) * (width + 10);
                    float drawX = x - width + slideOffset;
                    float drawY = y;

                    float itemHeight = (fontHeight + 4) * anim;
                    
                    int alpha = (int) (255 * anim);
                    if (alpha <= 0) continue;

                    Color c = getColor(index * -1, time);
                    int color = new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha).getRGB();
                    textPaint.setColor(color);

                    if (background.value) {
                        int bgA = (int) (backgroundAlpha.value.floatValue() * anim);
                        if (bgA > 0) {
                            bgPaint.setColor(new Color(0, 0, 0, Math.min(255, bgA)).getRGB());
                            SkiaContext.canvas.drawRRect(RRect.makeXYWH(
                                    drawX - 2,
                                    drawY - 2,
                                    width + 4,
                                    fontHeight + 4, 
                                    2 
                            ), bgPaint);
                        }
                    }


                    Rect textBounds = Fonts.hudFont.measureText(text);
                    SkiaContext.canvas.drawString(text, drawX + 0.5f - textBounds.getLeft(), drawY + 2 + 0.5f - textBounds.getTop(), Fonts.hudFont, shadowPaint);
                    SkiaContext.canvas.drawString(text, drawX - textBounds.getLeft(), drawY + 2 - textBounds.getTop(), Fonts.hudFont, textPaint);

                    y += itemHeight;
                    index++;
                }
            }

            SkiaContext.canvas.restore();
        });
    }
}
