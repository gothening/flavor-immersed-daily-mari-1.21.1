package com.flavor_immersed_daily_mari;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

final class CoastalEcology {
    static final int MAX_WATER_DEPTH = 64;
    static final TagKey<Block> COVER = blockTag(Mari.id("coastal_spawn_substrates"));
    static final TagKey<Block> SAND = blockTag(Mari.id("substrate/sand"));
    static final TagKey<Block> ROCK = blockTag(Mari.id("crab_substrate"));
    static final TagKey<Block> MUD = blockTag(Mari.id("substrate/mud"));

    enum Region implements StringRepresentable {
        SANDY_SHORE("sandy_shore"), ROCKY_SHORE("rocky_shore"), WARM_OCEAN("warm_ocean"),
        COLD_OCEAN("cold_ocean"), MANGROVE_MUDFLAT("mangrove_mudflat"), ESTUARY("estuary");

        static final Codec<Region> CODEC = StringRepresentable.fromEnum(Region::values);
        final TagKey<Biome> biomes;
        private final String name;

        Region(String name) {
            this.name = name;
            this.biomes = biomeTag(Mari.id("ecology/" + name));
        }

        @Override public String getSerializedName() { return name; }

        boolean accepts(BlockState ground) {
            return switch (this) {
                case SANDY_SHORE -> ground.is(SAND);
                case ROCKY_SHORE -> ground.is(ROCK);
                case WARM_OCEAN, COLD_OCEAN -> true;
                case MANGROVE_MUDFLAT -> ground.is(SeaweedSand.DIRT.get()) || ground.is(MUD) || ground.is(SAND) || ground.is(ROCK);
                case ESTUARY -> ground.is(MUD) || ground.is(SeaweedSand.DIRT.get());
            };
        }
    }

    record Site(int depth, Holder<Biome> biome, Holder<Biome> coast, BlockState ground, EnumSet<Region> regions) {
        boolean accepts(CoastalSpecies.Habitat habitat) {
            return regions.contains(habitat.region()) && CoastalSettings.regionEnabled(habitat.region())
                    && habitat.biomeFilter().map(id -> biome.is(biomeTag(id)) || coast.is(biomeTag(id))).orElse(true)
                    && habitat.substrates().stream().anyMatch(id -> ground.is(blockTag(id)) || ground.is(SeaweedSand.DIRT.get()) && id.equals(Mari.id("substrate/mud")));
        }
    }

    private CoastalEcology() {}

    static Site inspect(ServerLevel level, BlockPos pos) {
        if (!loaded(level, pos)) { CoastalSpawnDiagnostics.reject(level, "chunk_not_loaded"); return null; }
        if (pos.getY() <= level.getMinBuildHeight()) { CoastalSpawnDiagnostics.reject(level, "below_build_height"); return null; }
        int depth = 0;
        // Count contiguous water instead of treating a bridge or mangrove canopy as water.
        while (depth <= MAX_WATER_DEPTH && level.getFluidState(pos.above(depth)).is(FluidTags.WATER)) depth++;
        if (depth > MAX_WATER_DEPTH) { CoastalSpawnDiagnostics.reject(level, "water_depth_over_scan_limit"); return null; }
        if (depth == 0 && !level.getBlockState(pos).isAir()) { CoastalSpawnDiagnostics.reject(level, "occupied_site"); return null; }
        var ground = level.getBlockState(pos.below());
        if (!ground.is(MUD) && !ground.isFaceSturdy(level, pos.below(), Direction.UP)) { CoastalSpawnDiagnostics.reject(level, "support_face_missing"); return null; }
        var biome = level.getBiome(pos);
        if (ground.is(COVER)) {
            if (!biome.is(ShoalWorldgen.SHOAL) && !biome.is(ShoalWorldgen.COAST)
                    && !biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return null;
            if (depth == 1 && (!level.isEmptyBlock(pos.above()) || pos.getY() != level.getSeaLevel() - 1)) return null;
        }
        var coast = biome;
        if (biome.is(ShoalWorldgen.SHOAL)) {
            var climate = ShoreClimate.at(level, pos);
            coast = climate.coast();
            if (climate.ocean().is(ShoalWorldgen.SHOAL)) return null;
            biome = depth > 0 ? climate.ocean() : climate.coast();
        }
        var regions = EnumSet.noneOf(Region.class);
        boolean biomeMatched = false;
        for (var region : Region.values()) {
            if (biome.is(region.biomes) || coast.is(region.biomes)) { biomeMatched = true; if (region.accepts(ground)) regions.add(region); }
        }
        
        if (ground.is(COVER)) {
            if (ground.is(SAND)) regions.add(Region.SANDY_SHORE);
            if (ground.is(ROCK)) regions.add(Region.ROCKY_SHORE);
        }
        if (regions.isEmpty()) CoastalSpawnDiagnostics.reject(level, biomeMatched ? "substrate_mismatch" : "biome_mismatch");
        return new Site(depth, biome, coast, ground, regions);
    }

    static boolean loaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    static TagKey<Block> blockTag(ResourceLocation id) { return TagKey.create(Registries.BLOCK, id); }
    static TagKey<Biome> biomeTag(ResourceLocation id) { return TagKey.create(Registries.BIOME, id); }
}
