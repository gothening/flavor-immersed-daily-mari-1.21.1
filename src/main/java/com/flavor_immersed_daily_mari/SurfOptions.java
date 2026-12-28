package com.flavor_immersed_daily_mari;

import net.neoforged.neoforge.common.ModConfigSpec;

final class SurfOptions {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue ON = B.comment("Render waves locally.").define("waves", true);
    static final ModConfigSpec.BooleanValue TIDES = B.comment("Show large tides.").define("largeTides", true);
    static final ModConfigSpec.BooleanValue LITE = B.comment("Use simplified waves.").define("simpleWaves", false);
    static final ModConfigSpec.IntValue RANGE = B.comment("Wave rendering range in blocks.").defineInRange("waveDistance", 32, 8, 80);
    static final ModConfigSpec.IntValue LIMIT = B.comment("Particle budget per tick.").defineInRange("particlesPerTick", 32, 0, 128);
    static final ModConfigSpec.IntValue DURATION = B.comment("Tide duration in ticks.").defineInRange("tideTicks", 600, 60, 3000);
    static final ModConfigSpec.DoubleValue DENSITY = B.comment("Wave density multiplier.").defineInRange("waveDensity", 1.0, 0, 2);
    static final ModConfigSpec SPEC = B.build();
    static java.util.function.BooleanSupplier bubble = () -> false;
}
