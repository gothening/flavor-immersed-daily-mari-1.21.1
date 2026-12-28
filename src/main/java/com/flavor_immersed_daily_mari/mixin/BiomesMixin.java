package com.flavor_immersed_daily_mari.mixin;

import com.flavor_immersed_daily_mari.ShoalWorldgen;
import net.minecraft.world.level.biome.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;
import net.minecraft.core.Holder;

@Mixin(BiomeSource.class)
abstract class BiomesMixin {
    @Inject(method = "possibleBiomes", at = @At("RETURN"), cancellable = true)
    private void mari$include(CallbackInfoReturnable<Set<Holder<Biome>>> result) {
        var layout = ShoalWorldgen.layout((BiomeSource)(Object)this);
        if (layout == null) return;
        var all = new LinkedHashSet<>(result.getReturnValue());
        all.add(layout.shoal);
        result.setReturnValue(Collections.unmodifiableSet(all));
    }
}
