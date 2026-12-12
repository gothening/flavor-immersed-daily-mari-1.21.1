package com.flavor_immersed_daily_mari;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

class CoastalShellfish extends Mob {
    CoastalShellfish(EntityType<? extends CoastalShellfish> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    @Override public final boolean isNoAi() { return true; }
    @Override public final boolean isEffectiveAi() { return false; }
    @Override public final boolean canBeCollidedWith() { return false; }
    @Override public boolean isNoGravity() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public void push(Entity entity) {}
    @Override public void travel(Vec3 movement) { setDeltaMovement(Vec3.ZERO); }
}
