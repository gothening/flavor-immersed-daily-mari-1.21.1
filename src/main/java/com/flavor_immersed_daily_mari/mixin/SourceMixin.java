package com.flavor_immersed_daily_mari.mixin;

import com.flavor_immersed_daily_mari.ShoalWorldgen;
import net.minecraft.world.level.biome.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.core.Holder;

@Mixin(MultiNoiseBiomeSource.class)
abstract class SourceMixin {
    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;", at = @At("RETURN"), cancellable = true)
    private void mari$shore(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> result) {
        var layout = ShoalWorldgen.layout((BiomeSource)(Object)this);
        if (layout != null && layout.replaces(x, y, z, result.getReturnValue())) result.setReturnValue(layout.shoal);
    }
}
