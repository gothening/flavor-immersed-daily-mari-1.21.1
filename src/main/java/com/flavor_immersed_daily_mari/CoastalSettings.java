package com.flavor_immersed_daily_mari;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class CoastalSettings {
    static final ModConfigSpec.IntValue shoalSand, oneDeep, twoDeep, nearSand, farSand, dirt, shallowRate, dryRate, twoRate, coastRate, waveHeight, waveWidth, waveTravel, waveTicks, ebbTicks, washCooldown;
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.IntValue argoFishPercent, argoChunkCap, argoAreaCap;
    private static final Map<String, ModConfigSpec.IntValue> spawnPercent = new java.util.HashMap<>();
    static final ModConfigSpec.IntValue sandPercent, dirtPercent, gravelPercent, stonePercent, maxCoastDistance, maxWaterDepth;
    static final ModConfigSpec.BooleanValue giveCoastalGuide;
    static final ModConfigSpec.DoubleValue crabEscapeSpeed;
    static final ModConfigSpec.BooleanValue argoSpawns, waves, replaceDirt, replaceSand, initialBurrows, generateReefs, seaweedSandSpawns;
    static final ModConfigSpec.IntValue initialBurrowPercent, shoalReefOneIn, coastReefOneIn, reefRefillPercent, seaweedSandSpawnPercent;
    static final ModConfigSpec.BooleanValue RENEW;
    static final ModConfigSpec.IntValue PERIOD, ATTEMPTS, TICK_BUDGET, COOLDOWN, LOCAL_LIMIT, CLAM_CAP, CRAB_CAP;
    static final ModConfigSpec.IntValue STATIC_LOCAL_LIMIT, ACTIVE_LOCAL_LIMIT;
    static final ModConfigSpec.DoubleValue MULTIPLIER, ACTIVE_MULTIPLIER, STATIC_MULTIPLIER;
    static final ModConfigSpec.ConfigValue<List<? extends String>> NET_TARGETS;
    private static final Map<CoastalEcology.Region, ModConfigSpec.BooleanValue> REGIONS;

    // Exact pre-0.3 default is treated as a migration sentinel. Pack data then owns ingredient IDs.
    static final List<String> LEGACY_DEFAULT_NET = List.of("king_crab", "brown_crab", "lobster",
            "hairy_crab", "prawn", "mud_crab", "swimming_crab").stream()
            .map(path -> Mari.argo(path) + "=" + Mari.argo("raw_" + path)).toList();

    static int coverPercent(Block block) {
        if (block == Blocks.GRAVEL) return gravelPercent.get();
        if (block == Blocks.STONE) return stonePercent.get();
        return (block == Blocks.SAND ? sandPercent : dirtPercent).get();
    }

    static boolean spreadAllowed(Block block, ServerLevel level, BlockPos pos) {
        int chance = coverPercent(block);
        if (chance == 0 || (chance > 0 && chance < 100 && level.random.nextInt(100) >= chance)) return false;
        int limit = maxCoastDistance.get();
        if (limit >= 0 && !ShoalWorldgen.withinCoast(level, pos, limit)) return false;
        int depth = maxWaterDepth.get();
        for (int i = 1; i <= depth + 1; i++) {
            if (!level.getFluidState(pos.above(i)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("replenishment");
        RENEW = builder.comment("Enable periodic coastal population replenishment.").define("enabled", true);
        PERIOD = builder.comment("Ticks between checks; zero disables replenishment.").defineInRange("period", 200, 0, 72000);
        ATTEMPTS = builder.comment("Spawn attempts per eligible player.").defineInRange("attemptsPerPlayer", 1, 1, 8);
        TICK_BUDGET = builder.comment("Maximum attempts per dimension per tick.").defineInRange("maxAttemptsPerLevelTick", 8, 1, 64);
        COOLDOWN = builder.comment("Ticks before a harvested site can replenish.").defineInRange("harvestCooldownTicks", 200, 0, 72000);
        MULTIPLIER = builder.comment("Overall spawn weight multiplier.").defineInRange("totalMultiplier", 1.0, 0.0, 8.0);
        ACTIVE_MULTIPLIER = builder.comment("Mobile species weight multiplier.").defineInRange("activeMultiplier", 1.0, 0.0, 8.0);
        STATIC_MULTIPLIER = builder.comment("Stationary species weight multiplier.").defineInRange("staticMultiplier", 1.0, 0.0, 8.0);
        LOCAL_LIMIT = builder.comment("Local population cap per species.").defineInRange("maxPerSpeciesLocally", 64, 0, 64);
        STATIC_LOCAL_LIMIT = builder.comment("Local cap for stationary species.").defineInRange("maxStaticLocally", 18, 0, 128);
        ACTIVE_LOCAL_LIMIT = builder.comment("Local cap for mobile species.").defineInRange("maxMobileLocally", 12, 0, 128);
        CRAB_CAP = builder.comment("Local brown crab cap.").defineInRange("brownCrabLocalCap", 3, 0, 30);
        CLAM_CAP = builder.comment("Local Manila clam cap.").defineInRange("manilaClamLocalCap", 5, 0, 30);
        var regions = new EnumMap<CoastalEcology.Region, ModConfigSpec.BooleanValue>(CoastalEcology.Region.class);
        builder.push("regions");
        for (var region : CoastalEcology.Region.values()) {
            regions.put(region, builder.comment("Allow replenishment in this region.").define(region.getSerializedName(), true));
        }
        builder.pop(2);
        REGIONS = Map.copyOf(regions);
        NET_TARGETS = builder.comment("Legacy net allowlist for compatible upstream mobs assigned to the net. Tongs use the species definitions.")
                .defineListAllowEmpty("netTargets", () -> LEGACY_DEFAULT_NET,
                        value -> value instanceof String s && parseMapping(s) != null);
        builder.push("shore");
        builder.comment("Disable fida_spawning.js before enabling argoSpawns.");
        argoSpawns = builder.define("argoSpawns", false);
        waves = builder.comment("Enable wave visuals and wave wash.").define("waves", true);
        replaceDirt = builder.comment("Allow seaweed dirt to replace dirt and grass.").define("replaceDirt", true);
        replaceSand = builder.comment("Allow seaweed sand to replace sand.").define("replaceSand", true);
        initialBurrows = builder.comment("Allow newly generated seaweed sand to seed burrows.").define("initialBurrows", true);
        generateReefs = builder.comment("Generate reef formations.").define("generateReefs", true);
        seaweedSandSpawns = builder.comment("Allow coastal replenishment on seaweed sand.").define("seaweedSandSpawns", true);
        initialBurrowPercent = builder.comment("Percent chance to attempt a burrow on new seaweed sand.").defineInRange("initialBurrowPercent", 5, 0, 100);
        shoalReefOneIn = builder.comment("One reef candidate per N eligible shoal positions on average.").defineInRange("shoalReefOneIn", 97, 1, 100000);
        coastReefOneIn = builder.comment("One reef candidate per N eligible coast positions on average.").defineInRange("coastReefOneIn", 509, 1, 100000);
        reefRefillPercent = builder.comment("Percent chance to refill an eligible vacant reef.").defineInRange("reefRefillPercent", 80, 0, 100);
        seaweedSandSpawnPercent = builder.comment("Percent of replenishment attempts allowed on seaweed sand.").defineInRange("seaweedSandSpawnPercent", 100, 0, 100);
        shoalSand = builder.comment("Dry shoal sand coverage in percent.").defineInRange("shoalSand", 80, 0, 100);
        oneDeep = builder.comment("Coverage under one block of water in percent.").defineInRange("oneDeep", 95, 0, 100);
        twoDeep = builder.comment("Coverage under deeper water in percent.").defineInRange("twoDeep", 65, 0, 100);
        nearSand = builder.comment("Near-shore dry sand coverage in percent.").defineInRange("nearSand", 55, 0, 100);
        farSand = builder.comment("Far-shore dry sand coverage in percent.").defineInRange("farSand", 15, 0, 100);
        dirt = builder.comment("Base dry dirt coverage in percent before distance falloff.").defineInRange("dirt", 75, 0, 100);
        shallowRate = builder.comment("Spawn rate in one-block-deep shoal water, percent of base.").defineInRange("shallowRate", 300, 0, 400);
        dryRate = builder.comment("Dry shoal spawn rate, percent of base.").defineInRange("dryRate", 200, 0, 400);
        twoRate = builder.comment("Deeper shoal spawn rate, percent of base.").defineInRange("twoRate", 150, 0, 400);
        coastRate = builder.comment("Coast spawn rate, percent of base.").defineInRange("coastRate", 125, 0, 400);
        waveHeight = builder.comment("Wave height in hundredths of a block.").defineInRange("waveHeight", 65, 35, 80);
        waveWidth = builder.comment("Wave width in blocks.").defineInRange("waveWidth", 5, 3, 8);
        waveTravel = builder.comment("Wave travel distance in blocks.").defineInRange("waveTravel", 5, 3, 8);
        waveTicks = builder.comment("Wave duration in ticks.").defineInRange("waveTicks", 70, 40, 100);
        ebbTicks = builder.comment("Ebb duration in ticks.").defineInRange("ebbTicks", 600, 1, 12000);
        washCooldown = builder.comment("Wave wash cooldown in ticks.").defineInRange("washCooldown", 400, 100, 24000);
        sandPercent = builder.comment("Sand replacement percent; -1 uses depth and location settings.").defineInRange("sandPercent", -1, -1, 100);
        dirtPercent = builder.comment("Dirt and grass replacement percent; -1 uses depth and distance settings.").defineInRange("dirtPercent", -1, -1, 100);
        gravelPercent = builder.comment("Gravel replacement percent.").defineInRange("gravelPercent", 100, 0, 100);
        stonePercent = builder.comment("Stone replacement percent.").defineInRange("stonePercent", 100, 0, 100);
        maxCoastDistance = builder.comment("Maximum blocks to the coast or ocean biome boundary along a cardinal direction; -1 uses legacy limits, 0 disables coastal replacement.").defineInRange("maxCoastDistance", -1, -1, 64);
        maxWaterDepth = builder.comment("Maximum water blocks above the substrate for coastal replacement; 0 allows dry ground only.").defineInRange("maxWaterDepth", 4, 0, 32);
        giveCoastalGuide = builder.comment("Give the coastal guide once per player on login when Patchouli is available.").define("giveCoastalGuide", true);
        crabEscapeSpeed = builder.comment("Fleeing crab base movement speed multiplier; 1 is normal, 2 doubles speed.").defineInRange("crabEscapeSpeed", 2.0, 0.0, 10.0);
        builder.pop();
        builder.push("argoAquatic");
        argoFishPercent = builder.comment("Aquatic spawn attempt percent per player every 400 ticks when shore.argoSpawns is enabled.")
                .defineInRange("fishSpawnPercent", 50, 0, 100);
        argoChunkCap = builder.comment("Maximum Argo aquatic mobs in the target chunk. Zero stops aquatic spawning.")
                .defineInRange("maxPerChunk", 4, 0, 256);
        argoAreaCap = builder.comment("Maximum Argo aquatic mobs within 64 horizontal blocks. Zero stops aquatic spawning.")
                .defineInRange("maxWithin64Blocks", 24, 0, 4096);
        builder.pop();

        var animals = new java.util.TreeSet<>(ArgoSpawning.aquaticIds());
        Mari.SHELLFISH.forEach(shell -> animals.add(shell.path()));
        Mari.MOBILE.forEach(mob -> animals.add(mob.path()));
        defineRates(builder, "speciesSpawnPercent", animals);
        defineRates(builder, "plantSpawnPercent", ShorePlants.ids());
        SPEC = builder.build();
    }

    private CoastalSettings() {}

    private static void defineRates(ModConfigSpec.Builder builder, String section, Iterable<String> ids) {
        builder.comment("Percent of selected natural spawns to keep. 100 preserves original weights, 0 disables this species.")
                .push(section);
        for (String id : ids) {
            spawnPercent.put(id, builder.comment("Natural spawn acceptance percent for " + id + ".")
                    .defineInRange(id, 100, 0, 100));
        }
        builder.pop();
    }

    static boolean allow(String id, net.minecraft.util.RandomSource random) {
        var setting = spawnPercent.get(id);
        if (setting == null) return true;
        int percent = setting.get();
        return percent == 100 || (percent > 0 && random.nextInt(100) < percent);
    }

    static boolean regionEnabled(CoastalEcology.Region region) {
        return REGIONS.get(region).get()
                && (region != CoastalEcology.Region.ESTUARY || REGIONS.get(CoastalEcology.Region.MANGROVE_MUDFLAT).get());
    }

    static int cap(CoastalSpecies.Entry entry) {
        int limit = entry.definition().spawn().orElseThrow().localCap();
        var id = entry.definition().entity();
        if (id.equals(Mari.id("manila_clam")) && CLAM_CAP.get() != 5) limit = CLAM_CAP.get();
        if (id.equals(Mari.argo("brown_crab")) && CRAB_CAP.get() != 3) limit = CRAB_CAP.get();
        return Math.min(LOCAL_LIMIT.get(), limit);
    }

    record NetMapping(ResourceLocation type, ResourceLocation raw) {}

    static NetMapping parseMapping(String mapping) {
        var parts = mapping.split("=", -1);
        if (parts.length != 2 || !parts[0].contains(":") || !parts[1].contains(":")) return null;
        var type = ResourceLocation.tryParse(parts[0].trim());
        var raw = ResourceLocation.tryParse(parts[1].trim());
        return type == null || raw == null ? null : new NetMapping(type, raw);
    }
}
