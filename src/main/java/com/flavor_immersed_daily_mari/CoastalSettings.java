package com.flavor_immersed_daily_mari;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

final class CoastalSettings {
    static final ModConfigSpec SPEC;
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

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("replenishment");
        RENEW = builder.define("enabled", true);
        PERIOD = builder.defineInRange("period", 200, 0, 72000);
        ATTEMPTS = builder.defineInRange("attemptsPerPlayer", 1, 1, 8);
        TICK_BUDGET = builder.defineInRange("maxAttemptsPerLevelTick", 8, 1, 64);
        COOLDOWN = builder.defineInRange("harvestCooldownTicks", 200, 0, 72000);
        MULTIPLIER = builder.defineInRange("totalMultiplier", 1.0, 0.0, 8.0);
        ACTIVE_MULTIPLIER = builder.defineInRange("activeMultiplier", 1.0, 0.0, 8.0);
        STATIC_MULTIPLIER = builder.defineInRange("staticMultiplier", 1.0, 0.0, 8.0);
        LOCAL_LIMIT = builder.defineInRange("maxPerSpeciesLocally", 64, 0, 64);
        STATIC_LOCAL_LIMIT = builder.defineInRange("maxStaticLocally", 18, 0, 128);
        ACTIVE_LOCAL_LIMIT = builder.defineInRange("maxMobileLocally", 12, 0, 128);
        CRAB_CAP = builder.defineInRange("brownCrabLocalCap", 3, 0, 30);
        CLAM_CAP = builder.defineInRange("manilaClamLocalCap", 5, 0, 30);
        var regions = new EnumMap<CoastalEcology.Region, ModConfigSpec.BooleanValue>(CoastalEcology.Region.class);
        builder.push("regions");
        for (var region : CoastalEcology.Region.values()) {
            regions.put(region, builder.define(region.getSerializedName(), true));
        }
        builder.pop(2);
        REGIONS = Map.copyOf(regions);
        NET_TARGETS = builder.comment("Legacy net allowlist for upstream mobs; the original default uses pack species data.")
                .defineListAllowEmpty("netTargets", () -> LEGACY_DEFAULT_NET,
                        value -> value instanceof String s && parseMapping(s) != null);
        SPEC = builder.build();
    }

    private CoastalSettings() {}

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
