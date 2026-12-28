package com.flavor_immersed_daily_mari;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class CoastalSpecies extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    enum Harvest implements StringRepresentable {
        HAND("hand"), NET("net"), SHOVEL("shovel"), TONGS("tongs");

        private final String name;
        Harvest(String name) { this.name = name; }
        @Override public String getSerializedName() { return name; }
    }

    private static boolean mobileHarvest(Harvest harvest) {
        return harvest == Harvest.NET || harvest == Harvest.TONGS;
    }

    record Habitat(CoastalEcology.Region region, List<ResourceLocation> substrates,
                   Optional<ResourceLocation> biomeFilter) {
        static final Codec<Habitat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                CoastalEcology.Region.CODEC.fieldOf("region").forGetter(Habitat::region),
                ResourceLocation.CODEC.listOf(1, 12).fieldOf("substrates").forGetter(Habitat::substrates),
                ResourceLocation.CODEC.optionalFieldOf("biome_filter").forGetter(Habitat::biomeFilter)
        ).apply(instance, Habitat::new));
    }

    record Spawn(int order, int weight, int groupSize, int minDepth, int maxDepth, int localCap,
                 boolean renew, List<Habitat> habitats) {
        static final Codec<Spawn> CODEC = RecordCodecBuilder.<Spawn>create(instance -> instance.group(
                Codec.intRange(0, 10000).optionalFieldOf("order", 1000).forGetter(Spawn::order),
                Codec.intRange(1, 10000).fieldOf("weight").forGetter(Spawn::weight),
                Codec.intRange(1, 4).optionalFieldOf("group_size", 1).forGetter(Spawn::groupSize),
                Codec.intRange(0, CoastalEcology.MAX_WATER_DEPTH).optionalFieldOf("min_depth", 1).forGetter(Spawn::minDepth),
                Codec.intRange(0, CoastalEcology.MAX_WATER_DEPTH).fieldOf("max_depth").forGetter(Spawn::maxDepth),
                Codec.intRange(0, 64).fieldOf("local_cap").forGetter(Spawn::localCap),
                Codec.BOOL.optionalFieldOf("renew", true).forGetter(Spawn::renew),
                Habitat.CODEC.listOf(1, 12).fieldOf("habitats").forGetter(Spawn::habitats)
        ).apply(instance, Spawn::new)).validate(spawn -> spawn.minDepth() <= spawn.maxDepth()
                ? DataResult.success(spawn) : DataResult.error(() -> "min_depth exceeds max_depth"));
    }

    record Definition(ResourceLocation entity, ResourceLocation ingredient, boolean reused,
                      boolean stationary, Harvest harvest, Optional<ResourceLocation> foodCategory,
                      Optional<Spawn> spawn, List<String> waters, String reefRole) {
        boolean burrows() { return !waters.isEmpty(); }
        static final Codec<Definition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("entity").forGetter(Definition::entity),
                ResourceLocation.CODEC.fieldOf("ingredient").forGetter(Definition::ingredient),
                Codec.BOOL.optionalFieldOf("reuse_upstream", false).forGetter(Definition::reused),
                Codec.BOOL.fieldOf("static").forGetter(Definition::stationary),
                StringRepresentable.fromEnum(Harvest::values).fieldOf("harvest").forGetter(Definition::harvest),
                ResourceLocation.CODEC.optionalFieldOf("food_category").forGetter(Definition::foodCategory),
                Spawn.CODEC.optionalFieldOf("spawn").forGetter(Definition::spawn),
                Codec.STRING.validate(water -> List.of("cold", "temperate", "warm").contains(water)
                        ? DataResult.success(water) : DataResult.error(() -> "Unknown burrow water: " + water))
                        .listOf(1, 3).optionalFieldOf("burrow_waters", List.of()).forGetter(Definition::waters),
                Codec.STRING.optionalFieldOf("reef_role", "").forGetter(Definition::reefRole)
        ).apply(instance, Definition::new));
    }

    record Entry(ResourceLocation id, Definition definition, EntityType<?> type, Item raw) {}

    record Snapshot(Map<EntityType<?>, Entry> byType, List<Entry> spawning) {
        private static final Snapshot EMPTY = new Snapshot(Map.of(), List.of());
    }

    private volatile Snapshot snapshot = Snapshot.EMPTY;

    CoastalSpecies() {
        super(GSON, "coastal_species");
    }

    Snapshot snapshot() {
        return snapshot;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager resources, ProfilerFiller profiler) {
        snapshot = load(data);
        LOGGER.info("Loaded {} coastal species, {} with spawn definitions",
                snapshot.byType().size(), snapshot.spawning().size());
    }

    static Snapshot load(Map<ResourceLocation, JsonElement> data) {
        Map<EntityType<?>, Entry> byType = new HashMap<>();
        List<Entry> spawning = new ArrayList<>();
        for (var resource : data.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            var id = resource.getKey();
            var parsed = Definition.CODEC.parse(JsonOps.INSTANCE, resource.getValue());
            if (parsed.error().isPresent()) {
                LOGGER.warn("Skipping coastal species {}: {}", id, parsed.error().orElseThrow().message());
                continue;
            }
            var def = parsed.result().orElseThrow();
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(def.entity()).orElse(null);
            var raw = BuiltInRegistries.ITEM.getOptional(def.ingredient()).orElse(Items.AIR);
            boolean builtInShell = Mari.SHELLFISH.stream().anyMatch(shell -> shell.type().get() == type);
            boolean builtInMobile = Mari.MOBILE.stream().anyMatch(mobile -> mobile.type().get() == type);
            if (type == null || type == EntityType.PLAYER || raw == Items.AIR
                    || (def.burrows() && (def.spawn().isEmpty() || def.harvest() != Harvest.SHOVEL || !builtInShell))
                    || def.stationary() == mobileHarvest(def.harvest())
                    || def.reused() == def.entity().getNamespace().equals(Mari.ID)
                    || (builtInShell && !def.stationary()) || (builtInMobile && def.stationary())) {
                LOGGER.warn("Skipping coastal species {}: missing registry entry or inconsistent entity/harvest flags", id);
                continue;
            }
            var entry = new Entry(id, def, type, raw);
            if (byType.putIfAbsent(type, entry) != null) {
                LOGGER.warn("Skipping duplicate coastal entity {} in {}", def.entity(), id);
                continue;
            }
            if (def.spawn().isPresent()) spawning.add(entry);
        }
        spawning.sort(Comparator.comparingInt((Entry e) -> e.definition().spawn().orElseThrow().order())
                .thenComparing(Entry::id));
        return new Snapshot(Map.copyOf(byType), List.copyOf(spawning));
    }
}
