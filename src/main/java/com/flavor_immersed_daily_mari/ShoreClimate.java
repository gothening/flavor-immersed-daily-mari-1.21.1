package com.flavor_immersed_daily_mari;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.server.level.ServerLevel;
import com.flavor_immersed_daily_mari.mixin.BiomeTemperature;

public record ShoreClimate(Holder<Biome> coast, Holder<Biome> ocean) {
    public static ShoreClimate at(ServerLevel level, BlockPos pos) {
        var layout = ShoalWorldgen.layout(level.getChunkSource().getGenerator().getBiomeSource());
        var biome = level.getBiome(pos);
        if (layout != null && biome.is(ShoalWorldgen.SHOAL)) {
            // Reuse vanilla's exact zoom seed and selected quart at fuzzy borders.
            class Selected implements net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource {
                ShoreClimate sample;
                public Holder<Biome> getNoiseBiome(int x, int y, int z) {
                    sample = layout.sample(x, z);
                    return biome;
                }
            }
            var selected = new Selected();
            level.getBiomeManager().withDifferentSource(selected).getBiome(pos);
            if (selected.sample != null) return selected.sample;
        }
        return new ShoreClimate(biome, biome);
    }

    public float temperature(BlockPos pos, boolean aquatic) {
        return ((BiomeTemperature)(Object)(aquatic ? ocean : coast).value()).mari$temperature(pos);
    }
}
