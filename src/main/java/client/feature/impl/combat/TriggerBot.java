package client.feature.impl.combat;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.impl.misc.ClickManager;
import client.feature.impl.misc.CombatManager;

public class TriggerBot extends Module {

    public TriggerBot() {
        name = "TriggerBot";
        category = Category.Combat;
    }

    @Override
    public void onTick(EventTick event) {
        if (CombatManager.aimed != null) {
            ClickManager.requestClick();
        }
    }
}