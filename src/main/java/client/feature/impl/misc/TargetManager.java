package client.feature.impl.misc;

import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;

import java.util.List;

public class TargetManager extends Module {

    public static BoolValue player = new BoolValue("Player", true);
    public static BoolValue invisible = new BoolValue("Invisible", false);

    public static BoolValue good = new BoolValue("Animal", false);
    public static BoolValue bad = new BoolValue("Mob", false);
    public static BoolValue middle = new BoolValue("Neutral", false);

    public static BoolValue villager = new BoolValue("Villager", false);

    public static BoolValue fireball = new BoolValue("Fireball", true);
    public static BoolValue crystal = new BoolValue("Crystal", true);

    public static BoolValue otherEntity = new BoolValue("Other", false);

    public static NumberValue range = new NumberValue("Range", 5, 3, 10);
    public static NumberValue fov = new NumberValue("FOV", 360, 1, 360);
    public static ModeValue sort = new ModeValue("Sort", "Range", List.of("Fov", "Range", "Health", "HurtTime"));

    public static NumberValue refreshRate = new NumberValue("RefreshInterval", 200, 50, 5000);

    public TargetManager() {
        name = "TargetManager";
        category = Category.Misc;

        addValues(player, invisible);
        addValues(good, bad, middle, villager);
        addValues(fireball, crystal, otherEntity);
        addValues(range, fov, sort);
        addValues(refreshRate);

        toggle();
    }
}