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
                case MANGROVE_MUDFLAT -> ground.is(MUD) || ground.is(SAND) || ground.is(ROCK);
                case ESTUARY -> ground.is(MUD);
            };
        }
    }

    record Site(int depth, Holder<Biome> biome, BlockState ground, EnumSet<Region> regions) {
        boolean accepts(CoastalSpecies.Habitat habitat) {
            return regions.contains(habitat.region()) && CoastalSettings.regionEnabled(habitat.region())
                    && habitat.biomeFilter().map(id -> biome.is(biomeTag(id))).orElse(true)
                    && habitat.substrates().stream().anyMatch(id -> ground.is(blockTag(id)));
        }
    }

    private CoastalEcology() {}

    static Site inspect(ServerLevel level, BlockPos pos) {
        if (!loaded(level, pos) || pos.getY() <= level.getMinBuildHeight()) return null;
        int depth = 0;
        // Count contiguous water instead of treating a bridge or mangrove canopy as water.
        while (depth <= 32 && level.getFluidState(pos.above(depth)).is(FluidTags.WATER)) depth++;
        if (depth > 32 || (depth == 0 && !level.getBlockState(pos).isAir())) return null;
        var ground = level.getBlockState(pos.below());
        if (!ground.isFaceSturdy(level, pos.below(), Direction.UP)) return null;
        var biome = level.getBiome(pos);
        var regions = EnumSet.noneOf(Region.class);
        for (var region : Region.values()) {
            if (biome.is(region.biomes) && region.accepts(ground)) regions.add(region);
        }
        return new Site(depth, biome, ground, regions);
    }

    static boolean loaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    static TagKey<Block> blockTag(ResourceLocation id) { return TagKey.create(Registries.BLOCK, id); }
    static TagKey<Biome> biomeTag(ResourceLocation id) { return TagKey.create(Registries.BIOME, id); }
}
