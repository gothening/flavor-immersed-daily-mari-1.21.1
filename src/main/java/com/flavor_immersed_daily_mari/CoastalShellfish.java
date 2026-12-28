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

    private long readyAt;
    private boolean wild;
    private boolean dug;
    private boolean released;
    private int progress;
    private net.minecraft.core.BlockPos target;

    void natural() { wild = true; }
    void released(long now, boolean shovel) {
        wild = true;
        dug = shovel;
        released = true;
        readyAt = BurrowRules.retryAt(now, shovel);
    }

    boolean collectible(long now) { return BurrowRules.collectible(wild, dug, now, readyAt); }

    @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("MariShellPhysics", true);
        tag.putBoolean("MariWild", wild);
        tag.putBoolean("MariDug", dug);
        tag.putBoolean("MariReleased", released);
        tag.putLong("MariReady", readyAt);
    }

    @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MariWild") && !tag.contains("MariShellPhysics")) setNoGravity(false);
        wild = tag.getBoolean("MariWild");
        dug = tag.getBoolean("MariDug");
        released = tag.getBoolean("MariReleased");
        readyAt = tag.getLong("MariReady");
    }

    @Override public void tick() {
        super.tick();
        if (!wild || !isAlive() || hasCustomName() || isLeashed() || isPassenger() || isVehicle()
                || !(level() instanceof net.minecraft.server.level.ServerLevel server)
                || !BurrowRules.ready(server.getGameTime(), readyAt)) return;
        var entry = Mari.SPECIES.snapshot().byType().get(getType());
        if (entry == null || !entry.definition().burrows()) return;
        if (target == null) {
            if (!onGround()) return;
            int radius = BurrowRules.RADIUS;
            for (var pos : net.minecraft.core.BlockPos.withinManhattan(blockPosition().below(), radius, 1, radius)) {
                if (pos.distSqr(blockPosition().below()) <= radius * radius && CoastalEcology.loaded(server, pos)
                        && server.getBlockState(pos).is(SeaweedSand.SAND.get())
                        && Burrows.suitable(server, pos, entry)) {
                    target = pos.immutable();
                    break;
                }
            }
            if (target == null) {
                readyAt = server.getGameTime() + 20;
                dug = false;
                return;
            }
        }
        dug = false;
        if (!Burrows.suitable(server, target, entry)) { target = null; progress = 0; return; }
        progress++;
        double sink = Math.max(0, progress - BurrowRules.PREPARE) * .016;
        setPos(target.getX() + .5, target.getY() + 1 - sink, target.getZ() + .5);
        if (sink > 0) server.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH,
                getX(), target.getY() + 1, getZ(), 2, .1, .02, .1, .01);
        if (progress >= BurrowRules.PREPARE + BurrowRules.SINK) {
            Burrows.get(server).store(server, target, this);
            target = null;
            progress = 0;
        }
    }

    @Override public final boolean isNoAi() { return true; }
    @Override public final boolean isEffectiveAi() { return false; }
    @Override public final boolean canBeCollidedWith() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public void push(Entity entity) {}
    @Override public void travel(Vec3 movement) {
        if (level().isClientSide || isPassenger() || (target != null && !hasCustomName() && !isLeashed() && !isVehicle())) return;
        double vertical = getDeltaMovement().y - getGravity();
        move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0, vertical, 0));
        setDeltaMovement(0, verticalCollision ? 0 : vertical * (isInWater() ? 0.8 : 0.98), 0);
    }
}
