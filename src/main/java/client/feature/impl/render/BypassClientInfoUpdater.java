package client.feature.impl.render;

import client.event.impl.EventPacketSend;
import client.event.impl.EventScreenShot;
import client.feature.Category;
import client.feature.Module;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraftforge.network.NetworkEvent;

public class BypassClientInfoUpdater extends Module {
    public BypassClientInfoUpdater() {
        name = "BypassClientInfoUpdater";
        category = Category.Render;
        toggle();
    }

    @Override
    public void onPacketSend(EventPacketSend event) {
        if (event.packet instanceof ServerboundCustomPayloadPacket) event.cancel = true;
    }
}