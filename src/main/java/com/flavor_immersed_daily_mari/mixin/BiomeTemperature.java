package com.flavor_immersed_daily_mari.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Biome.class)
public interface BiomeTemperature {
    @Invoker("getHeightAdjustedTemperature") float mari$temperature(BlockPos pos);
}
