package client.utils;

import client.feature.impl.misc.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;

import java.util.LinkedList;
import java.util.List;

/**
 * @author 手淫
 * 有人反映原来的目标管理器太卡，应该是virbox的锅，我们给他新建一个线程，使它无论如何也没法影响帧数
 */
public class AsyncEntityFilter extends Thread {
    public static AsyncEntityFilter instance;
    public static List<Entity> render = new LinkedList<>();
    public static List<Entity> combat = new LinkedList<>();
    public static Entity combatPick;

    public static void close() {
        if (instance != null) {
            instance.interrupt();
            instance = null;
        }
    }

    public static void setup() {
        if (instance == null) {
            instance = new AsyncEntityFilter();
            instance.start();
        }
    }

    public static List<Entity> renderRule() {
        LinkedList<Entity> result = new LinkedList<>();

        Minecraft mc = Minecraft.getInstance();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == null) continue;
            if (entity.isRemoved()) continue;
            if (entity.isSpectator()) continue;
            if (entity instanceof LocalPlayer) continue;
            if (entity instanceof BlinkingPlayer) continue;
            if (entity == mc.player.getVehicle()) continue;
            if (entity instanceof LivingEntity livingEntity) {
                if (livingEntity.isDeadOrDying()) continue;
                if (livingEntity.isInvisible() && !TargetManager.invisible.value) continue;
            }
            if (entity instanceof Player player) {
                if (!TargetManager.player.value) continue;
                if (AntiBot.enable) if (AntiBot.isBot(player)) continue;
                if (Teams.enable) if (Teams.isMyTeammate(entity)) continue;
            }
            if (entity instanceof Enemy) if (!TargetManager.bad.value) continue;
            if (entity instanceof Animal) if (!TargetManager.good.value) continue;
            if (entity instanceof NeutralMob) if (!TargetManager.middle.value) continue;
            if (entity instanceof EndCrystal) if (!TargetManager.crystal.value) continue;
            if (entity instanceof AbstractVillager) if (!TargetManager.villager.value) continue;
            if (entity instanceof Projectile projectile) {
                if (projectile instanceof Fireball) {
                    if (!TargetManager.fireball.value) continue;
                } else {
                    if (!TargetManager.otherEntity.value) continue;
                }
            }
            if (entity instanceof Boat) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof PrimedTnt) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof ArmorStand) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof ItemEntity) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof ExperienceOrb) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof HangingEntity) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof LightningBolt) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof AbstractMinecart) if (!TargetManager.otherEntity.value) continue;
            if (entity instanceof FallingBlockEntity) if (!TargetManager.otherEntity.value) continue;
            if (MidClickFriend.enable && MidClickFriend.whiteList.containsValue(entity)) continue;
            result.add(entity);
        }

        return result;
    }

    public static List<Entity> combatRule() {
        LinkedList<Entity> result = new LinkedList<>();

        Minecraft mc = Minecraft.getInstance();
        for (Entity entity : render) {
            if (RotationUtils.distanceToEntityAABBNearest(mc.player, entity) > TargetManager.range.value) continue;
            if (CameraManager.camYaw != null && CameraManager.camPitch != null) {
                if (RotationUtils.fovCalc(CameraManager.camYaw, CameraManager.camPitch, mc.player.position(), entity.position()) > TargetManager.fov.value) {
                    continue;
                }
            } else {
                if (RotationUtils.fovCalc(mc.player, entity) > TargetManager.fov.value) {
                    continue;
                }
            }
            if (!mc.player.hasLineOfSight(entity)) continue;
            result.add(entity);
        }

        //豆包
        result.sort((e1, e2) -> {
            double value1, value2;

            switch (TargetManager.sort.value) {
                case "Fov":
                    if (CameraManager.camYaw != null && CameraManager.camPitch != null) {
                        value1 = RotationUtils.fovCalc(CameraManager.camYaw, CameraManager.camPitch, mc.player.position(), e1.position());
                        value2 = RotationUtils.fovCalc(CameraManager.camYaw, CameraManager.camPitch, mc.player.position(), e2.position());
                    } else {
                        value1 = RotationUtils.fovCalc(mc.player, e1);
                        value2 = RotationUtils.fovCalc(mc.player, e2);
                    }
                    break;
                case "Range":
                    value1 = RotationUtils.distanceToEntityAABBNearest(mc.player, e1);
                    value2 = RotationUtils.distanceToEntityAABBNearest(mc.player, e2);
                    break;
                case "Health":
                    value1 = e1 instanceof LivingEntity le1 ? le1.getHealth() : 0;
                    value2 = e2 instanceof LivingEntity le2 ? le2.getHealth() : 0;
                    break;
                case "HurtTime":
                    value1 = e1 instanceof LivingEntity le1 ? le1.hurtTime : 0;
                    value2 = e2 instanceof LivingEntity le2 ? le2.hurtTime : 0;
                    break;
                default:
                    return 0;
            }

            // 比较两个值，返回比较结果（升序）
            return Double.compare(value1, value2);
        });

        return result;
    }

    @Override
    public void run() {
        while (!this.isInterrupted()) {
            try {
                sleep((long) (float) TargetManager.refreshRate.value);
            } catch (Exception e) {
                this.interrupt();//在sleep时被interrupt会抛出异常，并重置interrupt状态，这里再设一遍
            }
            if (Minecraft.getInstance().level == null) continue;
            if (Minecraft.getInstance().player == null) continue;
            render = renderRule();
            combat = combatRule();
            combatPick = combat.isEmpty() ? null : combat.get(0);
        }
    }
}