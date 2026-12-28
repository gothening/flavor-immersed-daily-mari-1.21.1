package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class MariMigrationGameTests {
    @GameTest(template = "shore", timeoutTicks = 100)
    public static void guideAndRegistryCoverage(GameTestHelper helper) throws Exception {
        var level = helper.getLevel(); var server = level.getServer();
        var rows = CoastalGuide.INSTANCE.build(server);
        Files.writeString(Path.of("mari_guide_preview.json"), new GsonBuilder().setPrettyPrinting().create().toJson(rows.values()), StandardCharsets.UTF_8);
        var local = BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(Mari.ID)).sorted().toList();
        helper.assertTrue(local.size() == 143, "Expected 81 baseline items, 14 dishes and 48 eggs");
        for (var id : local) helper.assertTrue(rows.containsKey(id), "No guide entry: " + id);
        for (var row : rows.values()) helper.assertTrue(!row.get("obtaining").toString().contains("obtain.unavailable")
                && !row.get("obtaining").toString().contains("fish_unconfirmed"), "Unimplemented obtaining path: " + row.get("item"));
        Map<String, JsonObject> translations = new HashMap<>();
        for (String language : List.of("zh_cn", "en_us")) {
            try (var reader = new java.io.InputStreamReader(Objects.requireNonNull(Mari.class.getResourceAsStream(
                    "/assets/" + Mari.ID + "/lang/" + language + ".json")), StandardCharsets.UTF_8)) {
                translations.put(language, JsonParser.parseReader(reader).getAsJsonObject());
            }
        }
        for (var row : rows.values()) checkKeys(row, translations, helper);
        var tab = CoastalCreativeTab.MAIN.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, true, level.registryAccess()));
        var actual = tab.getDisplayItems().stream().map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())).toList();
        helper.assertTrue(actual.size() == 158 && new HashSet<>(actual).size() == 158 && actual.containsAll(local), "Creative tab coverage or duplicate error");
        helper.assertTrue(actual.subList(actual.size()-48, actual.size()).stream().allMatch(id -> id.getPath().endsWith("_spawn_egg")), "Spawn eggs must remain at the end");
        helper.assertTrue(tab.getIconItem().is(BuiltInRegistries.ITEM.get(Mari.id("raw_giant_tiger_prawn"))), "Wrong tab icon");
        var expected = CoastalGuide.defaults().stream().filter(row -> row.get("tab").getAsBoolean())
                .map(row -> net.minecraft.resources.ResourceLocation.parse(row.get("item").getAsString())).toList();
        helper.assertTrue(expected.equals(actual), "Gameplay ordering changed");
        CreativeModeTabs.tryRebuildTabContents(FeatureFlags.DEFAULT_FLAGS, true, level.registryAccess());
        for (var key : List.of(CreativeModeTabs.TOOLS_AND_UTILITIES, CreativeModeTabs.FOOD_AND_DRINKS, CreativeModeTabs.INGREDIENTS)) {
            var vanilla = BuiltInRegistries.CREATIVE_MODE_TAB.get(key.location());
            helper.assertTrue(vanilla.getDisplayItems().stream().noneMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(Mari.ID)), "Local items leaked into vanilla tab");
        }
        for (var id : actual.stream().filter(id -> !id.getNamespace().equals(Mari.ID)).toList()) {
            helper.assertTrue(BuiltInRegistries.CREATIVE_MODE_TAB.stream().filter(t -> t != tab).anyMatch(t ->
                    t.getDisplayItems().stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).equals(id))), "Upstream tab membership lost: " + id);
        }
        var dump = new JsonObject();
        for (var registry : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE,
                BuiltInRegistries.BLOCK_ENTITY_TYPE, BuiltInRegistries.CREATIVE_MODE_TAB, BuiltInRegistries.RECIPE_TYPE,
                BuiltInRegistries.RECIPE_SERIALIZER, BuiltInRegistries.MENU, BuiltInRegistries.DATA_COMPONENT_TYPE,
                BuiltInRegistries.SOUND_EVENT, BuiltInRegistries.PARTICLE_TYPE)) {
            var ids = new JsonArray();
            for (var id : registry.keySet().stream().filter(id -> id.getNamespace().equals(Mari.ID)).sorted().toList()) {
                ids.add(id.toString());
                if (registry != BuiltInRegistries.BLOCK_ENTITY_TYPE) helper.assertTrue(registry.getOptional(Mari.legacy(id.getPath())).orElse(null) == registry.getOptional(id).orElse(null), "Legacy alias failure " + id);
            }
            helper.assertTrue(registry.keySet().stream().noneMatch(id -> id.getNamespace().equals(Mari.LEGACY_ID)), "Duplicate old namespace registration");
            dump.add(registry.key().location().toString(), ids);
        }
        var output = new JsonObject(); output.add("registries", dump);
        var coverage = new JsonArray(); rows.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> coverage.add(entry.getValue()));
        output.add("guide", coverage); output.addProperty("guide_count", rows.size()); output.addProperty("creative_count", actual.size());
        output.addProperty("species_count", Mari.SPECIES.snapshot().byType().size());
        Files.writeString(Path.of("mari_runtime_audit.json"), new GsonBuilder().setPrettyPrinting().create().toJson(output), StandardCharsets.UTF_8);
        helper.succeed();
    }

    private static void checkKeys(JsonElement value, Map<String, JsonObject> languages, GameTestHelper helper) {
        if (value.isJsonObject()) {
            var object = value.getAsJsonObject();
            if (object.has("translate")) {
                var key = object.get("translate").getAsString();
                if (key.startsWith("guide." + Mari.ID + ".")) for (var lang : languages.entrySet())
                    helper.assertTrue(lang.getValue().has(key), "Missing " + lang.getKey() + " translation " + key);
            }
            object.entrySet().forEach(entry -> checkKeys(entry.getValue(), languages, helper));
        } else if (value.isJsonArray()) value.getAsJsonArray().forEach(element -> checkKeys(element, languages, helper));
    }

    @GameTest(template = "shore", timeoutTicks = 100)
    public static void legacyNbtRoundTrip(GameTestHelper helper) throws Exception {
        var level = helper.getLevel(); var provider = level.registryAccess(); var fixture = new CompoundTag();
        int testedItems = 0, testedEntities = 0;
        for (var id : BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(Mari.ID)).toList()) {
            var original = new ItemStack(BuiltInRegistries.ITEM.get(id), 1);
            original.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Legacy fixture"));
            var tag = (CompoundTag) original.save(provider); tag.putString("id", Mari.legacy(id.getPath()).toString());
            fixture.put("item_" + testedItems, tag);
            var restored = ItemStack.parse(provider, tag).orElseThrow();
            helper.assertTrue(ItemStack.isSameItemSameComponents(original, restored) && restored.getCount() == 1, "Old ItemStack NBT lost data: " + id);
            helper.assertTrue(((CompoundTag) restored.save(provider)).getString("id").equals(id.toString()), "Item did not re-save with new namespace");
            testedItems++;
        }
        for (var id : BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(id -> id.getNamespace().equals(Mari.ID)).toList()) {
            var original = BuiltInRegistries.ENTITY_TYPE.get(id).create(level);
            original.setCustomName(Component.literal("Legacy animal"));
            var tag = new CompoundTag(); original.save(tag); tag.putString("id", Mari.legacy(id.getPath()).toString());
            var restored = EntityType.loadEntityRecursive(tag, level, entity -> entity);
            helper.assertTrue(restored != null && restored.getType() == original.getType() && restored.getCustomName().equals(original.getCustomName()), "Old entity NBT failed: " + id);
            testedEntities++;
        }
        NbtIo.writeCompressed(fixture, Path.of("mari_legacy_fixture.nbt"));
        helper.assertTrue(testedItems == 143 && testedEntities == 48, "Unexpected alias codec fixture counts");
        helper.succeed();
    }
}
