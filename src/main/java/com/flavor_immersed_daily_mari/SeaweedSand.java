package com.flavor_immersed_daily_mari;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.enums.BubbleColumnDirection;
import net.neoforged.neoforge.registries.*;
final class SeaweedSand extends FallingBlock implements BonemealableBlock {
    static final BooleanProperty OCCUPIED = BooleanProperty.create("occupied");
    static final BooleanProperty FILM = BooleanProperty.create("film");
    static final BooleanProperty INITIAL = BooleanProperty.create("initial");
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Mari.ID);
    static final DeferredBlock<SeaweedSand> SAND = BLOCKS.register("seaweed_sand", () -> new SeaweedSand());
    static final DeferredBlock<SeaweedSand> HOLE = BLOCKS.register("seaweed_sand_with_air_hole", () -> new SeaweedSand());

    static final DeferredBlock<SeaweedDirt> DIRT = BLOCKS.register("seaweed_dirt", () -> new SeaweedDirt(Blocks.DIRT));
    static final DeferredBlock<SeaweedDirt> GRAVEL = BLOCKS.register("seaweed_gravel", () -> new SeaweedDirt(Blocks.GRAVEL));
    static final DeferredBlock<SeaweedDirt> STONE = BLOCKS.register("seaweed_stone", () -> new SeaweedDirt(Blocks.STONE));

    static void register(IEventBus bus, DeferredRegister.Items items) {
        BLOCKS.register(bus);
        items.registerSimpleBlockItem(DIRT);
        items.registerSimpleBlockItem(GRAVEL);
        items.registerSimpleBlockItem(STONE);
        items.registerSimpleBlockItem(SAND);
        items.registerSimpleBlockItem(HOLE);
    }

    private SeaweedSand() { this(Properties.ofFullCopy(Blocks.SAND).randomTicks().pushReaction(PushReaction.BLOCK)); }
    private SeaweedSand(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FILM, false)
                .setValue(OCCUPIED, false).setValue(INITIAL, false));
    }

    @Override protected MapCodec<SeaweedSand> codec() { return simpleCodec(SeaweedSand::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILM, OCCUPIED, INITIAL);
    }

    static BlockState state(boolean hole, boolean film) {
        return (hole ? HOLE : SAND).get().defaultBlockState().setValue(FILM, film);
    }

    @Override public BubbleColumnDirection getBubbleColumnDirection(BlockState state) {
        return state.is(HOLE.get()) && state.getValue(OCCUPIED)
                ? BubbleColumnDirection.UPWARD : BubbleColumnDirection.NONE;
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isFree(level.getBlockState(pos.below()))) {
            if (state.is(HOLE.get()) || state.getValue(FILM) || state.getValue(INITIAL)) {
                level.setBlockAndUpdate(pos, state(false, false));
                level.scheduleTick(pos, SAND.get(), 2);
            } else super.tick(state, level, pos, random);
            return;
        }
        if (state.is(HOLE.get()) && !Burrows.get(level).occupied(pos) && state.getValue(OCCUPIED)) {
            level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, false));
            return;
        }
        if (state.is(SAND.get()) && state.getValue(INITIAL)) {
            level.setBlock(pos, state.setValue(INITIAL, false), 2);
            Burrows.seed(level, pos, true, false);
        }
        var current = level.getBlockState(pos);
        if (current.is(HOLE.get())) BubbleColumnBlock.updateColumn(level, pos.above(), current);
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity owner, ItemStack stack) {
        if (level instanceof ServerLevel server) {
            if (state.getValue(INITIAL) || state.getValue(OCCUPIED))
                level.setBlockAndUpdate(pos, state.setValue(INITIAL, false).setValue(OCCUPIED, false));
            if (state.is(HOLE.get()) && owner instanceof Player player)
                Burrows.seed(server, pos, false, player.isCreative());
        }
    }

    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // ServerPlayerGameMode damages the tool between this hook and removal.
        if (level instanceof ServerLevel server && state.is(HOLE.get())) {
            Burrows.get(server).shovelPos = CollectionEvents.shovel(player.getMainHandItem()) ? pos.immutable() : null;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                                  boolean harvest, FluidState fluid) {
        try {
            return super.onDestroyedByPlayer(state, level, pos, player, harvest, fluid);
        } finally {
            if (level instanceof ServerLevel server && state.is(HOLE.get())) Burrows.get(server).shovelPos = null;
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel server && state.is(HOLE.get()) && !next.is(this))
            Burrows.get(server).release(pos);
        super.onRemove(state, level, pos, next, moving);
    }

    private static boolean exposed(LevelReader level, BlockPos pos) {
        var above = level.getBlockState(pos.above());
        return !above.isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!exposed(level, pos)) {
            if (random.nextInt(4) == 0) level.setBlockAndUpdate(pos, Blocks.SAND.defaultBlockState());
        } else grow(level, pos, random, 1);
    }

    private static void grow(ServerLevel level, BlockPos pos, RandomSource random, int attempts) {
        if (!exposed(level, pos)) return;
        var water = pos.above();
        if (CoastalSettings.replaceSand.get() && source(level, water) && Direction.Plane.HORIZONTAL.stream()
                .anyMatch(d -> source(level, water.relative(d)))) {
            for (int i = 0; i < attempts; i++) {
                var target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
                if (source(level, target.above()) && level.getBlockState(target).is(Blocks.SAND)
                        && exposed(level, target) && CoastalSettings.spreadAllowed(Blocks.SAND, level, target))
                    level.setBlockAndUpdate(target, state(false, false));
            }
        }
        var grass = Blocks.SEAGRASS.defaultBlockState();
        if (level.getBlockState(water).is(Blocks.WATER) && level.getFluidState(water).isSource()
                && grass.canSurvive(level, water) && (attempts > 1 || random.nextInt(8) == 0))
            level.setBlockAndUpdate(water, grass);
    }

    static boolean source(ServerLevel level, BlockPos water) {
        if (!CoastalEcology.loaded(level, water) || !level.getBlockState(water).is(Blocks.WATER)) return false;
        var fluid = level.getFluidState(water);
        return fluid.is(net.minecraft.tags.FluidTags.WATER) && fluid.isSource();
    }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return exposed(level, pos);
    }
    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) { return true; }
    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        grow(level, pos, random, 24);
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(OCCUPIED) && level.isEmptyBlock(pos.above()) && SurfOptions.bubble.getAsBoolean())
            level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + .5, pos.getY() + 1.08, pos.getZ() + .5, 0, .06, 0);
    }
}
