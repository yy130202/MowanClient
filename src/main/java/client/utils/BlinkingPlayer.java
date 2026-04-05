package client.utils;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class BlinkingPlayer extends RemotePlayer {
    public AbstractClientPlayer player;

    public BlinkingPlayer(AbstractClientPlayer player) {
        super(Minecraft.getInstance().level, new GameProfile(UUID.randomUUID(), "Real Position"));
        this.player = player;
        this.copyPosition(player);
        this.noPhysics = true;
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.yHeadRot = player.yHeadRot;
        this.yBodyRot = player.yBodyRot;
        this.yHeadRotO = this.yHeadRot;
        this.yBodyRotO = this.yBodyRot;
        Byte playerModel = player.getEntityData().get(Player.DATA_PLAYER_MODE_CUSTOMISATION);
        this.entityData.set(Player.DATA_PLAYER_MODE_CUSTOMISATION, playerModel);
    }

    public boolean isSkinLoaded() {
        return this.player.isSkinLoaded();
    }

    public ResourceLocation getSkinTextureLocation() {
        return this.player.getSkinTextureLocation();
    }

    public boolean isCapeLoaded() {
        return this.player.isCapeLoaded();
    }

    public ResourceLocation getCloakTextureLocation() {
        return this.player.getCloakTextureLocation();
    }
}