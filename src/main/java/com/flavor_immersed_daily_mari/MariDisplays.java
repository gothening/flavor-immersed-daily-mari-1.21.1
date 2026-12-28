package com.flavor_immersed_daily_mari;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Display blocks store no live entity: specimen geometry is rendered client-side only. */
final class MariDisplays {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Mari.ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Mari.ID);
    static final Map<String, Supplier<DisplayBlock>> DISPLAYS = new LinkedHashMap<>();
    static final Supplier<BlockEntityType<SpecimenEntity>> SPECIMEN_TYPE = TYPES.register("specimen_display", () ->
            BlockEntityType.Builder.of(SpecimenEntity::new, DISPLAYS.values().stream().map(Supplier::get)
                    .filter(SpecimenBlock.class::isInstance).toArray(Block[]::new)).build(null));

    static {
        GeneratedContent.SPECIMENS.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry ->
                DISPLAYS.put(entry.getKey(), BLOCKS.register(entry.getKey(), () -> new SpecimenBlock(entry.getKey(), ResourceLocation.parse(entry.getValue())))));
        GeneratedContent.PLACED_FOODS.stream().sorted().forEach(item -> DISPLAYS.put(item, BLOCKS.register(item, () -> new DisplayBlock(item, true))));
    }

    static Item item(String id, Item.Properties properties) {
        var block = DISPLAYS.get(id);
        return block == null ? new Item(properties) : new BlockItem(block.get(), properties);
    }

    static void register(IEventBus bus) {
        BLOCKS.getEntries().forEach(entry -> BLOCKS.addAlias(Mari.legacy(entry.getId().getPath()), entry.getId()));
        BLOCKS.register(bus); TYPES.register(bus);
    }

    static class DisplayBlock extends Block implements SimpleWaterloggedBlock {
        final String itemId;
        final boolean edible;
        DisplayBlock(String itemId, boolean edible) {
            super(BlockBehaviour.Properties.of().strength(0.4F).noOcclusion().sound(SoundType.WOOD));
            this.itemId = itemId; this.edible = edible;
            registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                    .setValue(BlockStateProperties.WATERLOGGED, false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.WATERLOGGED);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(BlockStateProperties.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
        }
        @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        }
        @Override protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            if (state.getValue(BlockStateProperties.WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            return !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        }
        @Override protected FluidState getFluidState(BlockState state) {
            return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
        }
        @Override protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
        }
        @Override protected BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING))); }
        @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Block.box(1, 0, 1, 15, 7, 15);
        }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!edible || !level.getBlockState(pos).is(this)) return InteractionResult.PASS;
            var serving = new ItemStack(BuiltInRegistries.ITEM.get(Mari.id(itemId)));
            var food = serving.get(net.minecraft.core.component.DataComponents.FOOD);
            if (food == null || !player.canEat(food.canAlwaysEat())) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.removeBlock(pos, false); // Remove before payout: one placed item can only be consumed once.
                var remainder = serving.finishUsingItem(level, player);
                if (!player.getAbilities().instabuild && !remainder.isEmpty()) player.getInventory().placeItemBackInInventory(remainder);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    static final class SpecimenBlock extends DisplayBlock implements EntityBlock {
        final ResourceLocation entityId;
        SpecimenBlock(String item, ResourceLocation entityId) { super(item, false); this.entityId = entityId; }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SpecimenEntity(pos, state); }
        @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
        @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            var type = BuiltInRegistries.ENTITY_TYPE.get(entityId);
            double width = Math.min(.95, type.getWidth()), height = Math.max(.125, Math.min(.95, type.getHeight()));
            return Block.box((1-width)*8, 0, (1-width)*8, (1+width)*8, height*16, (1+width)*8);
        }
    }

    static final class SpecimenEntity extends BlockEntity {
        SpecimenEntity(BlockPos pos, BlockState state) { super(SPECIMEN_TYPE.get(), pos, state); }
    }
}
