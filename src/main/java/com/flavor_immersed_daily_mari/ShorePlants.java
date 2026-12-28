package com.flavor_immersed_daily_mari;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

final class ShorePlants {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(Mari.ID);
    private record Plant(String kind,String climate,DeferredBlock<? extends Block> block) {}
    private static final Map<String,Plant> ALL=new LinkedHashMap<>();
    private static final TagKey<Block> REPLACE=CoastalEcology.blockTag(Mari.id("shore_moss_replaceable"));

    static void define(String id,String kind,String climate) {
        var entry=BLOCKS.register(id,()->switch(kind) {
            case "algae" -> new Alga();
            case "fern" -> new Fern();
            default -> new Moss(id,kind.equals("carpet"));
        });
        ALL.put(id,new Plant(kind,climate,entry));
    }

    static java.util.Set<String> ids() { return ALL.keySet(); }

    static void register(IEventBus bus,DeferredRegister.Items items) {
        GeneratedPlants.register();
        BLOCKS.register(bus);
        ALL.values().forEach(p->items.registerSimpleBlockItem(p.block()));
    }

    private static final class Alga extends GlowLichenBlock {
        Alga() {
            super(Properties.ofFullCopy(Blocks.GLOW_LICHEN).lightLevel(s->0).noCollission());
        }
        @Override protected boolean canBeReplaced(BlockState state,BlockPlaceContext ctx) {
            return !ctx.getItemInHand().is(asItem()) || availableFaces(state).size()<6;
        }
        @Override protected BlockState updateShape(BlockState s,Direction face,BlockState other,LevelAccessor l,BlockPos p,BlockPos q) {
            var result=super.updateShape(s,face,other,l,p,q);
            return result.isAir() && s.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : result;
        }
    }

