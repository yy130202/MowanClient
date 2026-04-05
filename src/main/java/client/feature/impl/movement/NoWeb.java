package client.feature.impl.movement;

import client.event.impl.EventMoveInput;
import client.event.impl.EventStuck;
import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class NoWeb extends Module {
    public static int inWebTicks;

    public NoWeb() {
        name = "NoWeb";
        category = Category.Movement;
    }

    @Override
    public void onTick(EventTick event) {
        if (inWebTicks > 0) inWebTicks--;
    }

    @Override
    public void onMoveInput(EventMoveInput event) {
        if (inWebTicks > 0) {
            event.keyboardInput.jumping = false;
        }
    }

    @Override
    public void onStuck(EventStuck event) {
        if (event.blockState.getBlock() == Blocks.COBWEB) {
            if (inWebTicks > 20) {
                event.vec3 = new Vec3(Mth.sqrt(2), 2, Mth.sqrt(2));
            } else {
                inWebTicks += 5;
            }
        }
    }
}