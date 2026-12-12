package com.flavor_immersed_daily_mari;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class PhaseTwoGameTests {
    @GameTest(template = "shore")
    public static void competingPlayersAndFullInventory(GameTestHelper test) {
        var level = test.getLevel();
        var first = testPlayer(test, "FirstHarvester", new BlockPos(2, 2, 2));
        var second = testPlayer(test, "SecondHarvester", new BlockPos(2, 2, 3));
        for (int i = 0; i < first.getInventory().items.size(); i++) {
            first.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.argo("brown_crab")).orElseThrow();
        var target = test.spawn(type, 3, 2, 2);
        var raw = BuiltInRegistries.ITEM.getOptional(Mari.argo("raw_brown_crab")).orElseThrow();
        var net = new ItemStack(Mari.NET.get());
        var otherNet = new ItemStack(Mari.NET.get());
        first.setItemInHand(InteractionHand.MAIN_HAND, net);
        second.setItemInHand(InteractionHand.MAIN_HAND, otherNet);
        first.interactOn(target, InteractionHand.MAIN_HAND);
        second.interactOn(target, InteractionHand.MAIN_HAND);
        first.interactOn(target, InteractionHand.OFF_HAND);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(first.blockPosition()).inflate(4),
                item -> item.getItem().is(raw));
        test.assertTrue(target.isRemoved() && net.getDamageValue() == 1 && otherNet.getDamageValue() == 0,
                "Only the winning player should pay durability");
        test.assertTrue(first.getInventory().countItem(raw) == 0 && second.getInventory().countItem(raw) == 0
                && drops.size() == 1 && drops.getFirst().getItem().getCount() == 1,
                "A full inventory must produce one drop after two-player contention");

        var sand = test.absolutePos(new BlockPos(4, 1, 3));
        level.setBlockAndUpdate(sand, Blocks.SAND.defaultBlockState());
        var clam = test.spawn(Mari.CLAM.type().get(), 4, 2, 3);
        second.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
        second.interactOn(clam, InteractionHand.MAIN_HAND);
        test.assertTrue(clam.isRemoved() && level.getBlockState(sand).is(Blocks.SAND),
                "Digging must preserve supporting sand");
        test.succeed();
    }

    @GameTest(template = "shore")
    public static void reloadDataAndRepairConfig(GameTestHelper test) {
        var snapshot = Mari.SPECIES.snapshot();
        test.assertTrue(snapshot.byType().size() == 55 && snapshot.spawning().size() == 55,
                "All shipped definitions must reload from data");
        String valid = """
                {"entity":"flavor_immersed_daily_mari:manila_clam","ingredient":"flavor_immersed_daily_argo:raw_clam",
                 "static":true,"harvest":"shovel","food_category":"flavor_immersed_daily_mari:foods/raw_clams"}
                """;
        var good = JsonParser.parseString(valid);
        var unknown = JsonParser.parseString(valid.replace("flavor_immersed_daily_mari:manila_clam", "flavor_immersed_daily_mari:unimplemented"));
        var invalid = JsonParser.parseString(valid.replace("\"shovel\"", "\"net\""));
        var badSpawn = JsonParser.parseString(valid.replace("\"static\":true",
                "\"static\":true,\"spawn\":{\"weight\":-7,\"max_depth\":1,\"local_cap\":1,\"habitats\":[]}"));
        var parsed = CoastalSpecies.load(Map.of(Mari.id("a_valid"), good, Mari.id("z_duplicate"), good,
                Mari.id("missing"), unknown, Mari.id("invalid"), invalid,
                Mari.id("out_of_range"), badSpawn));
        test.assertTrue(parsed.byType().size() == 1 && parsed.spawning().isEmpty()
                        && parsed.byType().get(Mari.CLAM.type().get()).id().equals(Mari.id("a_valid")),
                "Invalid and duplicate definitions must leave valid data usable");

        var config = CommentedConfig.inMemory();
        config.set("replenishment.period", -2);
        config.set("replenishment.maxAttemptsPerLevelTick", 999);
        config.set("netTargets", List.of("invalid"));
        test.assertTrue(!CoastalSettings.SPEC.isCorrect(config), "Invalid settings must be detected");
        CoastalSettings.SPEC.correct(config);
        test.assertTrue(CoastalSettings.SPEC.isCorrect(config) && config.getInt("replenishment.period") >= 0
                        && config.getInt("replenishment.maxAttemptsPerLevelTick") <= 64,
                "NeoForge must restore safe settings");
        test.succeed();
    }

    @GameTest(template = "shore", batch = "replenishment", timeoutTicks = 200)
    public static void ecologyAndExistingChunkReplenishment(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        assertRegion(test, pos, Biomes.BEACH, Blocks.SAND, CoastalEcology.Region.SANDY_SHORE);
        assertRegion(test, pos, Biomes.STONY_SHORE, Blocks.STONE, CoastalEcology.Region.ROCKY_SHORE);
        assertRegion(test, pos, Biomes.WARM_OCEAN, Blocks.STONE, CoastalEcology.Region.WARM_OCEAN);
        assertRegion(test, pos, Biomes.COLD_OCEAN, Blocks.SAND, CoastalEcology.Region.COLD_OCEAN);
        test.assertTrue(CoastalEcology.inspect(level, pos).regions().contains(CoastalEcology.Region.SANDY_SHORE),
                "Cold ocean and sandy coast may overlap");
        assertRegion(test, pos, Biomes.MANGROVE_SWAMP, Blocks.MUD, CoastalEcology.Region.MANGROVE_MUDFLAT);
        CoastalGameTests.prepareWater(level, pos, Biomes.BEACH, Blocks.SAND);
        var player = testPlayer(test, "ReplenishTester", new BlockPos(2, 2, -14));
        level.addNewPlayer(player);
        test.runAfterDelay(20, () -> {
            var rule = level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
            boolean previous = rule.get();
            rule.set(true, level.getServer());
            try {
                verifyReplenishment(test, player, pos);
            } finally {
                rule.set(previous, level.getServer());
                level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            }
            test.succeed();
        });
    }

    private static void verifyReplenishment(GameTestHelper test, ServerPlayer player, BlockPos pos) {
        var level = test.getLevel();
        int period = CoastalSettings.PERIOD.get();
        long due = level.getGameTime() - Math.floorMod(level.getGameTime() + player.getId(), period);
        var remote = pos.offset(12000, 0, 12000);
        test.assertTrue(!CoastalEcology.loaded(level, remote)
                        && CoastalSpawning.trySpawn(level, remote, ignored -> 0) == null
                        && !CoastalEcology.loaded(level, remote), "An unloaded candidate must not load its chunk");
        test.assertTrue(CoastalSpawning.replenish(level, due + 1, ignored -> pos, ignored -> 0) == 0,
                "The scheduler must wait for a due period");
        var type = Mari.CLAM.type().get();
        var area = new AABB(pos).inflate(0.4);
        // The structure uses an already-generated chunk, with blocks installed before the scheduler is called.
        CoastalGameTests.prepareWater(level, pos, Biomes.BEACH, Blocks.SAND);
        test.assertTrue(CoastalSpawning.replenish(level, due, ignored -> pos, ignored -> 0) == 1,
                "Expected one sample in an existing chunk");
        var first = level.getEntities(type, area, Entity::isAlive);
        test.assertTrue(first.size() == 1 && CoastalSpawning.trySpawn(level, pos, ignored -> 0) == null,
                "A new clam must not stack on the same column");
        var harvester = testPlayer(test, "CooldownTester", new BlockPos(2, 2, 3));
        harvester.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
        harvester.interactOn(first.getFirst(), InteractionHand.MAIN_HAND);
        test.assertTrue(first.getFirst().isRemoved() && CoastalSpawning.trySpawn(level, pos, ignored -> 0) == null,
                "A real harvest must delay immediate replacement even with no player in the exclusion radius");
        test.assertTrue(CoastalSpawning.replenish(level, due + 2L * period, ignored -> pos, ignored -> 0) == 1
                && level.getEntities(type, area, Entity::isAlive).size() == 1,
                "A later period must replenish a cleared slot without terrain generation");

        var neighbor = pos.offset(1, 0, 0);
        CoastalGameTests.prepareWater(level, neighbor, Biomes.BEACH, Blocks.SAND);
        for (int i = 1; i < CoastalSettings.CLAM_CAP.get(); i++) test.spawn(type, 1, 2, 1);
        test.assertTrue(CoastalSpawning.trySpawn(level, neighbor, ignored -> 0) == null,
                "The local same-species quota must reject a vacant column");
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        test.assertTrue(CoastalSpawning.trySpawn(level, neighbor, ignored -> 100) == null,
                "Seafood must not appear next to an active player");
    }

    @GameTest(template = "shore", batch = "ecology_statistics", timeoutTicks = 160)
    public static void measureFiveHabitats(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(new BlockPos(3, 2, 3));
        var player = testPlayer(test, "EcologySampler", new BlockPos(3, 2, -15));
        level.addNewPlayer(player);
        var cases = List.of(
                new EcologyCase("sand", Biomes.BEACH, Blocks.SAND),
                new EcologyCase("rock", Biomes.STONY_SHORE, Blocks.STONE),
                new EcologyCase("warm_reef", Biomes.WARM_OCEAN, Blocks.TUBE_CORAL_BLOCK),
                new EcologyCase("cold", Biomes.COLD_OCEAN, Blocks.GRAVEL),
                new EcologyCase("mangrove", Biomes.MANGROVE_SWAMP, Blocks.MUD));
        for (int i = 0; i < cases.size(); i++) {
            var fixture = cases.get(i);
            test.runAfterDelay(30 + i * 4, () -> {
                CoastalGameTests.prepareWater(level, pos, fixture.biome(), fixture.ground());
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        level.setBlockAndUpdate(pos.offset(x, -1, z), fixture.ground().defaultBlockState());
                        level.setBlockAndUpdate(pos.offset(x, 0, z), Blocks.WATER.defaultBlockState());
                    }
                }
                int seed = fixture.name().hashCode();
                int low = measureHabitat(test, pos, fixture.name(), 0.25, seed, 24);
                int usual = measureHabitat(test, pos, fixture.name(), 1, seed, 24);
                int high = measureHabitat(test, pos, fixture.name(), 2, seed, 24);
                test.assertTrue(low < usual && high > 0, "Configuration should change encounter frequency for " + fixture.name());
            });
        }
        test.runAfterDelay(57, () -> {
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            test.succeed();
        });
    }

    private record EcologyCase(String name, ResourceKey<Biome> biome, Block ground) {}

    private static int measureHabitat(GameTestHelper test, BlockPos pos, String name, double multiplier, int seed, int attempts) {
        var level = test.getLevel();
        var random = new Random(seed);
        var results = new TreeMap<String, Integer>();
        var added = new ArrayList<Entity>();
        var previous = CoastalSettings.MULTIPLIER.get();
        long start = System.nanoTime();
        try {
            CoastalSettings.MULTIPLIER.set(multiplier);
            for (int i = 0; i < attempts; i++) {
                var site = pos.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
                var entity = CoastalSpawning.trySpawn(level, site, random::nextInt);
                if (entity != null) {
                    added.add(entity);
                    results.merge(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath(), 1, Integer::sum);
                }
            }
        } finally {
            CoastalSettings.MULTIPLIER.set(previous);
            added.forEach(Entity::discard);
        }
        LogUtils.getLogger().info("COASTAL_ECOLOGY case={} multiplier={} attempts={} spawned={} columns=49 time_us={} composition={}",
                name, multiplier, attempts, added.size(), (System.nanoTime() - start) / 1000, results);
        return added.size();
    }

    @GameTest(template = "shore", batch = "shared_budget", timeoutTicks = 90)
    public static void nearbyPlayersShareCyclesAndCategoriesHaveSeparateCaps(GameTestHelper test) {
        var level = test.getLevel();
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        CoastalGameTests.prepareWater(level, pos, Biomes.WARM_OCEAN, Blocks.SAND);
        var first = testPlayer(test, "SharedBudgetFirst", new BlockPos(2, 2, -15));
        var second = testPlayer(test, "SharedBudgetSecond", new BlockPos(3, 2, -15));
        level.addNewPlayer(first);
        level.addNewPlayer(second);
        test.runAfterDelay(30, () -> {
            int period = CoastalSettings.PERIOD.get();
            var spawnRule = level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
            boolean original = spawnRule.get();
            int originalStatic = CoastalSettings.STATIC_LOCAL_LIMIT.get();
            int originalMobile = CoastalSettings.ACTIVE_LOCAL_LIMIT.get();
            try {
                spawnRule.set(true, level.getServer());
                int attempts = 0;
                for (long tick = period * 2L; tick < period * 3L; tick++) {
                    attempts += CoastalSpawning.replenish(level, tick, ignored -> pos.offset(4096, 0, 0), ignored -> 0);
                }
                test.assertTrue(attempts == CoastalSettings.ATTEMPTS.get(), "Adjacent players should share one set of attempts");

                CoastalGameTests.prepareWater(level, pos, Biomes.WARM_OCEAN, Blocks.SAND);
                CoastalSettings.STATIC_LOCAL_LIMIT.set(0);
                test.assertTrue(CoastalSpawning.trySpawn(level, pos, ignored -> 0) == null, "Static limit must stop clam");
                var prawn = Mari.SPECIES.snapshot().spawning().stream()
                        .filter(e -> e.definition().entity().equals(Mari.id("giant_tiger_prawn"))).findFirst().orElseThrow();
                int roll = CoastalGameTests.rollFor(CoastalEcology.inspect(level, pos), prawn);
                var active = CoastalSpawning.trySpawn(level, pos, ignored -> roll);
                test.assertTrue(active != null && !Mari.SPECIES.snapshot().byType().get(active.getType())
                        .definition().stationary(), "Mobile stock must have a separate allowance");
                active.discard();
                CoastalSettings.STATIC_LOCAL_LIMIT.set(originalStatic);
                CoastalSettings.ACTIVE_LOCAL_LIMIT.set(0);
                var clam = CoastalSpawning.trySpawn(level, pos, ignored -> 0);
                test.assertTrue(clam != null && clam.getType() == Mari.CLAM.type().get(),
                        "Static stock must have a separate allowance");
                clam.discard();
            } finally {
                spawnRule.set(original, level.getServer());
                CoastalSettings.STATIC_LOCAL_LIMIT.set(originalStatic);
                CoastalSettings.ACTIVE_LOCAL_LIMIT.set(originalMobile);
                level.removePlayerImmediately(first, Entity.RemovalReason.DISCARDED);
                level.removePlayerImmediately(second, Entity.RemovalReason.DISCARDED);
            }
            test.succeed();
        });
    }

    @GameTest(template = "shore", batch = "persistence")
    public static void seafoodRoundTripsThroughEntityStorage(GameTestHelper test) {
        var level = test.getLevel();
        var entries = Mari.SPECIES.snapshot().byType().values();
        test.assertTrue(entries.size() == 55, "Expected every registered coastal species");
        long start = System.nanoTime();
        for (var entry : entries) {
            var before = test.spawn(entry.type(), 2, 2, 2);
            var data = new CompoundTag();
            test.assertTrue(before.save(data), "Could not save " + entry.id());
            before.discard();
            var after = EntityType.loadEntityRecursive(data, level, Function.identity());
            test.assertTrue(after != null && after.getType() == entry.type()
                            && after.getUUID().equals(before.getUUID()) && after.position().equals(before.position()),
                    "Stored entity changed type, identity or location: " + entry.id());
            test.assertTrue(after.isAlive(), "Reloaded entity is not alive: " + entry.id());
        }
        LogUtils.getLogger().info("COASTAL_PERF entity_nbt count={} elapsed_us={}", entries.size(),
                (System.nanoTime() - start) / 1000);
        test.succeed();
    }

    @GameTest(template = "shore", batch = "performance", timeoutTicks = 240)
    public static void reportTickCost(GameTestHelper test) {
        var level = test.getLevel();
        var server = level.getServer();
        var center = test.absolutePos(new BlockPos(2, 2, 2));
        var anchor = testPlayer(test, "CoastalBenchmark", new BlockPos(2, 2, -14));
        level.addNewPlayer(anchor);
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                test.setBlock(x, 1, z, Blocks.SAND);
                test.setBlock(x, 2, z, Blocks.WATER);
                test.setBlock(x, 3, z, Blocks.WATER);
            }
        }
        CoastalGameTests.prepareWater(level, center, Biomes.BEACH, Blocks.SAND);
        List<Entity> entities = new ArrayList<>();
        var active = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.argo("prawn")).orElseThrow();
        var newActive = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.id("giant_tiger_prawn")).orElseThrow();
        test.runAfterDelay(36, () -> {
            logTicks(test, "baseline", entities);
            fillBenchmark(test, Mari.CLAM.type().get(), entities);
        });
        test.runAfterDelay(72, () -> {
            logTicks(test, "static", entities);
            fillBenchmark(test, active, entities);
        });
        test.runAfterDelay(108, () -> {
            logTicks(test, "active", entities);
            fillBenchmark(test, newActive, entities);
        });
        test.runAfterDelay(144, () -> {
            logTicks(test, "coastal_active", entities);
            test.assertTrue(entities.stream().allMatch(Entity::isAlive), "Benchmark entities must survive sampling");
            entities.forEach(Entity::discard);
            var rule = level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
            boolean previous = rule.get();
            rule.set(true, server);
            int attempts = 0;
            int repetitions = 32;
            long elapsed;
            try {
                int period = CoastalSettings.PERIOD.get();
                long due = level.getGameTime() - Math.floorMod(level.getGameTime() + anchor.getId(), period);
                long start = System.nanoTime();
                for (int i = 0; i < repetitions; i++) {
                    attempts += CoastalSpawning.replenish(level, due + (long) i * period, ignored -> center, ignored -> 0);
                }
                elapsed = System.nanoTime() - start;
            } finally {
                rule.set(previous, server);
                level.removePlayerImmediately(anchor, Entity.RemovalReason.DISCARDED);
            }
            test.assertTrue(attempts == repetitions, "Benchmark must exercise scheduler attempts");
            LogUtils.getLogger().info("COASTAL_PERF scheduler attempts={} repetitions={} loaded_chunks={} elapsed_us={}",
                    attempts, repetitions, level.getChunkSource().getLoadedChunksCount(), elapsed / 1000);
            test.succeed();
        });
    }

    private static void fillBenchmark(GameTestHelper test, EntityType<?> type, List<Entity> entities) {
        entities.forEach(Entity::discard);
        entities.clear();
        for (int i = 0; i < 24; i++) {
            entities.add(test.spawn(type, 1 + i % 5, 2, 1 + i / 5));
        }
    }

    private static void logTicks(GameTestHelper test, String phase, List<Entity> entities) {
        var level = test.getLevel();
        var server = level.getServer();
        long[] history = server.getTickTimesNanos();
        long[] samples = new long[24];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = history[Math.floorMod(server.getTickCount() - i - 1, history.length)];
        }
        Arrays.sort(samples);
        LogUtils.getLogger().info("COASTAL_PERF {} created={} alive={} loaded_chunks={} sampled_ticks={} median_us={} p95_us={}",
                phase, entities.size(), entities.stream().filter(Entity::isAlive).count(),
                level.getChunkSource().getLoadedChunksCount(), samples.length, samples[samples.length / 2] / 1000,
                samples[(int) Math.ceil(samples.length * 0.95) - 1] / 1000);
    }

    private static ServerPlayer testPlayer(GameTestHelper test, String name, BlockPos relative) {
        var player = FakePlayerFactory.get(test.getLevel(), new GameProfile(UUID.randomUUID(), name));
        if (player.connection.getConnection().channel() == null) {
            new EmbeddedChannel(player.connection.getConnection());
        }
        var pos = test.absolutePos(relative);
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        return player;
    }

    private static void assertRegion(GameTestHelper test, BlockPos pos, ResourceKey<Biome> biome, Block ground,
                                     CoastalEcology.Region expected) {
        CoastalGameTests.prepareWater(test.getLevel(), pos, biome, ground);
        var site = CoastalEcology.inspect(test.getLevel(), pos);
        test.assertTrue(site != null && site.regions().contains(expected), "Missing ecological region " + expected);
    }
}