    private static final class Fern extends BushBlock implements BonemealableBlock {
        Fern() { super(Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS)); }
        @Override protected com.mojang.serialization.MapCodec<? extends BushBlock> codec() {
            return simpleCodec(props->new Fern());
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) {
            return box(2,0,2,14,15,14);
        }
        @Override protected boolean mayPlaceOn(BlockState s,BlockGetter l,BlockPos p) {
            return super.mayPlaceOn(s,l,p) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL)
                    || s.is(Blocks.STONE) || s.getBlock() instanceof Moss m && !m.carpet;
        }
        @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s) { return true; }
        @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s) { return true; }
        @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s) {
            for (int i=0;i<24;i++) {
                var q=p.offset(r.nextInt(7)-3,r.nextInt(3)-1,r.nextInt(7)-3);
                if (CoastalEcology.loaded(l,q) && l.isEmptyBlock(q) && s.canSurvive(l,q)) l.setBlockAndUpdate(q,s);
            }
        }
    }

    private static final class Moss extends Block implements SimpleWaterloggedBlock,BonemealableBlock {
        private final boolean carpet;
        private final String id;
        Moss(String id,boolean carpet) {
            super(carpet?Properties.ofFullCopy(Blocks.MOSS_CARPET):Properties.ofFullCopy(Blocks.MOSS_BLOCK).randomTicks());
            this.id=id;
            this.carpet=carpet;
            registerDefaultState(defaultBlockState().setValue(WATERLOGGED,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(WATERLOGGED); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return defaultBlockState().setValue(WATERLOGGED,ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
        }
        @Override protected FluidState getFluidState(BlockState s) {
            return s.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):Fluids.EMPTY.defaultFluidState();
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c) {
            return carpet?box(0,0,0,16,1,16):Shapes.block();
        }
        @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p) {
            return !carpet || l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP);
        }
        @Override protected BlockState updateShape(BlockState s,Direction face,BlockState other,LevelAccessor l,BlockPos p,BlockPos q) {
            if (s.getValue(WATERLOGGED)) l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));
            if (face==Direction.DOWN && !s.canSurvive(l,p)) return s.getFluidState().createLegacyBlock();
            return s;
        }
        @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s) {
            return !carpet && (l.getBlockState(p.above()).isAir() || l.getBlockState(p.above()).is(Blocks.WATER));
        }
        @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s) { return true; }
        @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s) {
            for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
                if (x*x+z*z>13+r.nextInt(7)) continue;
                for (int dy=1;dy>=-1;dy--) {
                    var q=p.offset(x,dy,z);
                    if (!CoastalEcology.loaded(l,q)) break;
                    var ground=l.getBlockState(q);
                    if (ground.isAir() || ground.is(Blocks.WATER)) continue;
                    var above=l.getBlockState(q.above());
                    if (!above.isAir() && !above.is(Blocks.WATER)) break;
                    if (!q.equals(p) && (!ground.is(REPLACE) || ground.hasBlockEntity()
                            || ground.getBlock() instanceof ReefBlock || ground.getBlock() instanceof SeaweedSand)) break;
                    if (!q.equals(p) && !l.setBlockAndUpdate(q,defaultBlockState())) break;
                    if (r.nextInt(3)==0) cover(l,q,above,r);
                    break;
                }
            }
        }
        void cover(LevelAccessor l,BlockPos p,BlockState above,RandomSource r) {
            boolean wet=above.is(Blocks.WATER) && above.getFluidState().isSource();
            if (!above.isAir() && !wet) return;
            var tile=ALL.get(id.replace("_block","_carpet")).block().get().defaultBlockState().setValue(WATERLOGGED,wet);
            if (wet && r.nextBoolean()) tile=Blocks.SEAGRASS.defaultBlockState();
            if (tile.canSurvive(l,p.above())) l.setBlock(p.above(),tile,3);
        }
        @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r) {
            if (!carpet && r.nextInt(12)==0 && l.getBlockState(p.above()).is(Blocks.WATER)
                    && l.getFluidState(p.above()).isSource()) l.setBlockAndUpdate(p.above(),Blocks.SEAGRASS.defaultBlockState());
        }
    }

    static void populate(ChunkAccess chunk,long seed,int sea,ShoalWorldgen layout) {
        for (int x=0;x<16;x++) for (int z=0;z<16;z++) {
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,x,z);
            if (y<sea-5 || y>sea+2) continue;
            var ground=chunk.getPos().getBlockAt(x,y,z);
            var p=ground.above();
            var old=chunk.getBlockState(p);
            boolean wet=old.is(Blocks.WATER) && old.getFluidState().isSource();
            if (!wet && !old.isAir()) continue;
            var base=chunk.getBlockState(ground);
            if (base.is(SeaweedSand.SAND.get()) && base.getValue(SeaweedSand.INITIAL)) continue;
            if (!(base.is(REPLACE) || base.is(SeaweedSand.SAND.get())) || base.hasBlockEntity()
                    || base.getBlock() instanceof ReefBlock) continue;
            int u=p.getX()>>2,v=p.getZ()>>2;
            var biome=chunk.getNoiseBiome(u,sea>>2,v);
            boolean shoal=biome.is(ShoalWorldgen.SHOAL);
            if (!shoal && !biome.is(BiomeTags.IS_OCEAN) && !biome.is(CoastalEcology.biomeTag(Mari.id("shoal_coasts")))) continue;
            var r=RandomSource.create(seed ^ net.minecraft.util.Mth.getSeed(p) ^ 0x780326abL);
            if (r.nextInt(shoal?10:55)!=0) continue;
            var climate=shoal?layout.sample(u,v):new ShoreClimate(biome,biome);
            if (climate==null) continue;
            boolean warm=climate.ocean().is(CoastalEcology.Region.WARM_OCEAN.biomes)
                    || !climate.ocean().is(CoastalEcology.Region.COLD_OCEAN.biomes) && climate.coast().value().getBaseTemperature()>=1;
            boolean marsh=climate.coast().is(CoastalEcology.Region.MANGROVE_MUDFLAT.biomes);
            Plant selected=null;
            int total=0;
            for (var plant:ALL.values()) {
                if (switch(plant.climate()) {case "warm"->!warm; case "cool"->warm; case "marsh"->!marsh; default->false;}) continue;
                if (plant.kind().equals("carpet") || plant.kind().equals("fern") && (wet || y<sea-1)
                        || plant.kind().equals("moss") && (base.getBlock() instanceof SeaweedSand || y<sea-2)) continue;
                int weight=plant.kind().equals("algae")?(wet?5:1):5;
                total+=weight;
                if (r.nextInt(total)<weight) selected=plant;
            }
            if (selected==null || !CoastalSettings.allow(selected.block().getId().getPath(), r)) continue;
            var block=selected.block().get();
            if (block instanceof Moss moss) {
                chunk.setBlockState(ground,moss.defaultBlockState(),false);
                if (r.nextBoolean()) {
                    var tile=ALL.get(moss.id.replace("_block","_carpet")).block().get();
                    if (!CoastalSettings.allow(moss.id.replace("_block","_carpet"), r)) continue;
                    chunk.setBlockState(p,tile.defaultBlockState().setValue(WATERLOGGED,wet),false);
                }
            } else if (block instanceof Alga algae) {
                var state=algae.getStateForPlacement(old,chunk,p,Direction.DOWN);
                if (state!=null) chunk.setBlockState(p,state,false);
            } else if (block instanceof Fern fern && fern.mayPlaceOn(base,chunk,ground))
                chunk.setBlockState(p,fern.defaultBlockState(),false);
        }
    }
}