package com.flavor_immersed_daily_mari;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

final class SeaweedDirt extends Block implements BonemealableBlock {
    private final Block substrate;

    SeaweedDirt(Block substrate) {
        super(Properties.ofFullCopy(Blocks.DIRT).randomTicks());
        this.substrate = substrate;
    }

    private static boolean open(LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!open(level,pos)) level.setBlockAndUpdate(pos, substrate.defaultBlockState());
        else spread(level,pos,random,1);
    }

    private void spread(ServerLevel level, BlockPos pos, RandomSource random, int count) {
        if (substrate == Blocks.DIRT && !CoastalSettings.replaceDirt.get()) return;
        for (int i=0; i<count; i++) {
            var other=pos.offset(random.nextInt(5)-2, random.nextInt(3)-1, random.nextInt(5)-2);
            if (CoastalEcology.loaded(level,other) && level.getBlockState(other).is(substrate) && open(level,other)
                    && CoastalSettings.spreadAllowed(substrate, level, other))
                level.setBlockAndUpdate(other,defaultBlockState());
        }
    }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return open(level,pos);
    }
    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }
    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!open(level,pos)) return;
        spread(level,pos,random,24);
        var grass=Blocks.SEAGRASS.defaultBlockState();
        if (SeaweedSand.source(level,pos.above()) && grass.canSurvive(level,pos.above()))
            level.setBlockAndUpdate(pos.above(),grass);
    }
}
