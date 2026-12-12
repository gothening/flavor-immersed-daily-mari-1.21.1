package com.flavor_immersed_daily_mari;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Base for new, separately registered mobile seafood. Existing FIDA mobs use species data only. */
public abstract class CoastalMobileSeafood extends PathfinderMob {
    protected enum Movement { SWIM, BOTTOM, AMPHIBIOUS, WALK }

    protected CoastalMobileSeafood(EntityType<? extends CoastalMobileSeafood> type, Level level) {
        super(type, level);
        if (movement() == Movement.SWIM) {
            moveControl = new SmoothSwimmingMoveControl(this, 45, 10, 0.5F, 0.8F, false);
        }
    }

    // This is queried during construction. Overrides should return a constant.
    protected abstract Movement movement();

    @Override
    protected final PathNavigation createNavigation(Level level) {
        return switch (movement()) {
            case SWIM -> new WaterBoundPathNavigation(this, level);
            case BOTTOM, AMPHIBIOUS -> new AmphibiousPathNavigation(this, level);
            case WALK -> super.createNavigation(level);
        };
    }

    @Override
    protected final void registerGoals() {
        switch (movement()) {
            case SWIM -> goalSelector.addGoal(0, new RandomSwimmingGoal(this, 1, 24));
            case BOTTOM -> goalSelector.addGoal(0, new RandomStrollGoal(this, 1, 30, false) {
                @Override
                protected Vec3 getPosition() {
                    var target = DefaultRandomPos.getPos(CoastalMobileSeafood.this, 7, 2);
                    if (target == null) return null;
                    var pos = BlockPos.containing(target);
                    return level().getFluidState(pos).is(FluidTags.WATER)
                            && level().getBlockState(pos.below()).isSolid() ? target : null;
                }
            });
            case AMPHIBIOUS, WALK -> goalSelector.addGoal(0, new RandomStrollGoal(this, 1, 24, false));
        }
    }

    @Override public final boolean isPushedByFluid() { return false; }

    @Override
    public void travel(Vec3 input) {
        if (movement() == Movement.SWIM && isEffectiveAi() && isInWater()) {
            moveRelative(getSpeed(), input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else if (movement() == Movement.BOTTOM && isEffectiveAi() && isInWater()) {
            moveRelative(getSpeed() * 0.4F, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().multiply(0.72, 0.8, 0.72).add(0, -0.025, 0));
        } else {
            super.travel(input);
        }
    }

    static final class Swimmer extends CoastalMobileSeafood {
        Swimmer(EntityType<? extends CoastalMobileSeafood> type, Level level) { super(type, level); }
        @Override protected Movement movement() { return Movement.SWIM; }
    }

    static final class BottomCrawler extends CoastalMobileSeafood {
        BottomCrawler(EntityType<? extends CoastalMobileSeafood> type, Level level) { super(type, level); }
        @Override protected Movement movement() { return Movement.BOTTOM; }
    }

    static final class ShoreCrawler extends CoastalMobileSeafood {
        ShoreCrawler(EntityType<? extends CoastalMobileSeafood> type, Level level) { super(type, level); }
        @Override protected Movement movement() { return Movement.AMPHIBIOUS; }
    }

    static final class DryCrawler extends CoastalMobileSeafood {
        DryCrawler(EntityType<? extends CoastalMobileSeafood> type, Level level) { super(type, level); }
        @Override protected Movement movement() { return Movement.WALK; }
    }
}
