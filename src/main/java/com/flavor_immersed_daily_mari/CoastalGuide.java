package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Items;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Player guide derived from the same server resources used by harvesting and cooking. */
final class CoastalGuide extends SimpleJsonResourceReloadListener {
    static final CoastalGuide INSTANCE = new CoastalGuide();
    static volatile Map<ResourceLocation, JsonObject> clientRows = Map.of();
    private List<JsonObject> metadata = defaults();
    private Map<ResourceLocation, JsonElement> species = Map.of(), recipes = Map.of(), loot = Map.of(), fishing = Map.of();
    private final Set<ResourceLocation> failedRecipes = new HashSet<>();
    private static final String PREFIX = "guide.flavor_immersed_daily_mari.";

    private CoastalGuide() { super(new Gson(), "item_guide"); }

    static List<JsonObject> defaults() {
        try (var input = CoastalGuide.class.getResourceAsStream("/data/flavor_immersed_daily_mari/item_guide/main.json")) {
            if (input == null) return List.of();
            try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return items(JsonParser.parseReader(reader).getAsJsonObject());
            }
        } catch (java.io.IOException | RuntimeException error) {
            LogUtils.getLogger().error("Cannot load mari guide index", error);
            return List.of();
        }
    }

    private static List<JsonObject> items(JsonObject object) {
        List<JsonObject> result = new ArrayList<>();
        object.getAsJsonArray("items").forEach(value -> result.add(value.getAsJsonObject()));
        return List.copyOf(result);
    }

    static Map<ResourceLocation, JsonElement> resources(ResourceManager manager, String folder) {
        Map<ResourceLocation, JsonElement> result = new TreeMap<>();
        manager.listResources(folder, id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
            try (var reader = resource.openAsReader()) {
                String path = id.getPath();
                result.put(ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                        path.substring(folder.length() + 1, path.length() - 5)), JsonParser.parseReader(reader));
            } catch (java.io.IOException | RuntimeException error) {
                LogUtils.getLogger().warn("Skipping guide source {}: {}", id, error.getMessage());
            }
        });
        return Map.copyOf(result);
    }

    @Override protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager manager, ProfilerFiller profiler) {
        var rows = new ArrayList<JsonObject>();
        data.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            try { rows.addAll(items(entry.getValue().getAsJsonObject())); }
            catch (RuntimeException error) { LogUtils.getLogger().warn("Skipping guide index {}", entry.getKey()); }
        });
        metadata = List.copyOf(rows);
        species = resources(manager, "coastal_species");
        recipes = resources(manager, "recipe");
        failedRecipes.clear();
        loot = resources(manager, "loot_table");
        fishing = resources(manager, "fishing_handbook");
    }

    static JsonObject tr(String key, JsonElement... arguments) {
        var value = new JsonObject(); value.addProperty("translate", key.startsWith(PREFIX) ? key : PREFIX + key);
        var args = new JsonArray(); for (var argument : arguments) args.add(argument);
        value.add("args", args); return value;
    }

    static JsonObject translation(String key) {
        var value = new JsonObject(); value.addProperty("translate", key); value.add("args", new JsonArray()); return value;
    }

    static JsonElement join(List<JsonElement> values) {
        var unique = new ArrayList<>(new LinkedHashSet<>(values));
        if (unique.isEmpty()) return tr("none");
        JsonElement result = unique.getFirst();
        for (int i = 1; i < unique.size(); i++) result = tr("join", result, unique.get(i));
        return result;
    }

    private static JsonElement entity(ResourceLocation id) {
        return translation(BuiltInRegistries.ENTITY_TYPE.get(id).getDescriptionId());
    }

    private static JsonElement ingredient(JsonElement ingredient) {
        while (ingredient.isJsonArray() && !ingredient.getAsJsonArray().isEmpty()) {
            ingredient = ingredient.getAsJsonArray().get(0);
        }
        if (!ingredient.isJsonObject()) return tr("ingredient.recipe");
        var value = ingredient.getAsJsonObject();
        if (value.has("item")) {
            var id = ResourceLocation.tryParse(string(value, "item", ""));
            return id == null ? tr("ingredient.recipe") : translation(BuiltInRegistries.ITEM.get(id).getDescriptionId());
        }
        String tag = string(value, "tag", "");
        if (tag.equals("c:eggs")) return tr("ingredient.eggs");
        return tr(tag.startsWith("flavor_immersed_daily_mari:foods/") ? "ingredient." + tag.substring(tag.lastIndexOf('/') + 1) : "ingredient.recipe");
    }

    private List<JsonElement> recipeHints(ResourceLocation item, MinecraftServer server) {
        var hints = new ArrayList<JsonElement>();
        var seenDevices = new HashSet<String>();
        for (var entry : recipes.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            if (!entry.getValue().isJsonObject() || failedRecipes.contains(entry.getKey())) continue;
            try {
                var value = entry.getValue().getAsJsonObject();
                var result = value.get("result");
                if (result == null) continue;
                String id = result.isJsonObject() ? string(result.getAsJsonObject(), "id", "") : string(value, "result", "");
                if (!item.toString().equals(id) || server.getRecipeManager().byKey(entry.getKey()).isEmpty()) continue;
                String type = string(value, "type", "");
                if (type.equals("flavor_immersed_daily_argo:river_silt_farming")) {
                    hints.add(tr("obtain.silt"));
                    continue;
                }
                String device = type.startsWith("minecraft:crafting_") ? "crafting" :
                        type.startsWith("fidworkblock:") ? string(value, "appliance", "recipe") : type.substring(type.indexOf(':') + 1);
                if (seenDevices.contains(device)) continue;
                List<JsonElement> ingredients = new ArrayList<>();
                if (value.has("ingredients") && value.get("ingredients").isJsonArray()) value.getAsJsonArray("ingredients").forEach(v -> { if (ingredients.size() < 2) ingredients.add(ingredient(v)); });
                else if (value.has("ingredient")) ingredients.add(ingredient(value.get("ingredient")));
                else if (value.has("key") && value.get("key").isJsonObject()) value.getAsJsonObject("key").entrySet().forEach(v -> { if (ingredients.size() < 2) ingredients.add(ingredient(v.getValue())); });
                var deviceName = type.startsWith("fidworkblock:") ? translation("block.fidworkblock." + device) : tr("device." + device);
                hints.add(tr("obtain.recipe", deviceName, join(ingredients)));
                seenDevices.add(device);
            } catch (RuntimeException error) {
                failedRecipes.add(entry.getKey());
                LogUtils.getLogger().warn("Skipping guide recipe {}", entry.getKey(), error);
            }
        }
        return hints;
    }

    static String string(JsonObject value, String key, String fallback) {
        var field = value.get(key);
        return field != null && field.isJsonPrimitive() && field.getAsJsonPrimitive().isString()
                ? field.getAsString() : fallback;
    }

    private boolean drops(ResourceLocation type, ResourceLocation item) {
        var table = loot.get(ResourceLocation.fromNamespaceAndPath(type.getNamespace(), "entities/" + type.getPath()));
        return table != null && containsDrop(table, item.toString());
    }

    private static boolean containsDrop(JsonElement element, String item) {
        if (element.isJsonObject()) {
            var object = element.getAsJsonObject();
            if ("minecraft:item".equals(string(object, "type", "")) && item.equals(string(object, "name", ""))) return true;
            return object.entrySet().stream().anyMatch(entry -> containsDrop(entry.getValue(), item));
        }
        return element.isJsonArray() && java.util.stream.StreamSupport.stream(element.getAsJsonArray().spliterator(), false).anyMatch(value -> containsDrop(value, item));
    }

    private JsonElement habitat(CoastalSpecies.Entry entry, MinecraftServer server) {
        if (entry.definition().spawn().isEmpty()) return null;
        var spawn = entry.definition().spawn().orElseThrow();
        if (!spawn.renew() || !CoastalSettings.RENEW.get() || CoastalSettings.PERIOD.get() == 0 || CoastalSettings.cap(entry) == 0
                || CoastalSettings.MULTIPLIER.get() == 0 || (entry.definition().stationary() ? CoastalSettings.STATIC_MULTIPLIER.get() : CoastalSettings.ACTIVE_MULTIPLIER.get()) == 0
                || (entry.definition().stationary() ? CoastalSettings.STATIC_LOCAL_LIMIT.get() : CoastalSettings.ACTIVE_LOCAL_LIMIT.get()) == 0) return tr("habitat.disabled");
        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        var sites = new ArrayList<JsonElement>();
        for (var habitat : spawn.habitats()) {
            if (!CoastalSettings.regionEnabled(habitat.region())) continue;
            var names = biomes.holders().filter(b -> b.is(habitat.region().biomes)
                    && habitat.biomeFilter().map(id -> b.is(CoastalEcology.biomeTag(id))).orElse(true)).map(b -> b.key().location()).sorted().toList();
            if (names.isEmpty()) continue;
            // Show exact names for small sets; region wording summarizes large, extensible tags.
            JsonElement namesText = names.size() > 2 && habitat.biomeFilter().isEmpty() ? tr("region." + habitat.region().getSerializedName()) : join(names.stream()
                    .map(id -> (JsonElement) translation("biome." + id.getNamespace() + "." + id.getPath().replace('/', '.'))).toList());
            var ground = join(habitat.substrates().stream().map(id -> (JsonElement) tr("substrate." + id.getPath().replace('/', '.'))).toList());
            sites.add(tr("habitat.site", namesText, ground));
        }
        if (sites.isEmpty()) return tr("habitat.disabled");
        return tr(spawn.maxDepth() == 0 ? "habitat.dry" : "habitat.depth", join(sites),
                new JsonPrimitive(spawn.minDepth()), new JsonPrimitive(spawn.maxDepth()));
    }

    Map<ResourceLocation, JsonObject> build(MinecraftServer server) {
        var snapshot = CoastalSpecies.load(species);
        Map<ResourceLocation, JsonObject> result = new LinkedHashMap<>();
        for (var row : metadata.stream().sorted(Comparator.comparingInt(v -> v.get("order").getAsInt())).toList()) {
            var id = ResourceLocation.tryParse(string(row, "item", ""));
            if (id == null || BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR) == Items.AIR) continue;
            var obtain = new ArrayList<JsonElement>(); var habitats = new ArrayList<JsonElement>();
            String bucket = string(row, "bucket_entity", "");
            ResourceLocation bucketType = bucket.isEmpty() ? null : ResourceLocation.tryParse(bucket);
            String spawn = string(row, "spawn_entity", "");
            ResourceLocation spawnType = spawn.isEmpty() ? null : ResourceLocation.tryParse(spawn);
            if (spawnType != null) obtain.add(tr("obtain.creative_egg", entity(spawnType)));
            for (var entry : snapshot.byType().values().stream().sorted(Comparator.comparing(CoastalSpecies.Entry::id)).toList()) {
                var raw = entry.definition().harvest() == CoastalSpecies.Harvest.NET ? CollectionEvents.netIngredient(entry.type(), entry) : entry.raw();
                if (!id.equals(BuiltInRegistries.ITEM.getKey(raw)) && !entry.definition().entity().equals(bucketType) && !entry.definition().entity().equals(spawnType)) continue;
                if (spawnType == null && bucketType == null && raw != Items.AIR) obtain.add(tr("obtain." + entry.definition().harvest().getSerializedName(), entity(entry.definition().entity())));
                var habitat = entry.definition().reefRole().equals("lobster") ? tr("habitat.reef") : entry.definition().burrows() ? tr("habitat.burrow") : habitat(entry, server);
                if (habitat != null) habitats.add(habitat);
                if (entry.definition().reefRole().equals("crab")) habitats.add(tr("habitat.crab_escape"));
                if (spawnType == null && bucketType == null && drops(entry.definition().entity(), id)) obtain.add(tr("obtain.drop", entity(entry.definition().entity())));
            }
            boolean liveFishing = false;
            for (var value : fishing.values()) {
                var fish = value.getAsJsonObject();
                if (!id.toString().equals(string(fish, "item", "")) && (bucketType == null || !bucketType.toString().equals(string(fish, "entity", "")))) continue;
                String entityId = string(fish, "entity", "");
                var type = entityId.isEmpty() ? null : ResourceLocation.tryParse(entityId);
                boolean live = type != null && BuiltInRegistries.ENTITY_TYPE.containsKey(type);
                liveFishing |= live;
                if (bucketType == null) obtain.add(row.has("obtaining_override_key") ? tr(row.get("obtaining_override_key").getAsString()) :
                        tr(live ? drops(type, id) ? "obtain.fish_live" : "obtain.fish_unconfirmed" : "obtain.fish_item"));
                habitats.add(tr("habitat.fishing." + string(fish, "habitat", "both")));
            }
            if (bucketType != null && liveFishing) {
                var bucketSpecies = snapshot.byType().get(BuiltInRegistries.ENTITY_TYPE.get(bucketType));
                if (bucketSpecies == null || bucketSpecies.definition().harvest() != CoastalSpecies.Harvest.TONGS) {
                    obtain.add(tr("obtain.bucket", entity(bucketType)));
                }
            }
            if (row.has("plant_hint")) obtain.add(tr(row.get("plant_hint").getAsString()));
            obtain.addAll(recipeHints(id, server));
            var presentation = new JsonObject(); presentation.addProperty("item", id.toString());
            presentation.add("obtaining", obtain.isEmpty() ? tr("obtain.unavailable") : join(obtain));
            if (!habitats.isEmpty()) presentation.add("habitat", join(habitats));
            if (row.has("usage_key") && !row.get("usage_key").isJsonNull()) presentation.add("usage", tr(row.get("usage_key").getAsString()));
            result.put(id, presentation);
        }
        for (String name : java.util.List.of("seaweed_sand", "seaweed_sand_with_air_hole")) {
            var row = new JsonObject();
            row.addProperty("item", Mari.id(name).toString());
            row.add("obtaining", tr("obtain." + name));
            result.put(Mari.id(name), row);
        }
        return Map.copyOf(result);
    }

    static Component component(JsonElement value) {
        if (value.isJsonPrimitive()) return Component.literal(value.getAsString());
        var object = value.getAsJsonObject(); var args = object.getAsJsonArray("args");
        Object[] values = new Object[args.size()]; for (int i = 0; i < args.size(); i++) values[i] = component(args.get(i));
        return Component.translatable(object.get("translate").getAsString(), values);
    }
}
