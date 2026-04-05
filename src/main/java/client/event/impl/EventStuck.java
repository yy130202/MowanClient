package client.event.impl;

import client.event.Event;
import client.feature.Module;
import client.feature.ModuleManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EventStuck extends Event {
    public Entity entity;
    public BlockState blockState;
    public Vec3 vec3;

    public EventStuck(Entity entity, BlockState blockState, Vec3 vec3) {
        this.entity = entity;
        this.blockState = blockState;
        this.vec3 = vec3;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.onStuck(this);
        }
    }

    public static Vec3 a(Entity entity, BlockState blockState, Vec3 vec3) {
        return new EventStuck(entity, blockState, vec3).vec3;
    }
}