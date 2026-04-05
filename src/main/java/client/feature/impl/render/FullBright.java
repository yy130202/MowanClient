package client.feature.impl.render;

import client.feature.Category;
import client.feature.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import java.lang.invoke.MethodHandles;

public class FullBright extends Module {
    public FullBright() {
        name = "FullBright";
        category = Category.Render;
        toggle();
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        try {
            MethodHandles.privateLookupIn(OptionInstance.class, MethodHandles.lookup()).findVarHandle(OptionInstance.class, "f_231481_", Object.class).set(mc.options.gamma(), 10d);
            return;
        } catch (Exception e) {
        }
        try {
            MethodHandles.privateLookupIn(OptionInstance.class, MethodHandles.lookup()).findVarHandle(OptionInstance.class, "value", Object.class).set(mc.options.gamma(), 10d);
            return;
        } catch (Exception e) {
        }
    }
}
