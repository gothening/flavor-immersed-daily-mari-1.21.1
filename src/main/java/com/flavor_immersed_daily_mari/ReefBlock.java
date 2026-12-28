package com.flavor_immersed_daily_mari;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import static com.flavor_immersed_daily_mari.ReefLayout.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

final class ReefBlock extends Block implements SimpleWaterloggedBlock {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Mari.ID);
    static final DeferredBlock<ReefBlock> ROCK = BLOCKS.register("reef_rock", () -> new ReefBlock(false));
    static final DeferredBlock<ReefBlock> CAVE = BLOCKS.register("reef_cave", () -> new ReefBlock(true));
    private static final int SEED = PARTS.length;
    static final IntegerProperty PART = IntegerProperty.create("part", 0, SEED);
    private static final VoxelShape[] SHAPES = new VoxelShape[SEED];
    private final int fallback;

    static void register(IEventBus bus, DeferredRegister.Items items) {
        BLOCKS.register(bus);
        items.registerSimpleBlockItem(ROCK);
        items.registerSimpleBlockItem(CAVE);
        for (int i=1; i<SEED; i++) {
            var shape = Shapes.empty();
            for (int[] b : PARTS[i].boxes()) shape = Shapes.or(shape, box(b[0],b[1],b[2],b[3],b[4],b[5]));
            SHAPES[i] = shape;
        }
    }

    private ReefBlock(boolean cave) {
        super(Properties.ofFullCopy(Blocks.ANDESITE).noOcclusion().pushReaction(PushReaction.BLOCK).noLootTable());
        int n = 1;
        while (PARTS[n].cave()!=cave) n++;
        fallback = n;
        registerDefaultState(defaultBlockState().setValue(PART,0).setValue(WATERLOGGED,false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(PART,WATERLOGGED);
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext ctx) {
        int i = s.getValue(PART);
        return SHAPES[i==0 || i==SEED ? fallback : i];
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(WATERLOGGED,c.getLevel().getFluidState(c.getClickedPos()).isSourceOfType(Fluids.WATER));
    }

    @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,net.minecraft.world.entity.LivingEntity player,ItemStack stack) {
        if (!l.isClientSide && s.getValue(PART)!=0) l.setBlockAndUpdate(p,s.setValue(PART,0));
    }

    @Override protected FluidState getFluidState(BlockState s) {
        return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState other, LevelAccessor l, BlockPos p, BlockPos q) {
        if (s.getValue(WATERLOGGED)) l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));
        return super.updateShape(s,d,other,l,p,q);
    }

    static boolean cave(BlockState s) {
        int i = s.getOptionalValue(PART).orElse(0);
        return s.is(CAVE.get()) && i>0 && i<SEED && PARTS[i].cave();
    }

    // Only the terrain pass can plant an expansion anchor. Never write into a neighbouring protochunk.
    static void seed(ChunkAccess chunk,long seed,int sea) {
        if (!CoastalSettings.generateReefs.get()) return;
        int shoalRate = CoastalSettings.shoalReefOneIn.get(), coastRate = CoastalSettings.coastReefOneIn.get();
        for (int x=0;x<16;x++) for (int z=0;z<16;z++) {
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,x,z);
            if (y<sea-6 || y>sea+1) continue;
            var floor = chunk.getPos().getBlockAt(x,y,z);
            var biome = chunk.getNoiseBiome(floor.getX()>>2,y>>2,floor.getZ()>>2);
            boolean shoal = biome.is(ShoalWorldgen.SHOAL);
            if (!shoal && !biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)
                    && !biome.is(CoastalEcology.biomeTag(Mari.id("shoal_coasts")))) continue;
            var p = floor.above();
            if (Math.floorMod(net.minecraft.util.Mth.getSeed(p)^seed,shoal?shoalRate:coastRate)!=0) continue;
            var ground = chunk.getBlockState(floor);
            if (!ground.is(Blocks.SAND) && !ground.is(Blocks.STONE) && !ground.is(Blocks.GRAVEL)
                    && !ground.is(SeaweedSand.SAND.get()) && !ground.is(SeaweedSand.STONE.get())
                    && !ground.is(SeaweedSand.GRAVEL.get())) continue;
            var s = chunk.getBlockState(p);
            if (!free(s)) continue;
            chunk.setBlockState(p,ROCK.get().defaultBlockState().setValue(PART,SEED).setValue(WATERLOGGED,!s.isAir()),false);
            chunk.getBlockTicks().schedule(new net.minecraft.world.ticks.ScheduledTick<>(ROCK.get(),p,2L,p.asLong()));
        }
    }

    private static boolean free(BlockState s) {
        return s.isAir() || s.is(Blocks.WATER) && s.getFluidState().isSource();
    }

    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random) {
        if (cave(s)) {
            Reefs.get(l).visit(l,p);
            l.scheduleTick(p,this,(int)Math.min(40L,24000L-Math.floorMod(l.getDayTime(),24000L)));
            return;
        }
        if (s.getValue(PART)!=SEED) return;
        if (!CoastalEcology.loaded(l,p.east()) || !CoastalEcology.loaded(l,p.south(2))
                || !CoastalEcology.loaded(l,p.offset(1,0,2))) {
            l.scheduleTick(p,this,100);
            return;
        }
        int group = RandomSource.create(l.getSeed() ^ p.asLong()).nextInt(12);
        Map<BlockPos,BlockState> batch = new LinkedHashMap<>();
        for (int i=1; i<SEED; i++) {
            Part a = PARTS[i];
            if (a.group()!=group) continue;
            var q = p.offset(a.x(),a.y(),a.z());
            var old = l.getBlockState(q);
            boolean tall = java.util.Arrays.stream(a.boxes()).anyMatch(box -> box[4]>16);
            if ((tall && (!free(l.getBlockState(q.above()))
                    || !l.getEntities(null,new net.minecraft.world.phys.AABB(q.above())).isEmpty()))
                    || (!q.equals(p) && !free(old)) || (a.y()==0 && !l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP))
                    || (a.cave() && !free(l.getBlockState(q.south())))
                    || !l.getEntities(null,new net.minecraft.world.phys.AABB(q)).isEmpty()) {
                batch.clear();
                batch.put(p,s.setValue(PART,1));
                break;
            }
            batch.put(q,(a.cave()?CAVE:ROCK).get().defaultBlockState().setValue(PART,i)
                    .setValue(WATERLOGGED,!old.getFluidState().isEmpty()));
        }
        batch.forEach((q,state)->l.setBlock(q,state,2));
        batch.forEach((q,state)->{
            if (cave(state)) l.scheduleTick(q,CAVE.get(),1);
            l.updateNeighborsAt(q,state.getBlock());
        });
    }

    @Override protected List<ItemStack> getDrops(BlockState s,LootParams.Builder params) {
        return s.getValue(PART)==0 ? List.of(new ItemStack(this)) : List.of();
    }

    @Override protected void onRemove(BlockState s,Level level,BlockPos p,BlockState next,boolean moving) {
        super.onRemove(s,level,p,next,moving);
        if (!(level instanceof ServerLevel l) || next.is(this)) return;
        int id = s.getValue(PART);
        if (id==0) return;
        if (id==SEED) { if (!cave(next)) popResource(l,p,new ItemStack(this)); return; }
        Part a = PARTS[id];
        var root = p.offset(-a.x(),-a.y(),-a.z());
        var data = Reefs.get(l);
        if (!data.breaking.add(root)) return;
        try {
            for (int i=1;i<SEED;i++) {
                Part b = PARTS[i];
                if (b.group()!=a.group()) continue;
                var q = root.offset(b.x(),b.y(),b.z());
                var block = (b.cave()?CAVE:ROCK).get();
                if (i!=id) {
                    var old = l.getBlockState(q);
                    if (!old.is(block) || old.getValue(PART)!=i) continue;
                    l.setBlockAndUpdate(q,old.getFluidState().createLegacyBlock());
                }
                if (b.cave()) data.destroy(l,q);
                popResource(l,p,new ItemStack(block));
            }
        } finally { data.breaking.remove(root); }
    }
}
