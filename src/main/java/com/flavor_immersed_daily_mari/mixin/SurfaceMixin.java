package com.flavor_immersed_daily_mari.mixin;

import com.flavor_immersed_daily_mari.ShoalWorldgen;
import net.minecraft.world.level.biome.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.*;

@Mixin(NoiseBasedChunkGenerator.class)
abstract class SurfaceMixin {
    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("RETURN"))
    private void mari$surface(WorldGenRegion region, StructureManager structures, RandomState random,
                              ChunkAccess chunk, CallbackInfo callback) {
        var layout = ShoalWorldgen.layout(((NoiseBasedChunkGenerator)(Object)this).getBiomeSource());
        if (layout != null) layout.shape(chunk);
    }
}
