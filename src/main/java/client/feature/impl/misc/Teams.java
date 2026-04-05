package client.feature.impl.misc;

import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

public class Teams extends Module {
    public static boolean enable;

    public static BoolValue scoreboardTeam = new BoolValue("Scoreboard Team", false);
    public static BoolValue scoreboardTeamColor = new BoolValue("Scoreboard Team Color", true);
    public static BoolValue armorColor = new BoolValue("Armor Color", false);

    public Teams() {
        name = "Teams";
        category = Category.Misc;
        addValues(scoreboardTeam, scoreboardTeamColor, armorColor);
    }

    public static boolean isMyTeammate(Entity entity) {
        if (entity instanceof Player player) {
            if (scoreboardTeam.value && sameTeam(entity)) {
                return true;
            }

            if (scoreboardTeamColor.value && sameTeamColor(entity)) {
                return true;
            }

            if (armorColor.value && sameArmorColor(entity)) {
                return true;
            }
        }
        return false;
    }

    public static boolean sameTeam(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        var me = mc.player.getTeam();
        var him = entity.getTeam();
        return me == him;
    }

    public static boolean sameTeamColor(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        int me = mc.player.getTeamColor();
        int him = entity.getTeamColor();
        return me == him;
    }

    public static boolean sameArmorColor(Entity entity) {
        if (entity instanceof Player p) {
            ItemStack myHead = Minecraft.getInstance().player.getInventory().armor.get(3);
            ItemStack hisHead = p.getInventory().armor.get(3);

            Integer myColor = getArmorColor(myHead);
            Integer hisColor = getArmorColor(hisHead);

            return Objects.equals(myColor, hisColor);
        }
        return false;
    }

    public static Integer getArmorColor(ItemStack stack) {
        return stack.getItem() instanceof DyeableLeatherItem item ? item.getColor(stack) : null;
    }

    @Override
    public void onEnable() {
        enable = true;
    }

    @Override
    public void onDisable() {
        enable = false;
    }
}
