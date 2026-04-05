package client.feature.impl.hud;

import client.event.impl.EventRender2D;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * @author 手淫
 */
public class PotionEffectHUD extends Module {

    public PotionEffectHUD() {
        name = "PotionEffectHUD";
        category = Category.Render;
    }

    @Override
    public void onRender2D(EventRender2D event) {
        Minecraft mc = Minecraft.getInstance();

        int i = 0;
        int lineHeight = 8;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            int cw = mc.getWindow().getGuiScaledWidth() / 2;
            int ch = mc.getWindow().getGuiScaledHeight() / 2;
            String formatted = "%s %d %d".formatted(effect.getEffect().getDisplayName().getString(), effect.getAmplifier() + 1, effect.getDuration() / 20);
            event.guiGraphics.drawString(mc.font, formatted, cw, ch + lineHeight * i, effect.getEffect().getColor());
            i++;
        }
    }
}