package client.feature.impl.misc;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.combat.Reach;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;

public class MidClickFriend extends Module {
    public static boolean enable;
    public static HashMap<Integer, Entity> whiteList = new HashMap<>();

    public MidClickFriend() {
        name = "MidClickFriend";
        category = Category.Misc;
    }

    @Override
    public void onTick(EventTick event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.keyPickItem.isDown()) {
            Reach.setReach(mc.options.renderDistance().get() * 16);
            mc.gameRenderer.pick(mc.getFrameTime());
            Entity aimedEntity = CombatManager.aimed;
            if (aimedEntity != null) {
                whiteList.putIfAbsent(aimedEntity.getId(), aimedEntity);
            }
            Reach.setReach(3);
        }
    }

    @Override
    public void onEnable() {
        enable = true;
        whiteList.clear();
    }

    @Override
    public void onDisable() {
        enable = false;
        whiteList.clear();
    }
}