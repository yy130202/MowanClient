package client.feature.impl.misc;

import client.event.impl.EventPacketReceive;
import client.feature.Category;
import client.feature.Module;
import client.value.impl.BoolValue;
import client.value.impl.NumberValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundAddPlayerPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AntiBot extends Module {
    public static boolean enable;

    public static BoolValue uuidProfile = new BoolValue("UUID Profile", true);
    public static NumberValue spawnTimeOpt = new NumberValue("Spawn Time(s)", 10, 0, 10);
    public static BoolValue spawnTimeIgnoreSwing = new BoolValue("Spawn Time Ignore Swing", true);

    public static Map<UUID, Long> spawnTime = new ConcurrentHashMap<>();

    public AntiBot() {
        name = "AntiBot";
        category = Category.Misc;
        addValues(uuidProfile, spawnTimeOpt, spawnTimeIgnoreSwing);
        toggle();
    }

    public static boolean isBot(Entity entity) {
        if (uuidProfile.value && getPlayerInfo(entity) == null) return true;
        if (spawnTime(entity) < spawnTimeOpt.value) return true;
        return false;
    }

    public static long spawnTime(Entity entity) {
        Long time = spawnTime.get(entity.getUUID());
        if (time != null) {
            return System.currentTimeMillis() - time;
        }
        return spawnTimeOpt.value.longValue();
    }

    public static PlayerInfo getPlayerInfo(Entity entity) {
        return Minecraft.getInstance().getConnection().getPlayerInfo(entity.getUUID());
    }

    public static void handleAddPlayer(ClientboundAddPlayerPacket packet) {
        spawnTime.put(packet.getPlayerId(), System.currentTimeMillis());
    }

    public static void handleAnimate(ClientboundAnimatePacket packet) {
        if (spawnTimeIgnoreSwing.value) {
            if (packet.getAction() == 0) {
                try {
                    spawnTime.remove(Minecraft.getInstance().level.getEntity(packet.getId()).getUUID());
                } catch (Throwable t) {
                }
            }
        }
    }

    public static void handleInfoUpdate(ClientboundPlayerInfoUpdatePacket packet) {
        if (packet.actions().contains(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER)) {
            for (var entry : packet.entries()) {
                spawnTime.put(entry.profile().getId(), System.currentTimeMillis());
            }
        }
    }

    @Override
    public void onEnable() {
        enable = true;
        spawnTime.clear();
    }

    @Override
    public void onDisable() {
        enable = false;
        spawnTime.clear();
    }

    @Override
    public void onPacketReceive(EventPacketReceive e) {
        if (e.packet instanceof ClientboundPlayerInfoUpdatePacket packet) {
            handleInfoUpdate(packet);
        }
        if (e.packet instanceof ClientboundAddPlayerPacket packet) {
            handleAddPlayer(packet);
        }
        if (e.packet instanceof ClientboundAnimatePacket packet) {
            handleAnimate(packet);
        }
    }
}