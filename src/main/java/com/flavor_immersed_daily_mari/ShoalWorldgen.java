package com.flavor_immersed_daily_mari;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.*;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.level.LevelEvent;

public final class ShoalWorldgen {
    public static final ResourceKey<Biome> SHOAL = ResourceKey.create(Registries.BIOME, Mari.id("shoal"));
    static final TagKey<Biome> COAST = TagKey.create(Registries.BIOME, Mari.id("shoal_coasts"));
    private static final String KEY = "flavor_immersed_daily_mari_shoal";
    private static final Map<BiomeSource, ShoalWorldgen> ACTIVE = Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Long, Shoreline.Kind> kinds = new java.util.concurrent.ConcurrentHashMap<>();
    private final MultiNoiseBiomeSource source;
    private final Climate.Sampler sampler;
    private final int sea;
    private final long seed;
    public final Holder<Biome> shoal;

    private ShoalWorldgen(ServerLevel level, MultiNoiseBiomeSource source) {
        this.source = source;
        sampler = level.getChunkSource().randomState().sampler();
        sea = level.getChunkSource().getGenerator().getSeaLevel();
        seed = level.getSeed();
        shoal = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(SHOAL);
    }

    private static final class Marker extends SavedData {
        private final int version;
        Marker(int version) { this.version = version; }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
            tag.putInt("version", version);
            return tag;
        }
    }

    static void load(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || !(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator)
                || !(generator.getBiomeSource() instanceof MultiNoiseBiomeSource source)) return;
        var storage = level.getDataStorage();
        var marker = storage.get(new SavedData.Factory<>(() -> new Marker(1),
                (tag, provider) -> new Marker(tag.getInt("version"))), KEY);
        if (marker == null && !level.getServer().getWorldData().overworldData().isInitialized()) {
            marker = new Marker(1);
            marker.setDirty();
            storage.set(KEY, marker);
            storage.save();
        }
        if (marker != null && marker.version == 1) ACTIVE.put(source, new ShoalWorldgen(level, source));
    }

    static void reload(net.neoforged.neoforge.event.TagsUpdatedEvent event) {
        synchronized (ACTIVE) {
            ACTIVE.values().forEach(layout -> layout.kinds.clear());
        }
    }

    static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD)
            ACTIVE.remove(level.getChunkSource().getGenerator().getBiomeSource());
    }

    static void spawns(LevelEvent.PotentialSpawns event) {
        if (event.getMobCategory() == MobCategory.MONSTER && event.getLevel() instanceof ServerLevel level
                && level.dimension() == Level.OVERWORLD && CoastalEcology.loaded(level, event.getPos())
                && level.getBiome(event.getPos()).is(SHOAL)) event.setCanceled(true);
    }

    static void finalizeSpawn(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) {
        if (event.getSpawnType() != net.minecraft.world.entity.MobSpawnType.NATURAL
                || event.getEntity().getType().getCategory() != MobCategory.MONSTER
                || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        var pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (CoastalEcology.loaded(level, pos) && level.getBiome(pos).is(SHOAL)) event.setSpawnCancelled(true);
    }

    public static ShoalWorldgen layout(BiomeSource source) { return ACTIVE.get(source); }

    private Holder<Biome> raw(int x, int z) {
        return source.getNoiseBiome(sampler.sample(x, sea >> 2, z));
    }

    private Shoreline.Kind kind(int x, int z) {
        if (kinds.size() > 32768) kinds.clear();
        return kinds.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(x, z), key -> classify(x, z));
    }

    private Shoreline.Kind classify(int x, int z) {
        var biome = raw(x, z);
        if (biome.is(BiomeTags.IS_RIVER)) return Shoreline.Kind.OTHER;
        if (biome.is(BiomeTags.IS_OCEAN)) return Shoreline.Kind.OCEAN;
        return biome.is(COAST) ? Shoreline.Kind.COAST : Shoreline.Kind.OTHER;
    }

    public ShoreClimate sample(int x, int z) {
        var edge = Shoreline.find(this::kind, x, z);
        return edge == null ? null : new ShoreClimate(raw(x + edge.dx(), z + edge.dz()), raw(x, z));
    }

    public boolean replaces(int x, int y, int z, Holder<Biome> original) {
        return Math.abs(y - (sea >> 2)) <= 2 && original.is(BiomeTags.IS_OCEAN) && sample(x, z) != null;
    }

    public record Column(ChunkAccess chunk, BlockPos surface, ShoreClimate climate) {}

    public void forEachColumn(ChunkAccess chunk, Consumer<Column> action) {
        var start = chunk.getPos();
        for (int qx = 0; qx < 4; qx++) for (int qz = 0; qz < 4; qz++) {
            int x = start.getMinBlockX() + qx * 4;
            int z = start.getMinBlockZ() + qz * 4;
            if (!chunk.getNoiseBiome(x >> 2, sea >> 2, z >> 2).is(SHOAL)) continue;
            var climate = sample(x >> 2, z >> 2);
            if (climate == null) continue;
            for (int i = x; i < x + 4; i++) for (int j = z; j < z + 4; j++) {
                action.accept(new Column(chunk, new BlockPos(i, Shoreline.floor(seed, i, j, sea), j), climate));
            }
        }
    }

    public void shape(ChunkAccess chunk) {
        for (int i = 0; i < 16; i++) for (int k = 0; k < 16; k++) {
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, i, k);
            if (y < sea - 1 - CoastalSettings.maxWaterDepth.get() || y > sea + 3) continue;
            var pos = chunk.getPos().getBlockAt(i, y, k);
            var biome = chunk.getNoiseBiome(pos.getX() >> 2, y >> 2, pos.getZ() >> 2);
            if (biome.is(SHOAL) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_DEEP_OCEAN)) continue;
            var floor = chunk.getBlockState(pos);
            if (!floor.is(Blocks.SAND) && !floor.is(Blocks.GRASS_BLOCK) && !floor.is(Blocks.DIRT)
                    && !floor.is(Blocks.GRAVEL) && !floor.is(Blocks.STONE)) continue;
            boolean ocean = biome.is(BiomeTags.IS_OCEAN);
            if (!ocean && !biome.is(COAST) && floor.is(Blocks.SAND)) continue;
            int distance = distance(pos, ocean ? Shoreline.Kind.COAST : Shoreline.Kind.OCEAN);
            int limit = CoastalSettings.maxCoastDistance.get();
            boolean shallow = y < sea - 1 && (ocean || biome.is(COAST));
            if (limit >= 0 ? distance <= limit : shallow || distance <= (biome.is(COAST) ? 6 : 3)) algae(chunk,pos,false,distance);
        }
        forEachColumn(chunk, column -> {
            var top = column.surface();
            int bottom = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, top.getX() & 15, top.getZ() & 15);
            if (bottom > sea + 1 || bottom < sea - 48) return;
            for (int y = Math.min(bottom, top.getY()); y <= Math.max(bottom, sea - 1); y++) {
                var state = chunk.getBlockState(top.atY(y));
                if (!(state.isAir() || state.is(Blocks.WATER) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                        || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(BlockTags.DIRT))) return;
            }
            for (int y = bottom; y > top.getY(); y--)
                chunk.setBlockState(top.atY(y), (y < sea ? Blocks.WATER : Blocks.AIR).defaultBlockState(), false);
            if (top.getY() < sea - 1)
                chunk.setBlockState(top.above(), Blocks.WATER.defaultBlockState(), false);
            for (int y = Math.min(bottom + 1, top.getY()); y <= top.getY(); y++)
                chunk.setBlockState(top.atY(y), (y == top.getY() ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState(), false);
            // Preserve substrate specialists on a fraction of the original shore.
            var coast = column.climate().coast();
            int limit = CoastalSettings.maxCoastDistance.get();
            if (limit >= 0 && distance(top, Shoreline.Kind.COAST) > limit) return;
            int patch = Math.floorMod(net.minecraft.util.Mth.getSeed(top) ^ seed, 100);
            if (patch < 35 && coast.is(CoastalEcology.Region.MANGROVE_MUDFLAT.biomes))
                chunk.setBlockState(top, Blocks.MUD.defaultBlockState(), false);
            else if (patch < (coast.is(CoastalEcology.Region.ROCKY_SHORE.biomes) ? 40 : 10)) {
                chunk.setBlockState(top, Blocks.STONE.defaultBlockState(), false);
                algae(chunk, top, true, 0);
            } else algae(chunk, top, true, 0);
        });
        ReefBlock.seed(chunk, seed, sea);
        ShorePlants.populate(chunk, seed, sea, this);
    }

    private int distance(BlockPos pos, Shoreline.Kind wanted) {
        int limit = CoastalSettings.maxCoastDistance.get();
        if (limit >= 0) {
            int best = limit + 1;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int coord = d.getStepX() == 0 ? pos.getZ() : pos.getX();
                int first = d.getStepX() + d.getStepZ() > 0 ? 4 - (coord & 3) : 1 + (coord & 3);
                for (int n = first; n < best; n += 4) {
                    var p = pos.relative(d, n);
                    if (kind(p.getX() >> 2, p.getZ() >> 2) == wanted) best = n;
                }
            }
            return best;
        }
        for (int radius=1; radius<=6; radius++) {
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (kind((pos.getX()>>2)+radius*d.getStepX(),(pos.getZ()>>2)+radius*d.getStepZ())==wanted)
                    return radius;
        }
        return 7;
    }

    private static final Map<ChunkAccess, BitSet> RESTORED_ROWS = Collections.synchronizedMap(new WeakHashMap<>());

    // Revisit a bounded strip of the loaded shoreline after other mods finish decorating.
    static void restoreShallows(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || level.players().isEmpty()) return;
        long tick = level.getGameTime();
        var player = level.players().get(Math.floorMod(tick, level.players().size()));
        if (player.isSpectator() || Math.abs(player.getY() - level.getSeaLevel()) > 24) return;
        int index = Math.floorMod(tick / level.players().size(), 400);
        int chunkX = (player.getBlockX() >> 4) - 2 + index % 5;
        int chunkZ = (player.getBlockZ() >> 4) - 2 + index / 80;
        var chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null) return;
        int row = index / 5 % 16;
        var visited = RESTORED_ROWS.computeIfAbsent(chunk, ignored -> new BitSet(16));
        if (visited.get(row)) return;
        visited.set(row);
        int z = (chunkZ << 4) + row;
        for (int i = 0; i < 16; i++) {
            int x = (chunkX << 4) + i;
            var surface = new BlockPos(x, level.getSeaLevel() - 1, z);
            if (!CoastalEcology.loaded(level, surface) || !level.isEmptyBlock(surface.above())
                    || !SeaweedSand.source(level, surface)) continue;
            var biome = level.getBiome(surface);
            if (!biome.is(COAST) && !biome.is(SHOAL) && !biome.is(BiomeTags.IS_OCEAN)) continue;
            var bottom = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, surface).below();
            int depth = surface.getY() - bottom.getY();
            if (depth < 1 || depth > CoastalSettings.maxWaterDepth.get()) continue;
            int limit = CoastalSettings.maxCoastDistance.get();
            if (limit >= 0) {
                if (!withinCoast(level, surface, limit)) continue;
            }
            var floor = level.getBlockState(bottom);
            if (!floor.is(Blocks.SAND) && !floor.is(Blocks.GRAVEL) && !floor.is(Blocks.STONE)) continue;
            boolean water = true;
            for (int y = 1; y <= depth; y++) {
                if (!level.getFluidState(bottom.above(y)).is(FluidTags.WATER)
                        || !level.getFluidState(bottom.above(y)).isSource()) water = false;
            }
            if (!water) continue;
            if (floor.is(Blocks.SAND)) {
                if (!CoastalSettings.replaceSand.get()) continue;
                int chance = CoastalSettings.sandPercent.get();
                if (chance < 0) chance = depth == 1 ? CoastalSettings.oneDeep.get() : CoastalSettings.twoDeep.get();
                int roll = CoastalSettings.sandPercent.get() < 0
                        ? Math.floorMod(net.minecraft.util.Mth.getSeed(bottom) ^ level.getSeed(), 100)
                        : Shoreline.patch(level.getSeed(), x, z);
                if (roll >= chance) continue;
                boolean seedBurrow = CoastalSettings.initialBurrows.get() && level.random.nextInt(100) < CoastalSettings.initialBurrowPercent.get();
                var sand = SeaweedSand.state(false, false).setValue(SeaweedSand.INITIAL, seedBurrow);
                if (level.setBlock(bottom, sand, 2) && seedBurrow) level.scheduleTick(bottom, SeaweedSand.SAND.get(), 1);
            } else {
                int chance = CoastalSettings.coverPercent(floor.getBlock());
                if (Shoreline.patch(level.getSeed(), x, z) >= chance) continue;
                var block = floor.is(Blocks.GRAVEL) ? SeaweedSand.GRAVEL : SeaweedSand.STONE;
                level.setBlock(bottom, block.get().defaultBlockState(), 2);
            }
        }
    }

    static boolean withinCoast(ServerLevel level, BlockPos pos, int limit) {
        var biome = level.getBiome(pos);
        boolean ocean = biome.is(SHOAL) || biome.is(BiomeTags.IS_OCEAN);
        var layout = layout(level.getChunkSource().getGenerator().getBiomeSource());
        if (layout != null) return layout.distance(pos, ocean ? Shoreline.Kind.COAST : Shoreline.Kind.OCEAN) <= limit;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int n = 1; n <= limit; n++) {
                var p = pos.relative(d, n);
                if (!CoastalEcology.loaded(level, p)) break;
                if (level.getBiome(p).is(ocean ? COAST : BiomeTags.IS_OCEAN)) return true;
            }
        }
        return false;
    }

    private void algae(ChunkAccess chunk, BlockPos pos, boolean shoalColumn, int distance) {
        int depth=0;
        int maxDepth = CoastalSettings.maxWaterDepth.get();
        while (depth<=maxDepth && chunk.getBlockState(pos.above(depth+1)).is(Blocks.WATER)
                && chunk.getFluidState(pos.above(depth+1)).isSource()) depth++;
        if (depth>maxDepth || !chunk.getBlockState(pos.above(depth+1)).isAir()) return;
        if (depth>0 && pos.getY()+depth!=sea-1) return;
        var floor = chunk.getBlockState(pos);
        if (floor.is(Blocks.GRAVEL) || floor.is(Blocks.STONE)) {
            if (Shoreline.patch(seed, pos.getX(), pos.getZ()) >= CoastalSettings.coverPercent(floor.getBlock())) return;
            var cover = floor.is(Blocks.GRAVEL) ? SeaweedSand.GRAVEL : SeaweedSand.STONE;
            chunk.setBlockState(pos, cover.get().defaultBlockState(), false);
            return;
        }
        boolean soil = !floor.is(Blocks.SAND);
        if (!(soil ? CoastalSettings.replaceDirt : CoastalSettings.replaceSand).get()) return;
        int chance = CoastalSettings.coverPercent(floor.getBlock());
        if (CoastalSettings.maxCoastDistance.get() >= 0) distance = (distance + 3) / 4;
        if (chance < 0) chance = depth==1 ? CoastalSettings.oneDeep.get() : depth>=2 ? CoastalSettings.twoDeep.get()
                : soil ? CoastalSettings.dirt.get()*Math.clamp(7-distance, 1, 5)/5
                : shoalColumn ? CoastalSettings.shoalSand.get()
                : distance<=3 ? CoastalSettings.nearSand.get() : CoastalSettings.farSand.get();
        if (Shoreline.patch(seed,pos.getX(),pos.getZ())>=chance) return;
        if (soil) {
            chunk.setBlockState(pos,SeaweedSand.DIRT.get().defaultBlockState(),false);
            return;
        }
        var random = net.minecraft.util.RandomSource.create(net.minecraft.util.Mth.getSeed(pos) ^ seed);
        boolean candidate = CoastalSettings.initialBurrows.get() && random.nextInt(100) < CoastalSettings.initialBurrowPercent.get();
        var state = SeaweedSand.state(false, depth==0).setValue(SeaweedSand.INITIAL, candidate);
        chunk.setBlockState(pos, state, false);
        chunk.getBlockTicks().schedule(new net.minecraft.world.ticks.ScheduledTick<>(
                SeaweedSand.SAND.get(), pos, 1L, pos.asLong()));
    }
}
