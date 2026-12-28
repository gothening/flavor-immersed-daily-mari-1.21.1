package com.flavor_immersed_daily_mari;

import com.mojang.authlib.GameProfile;
import com.google.gson.JsonParser;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class CoastalGameTests {
    @GameTest(template = "shore", timeoutTicks = 240)
    public static void generateAndHarvest(GameTestHelper test) {
        var level = test.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CoastalTester"));
        if (player.connection.getConnection().channel() == null) {
            new EmbeddedChannel(player.connection.getConnection());
        }
        var pos = test.absolutePos(new BlockPos(3, 3, -13));
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        level.addNewPlayer(player);
        // The released FIDA jar rejects natural aquatic spawns without a real player spawn budget.
        test.runAfterDelay(60, () -> {
            try {
                verifyGenerationAndHarvest(test, player);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Dictionary query failed", e);
            }
        });
    }

    private static void verifyGenerationAndHarvest(GameTestHelper test, ServerPlayer player) throws ReflectiveOperationException {
        var level = test.getLevel();
        var budget = level.getChunkSource().getLastSpawnState();
        test.assertTrue(budget != null && budget.getSpawnableChunkCount() >= 15, "FIDA requires an active player spawn budget");
        var crabPos = test.absolutePos(new BlockPos(2, 2, 2));
        var clamPos = test.absolutePos(new BlockPos(4, 2, 2));
        verifyPopulation(test, crabPos);
        prepareWater(level, crabPos, Biomes.COLD_OCEAN, Blocks.GRAVEL);
        prepareWater(level, clamPos, Biomes.COLD_OCEAN, Blocks.SAND);

        var crabType = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.argo("brown_crab")).orElseThrow();
        test.assertTrue(level.getBlockState(crabPos.below()).is(CoastalEcology.ROCK), "Crab substrate tag missing");
        int depth = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                crabPos.getX(), crabPos.getZ()) - crabPos.getY();
        test.assertTrue(depth >= 1 && depth <= 10, "Fixture water depth was " + depth);
        test.assertTrue(level.getFluidState(crabPos).is(FluidTags.WATER), "Fixture must have a water source");
        test.assertTrue(CoastalEcology.inspect(level, crabPos).regions().contains(CoastalEcology.Region.COLD_OCEAN), "Cold biome tag missing");
        test.assertTrue(level.noCollision(crabType.getSpawnAABB(crabPos.getX() + 0.5, crabPos.getY(), crabPos.getZ() + 0.5)),
                "Crab fixture must have room for the entity");
        test.assertTrue(CoastalSettings.CRAB_CAP.get() > 0, "Crab cap must allow the fixture");
        var crab = CoastalSpawning.trySpawn(level, crabPos, bound -> 0);
        var clam = CoastalSpawning.trySpawn(level, clamPos, bound -> 99);
        test.assertTrue(crab != null && crab.getType() == crabType, "Original FIDA crab must naturally spawn");
        test.assertTrue(clam instanceof CoastalShellfish mob && mob.isNoAi() && !mob.isPushable() && mob.isPickable(),
                "Clam must be static, non-pushable and targetable");
        var start = clam.position();

        player.teleportTo(crabPos.getX() + 0.5, crabPos.getY(), crabPos.getZ() + 1.5);
        var net = new ItemStack(Mari.NET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, net);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Mari.NET.get()));
        var cod = test.spawn(EntityType.COD, 1, 2, 2);
        player.interactOn(cod, InteractionHand.MAIN_HAND);
        test.assertTrue(cod.isAlive() && net.getDamageValue() == 0, "Net must ignore unmapped entities");
        checkDictionaryEntry(test, crabType);
        checkDictionaryEntry(test, Mari.CLAM.type().get());
        player.interactOn(crab, InteractionHand.MAIN_HAND);
        player.interactOn(crab, InteractionHand.OFF_HAND);
        test.assertTrue(crab.isRemoved() && net.getDamageValue() == 1
                        && player.getOffhandItem().getDamageValue() == 0
                        && player.getInventory().countItem(BuiltInRegistries.ITEM.get(Mari.argo("raw_brown_crab"))) == 1,
                "Net must give one FIDA crab and damage only the successful hand");
        checkDiscovered(test, player, crabType);

        test.runAfterDelay(5, () -> {
            test.assertTrue(clam.position().equals(start), "Clam must stay at its spawn position");
            player.interactOn(clam, InteractionHand.MAIN_HAND);
            test.assertTrue(clam.isAlive(), "Net must ignore the clam");
            var shovel = new ItemStack(Items.IRON_SHOVEL);
            player.setItemInHand(InteractionHand.MAIN_HAND, shovel);
            player.interactOn(clam, InteractionHand.MAIN_HAND);
            test.assertTrue(clam.isRemoved() && shovel.getDamageValue() == 1
                            && player.getInventory().countItem(BuiltInRegistries.ITEM.get(Mari.argo("raw_clam"))) == 1,
                    "Shovel must give one original Manila clam");
            checkDiscovered(test, player, Mari.CLAM.type().get());
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            test.succeed();
        });
    }

    private static void verifyPopulation(GameTestHelper test, BlockPos pos) {
        var level = test.getLevel();
        prepareWater(level, pos, Biomes.RIVER, Blocks.MUD);
        test.assertTrue(CoastalSpawning.trySpawn(level, pos, bound -> 30) == null, "Estuary must leave empty draws above its weight");
        assertSpawn(test, pos, 29, Mari.argo("hairy_crab"));

        prepareWater(level, pos, Biomes.COLD_OCEAN, Blocks.GRAVEL);
        assertSpawn(test, pos, 39, Mari.argo("brown_crab"));
        assertSpawn(test, pos, 40, Mari.argo("king_crab"));
        assertSpawn(test, pos, 55, Mari.argo("lobster"));
        assertSpawn(test, pos, 80, Mari.id("pacific_abalone"));

        prepareWater(level, pos, Biomes.BEACH, Blocks.SAND);
        assertSpawn(test, pos, 99, Mari.id("manila_clam"));
        assertSpawn(test, pos, 100, Mari.id("bamboo_razor_clam"));
        assertSpawn(test, pos, 145, Mari.id("fida_scallop"));
        assertSpawn(test, pos, 185, Mari.argo("prawn"));
        assertSpawn(test, pos, 250, Mari.argo("swimming_crab"));

        prepareWater(level, pos, Biomes.MANGROVE_SWAMP, Blocks.MUD);
        assertSpawn(test, pos, 145, Mari.id("fida_oyster"));
        assertSpawn(test, pos, 345, Mari.argo("mud_crab"));

        prepareWater(level, pos, Biomes.WARM_OCEAN, Blocks.STONE);
        assertSpawn(test, pos, 0, Mari.argo("lobster"));
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        test.assertTrue(CoastalSpawning.trySpawn(level, pos, bound -> 0) == null, "Dry columns reject seafood");
    }

    @GameTest(template = "shore")
    public static void allStaticSeafoodIsCollectible(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "StaticSeafood"));
        if (player.connection.getConnection().channel() == null) {
            new EmbeddedChannel(player.connection.getConnection());
        }
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        player.moveTo(pos.getX(), pos.getY(), pos.getZ(), 0, 0);
        int tested = 0;
        for (var shell : Mari.SHELLFISH) {
            var type = shell.type().get();
            var entry = Mari.SPECIES.snapshot().byType().get(type);
            test.assertTrue(entry != null && entry.definition().stationary(), "Missing static data for " + shell.path());
            var target = test.spawn(type, 3, 2, 2);
            test.assertTrue(target.canBreatheUnderwater() && target.isNoAi() && !target.isNoGravity()
                            && target.isPickable() && !target.isPushable() && !target.canBeCollidedWith(),
                    "Incorrect static or interaction traits for " + shell.path());
            checkDictionaryEntry(test, type);
            var shovel = new ItemStack(Items.IRON_SHOVEL);
            var raw = entry.raw();
            test.assertTrue(shell.buried() == (entry.definition().harvest() == CoastalSpecies.Harvest.SHOVEL),
                    "Collection and model burial must agree for " + shell.path());
            test.assertTrue(entry.definition().foodCategory().isPresent()
                            == !BuiltInRegistries.ITEM.getKey(raw).getPath().startsWith("specimen_"),
                    "Food category must exclude specimens for " + shell.path());
            int before = player.getInventory().countItem(raw);
            player.setItemInHand(InteractionHand.MAIN_HAND, shell.buried() ? ItemStack.EMPTY : shovel);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            test.assertTrue(target.isAlive() && shovel.getDamageValue() == 0
                            && player.getInventory().countItem(raw) == before, "Wrong tool collected " + shell.path());
            player.setItemInHand(InteractionHand.MAIN_HAND, shell.buried() ? shovel : ItemStack.EMPTY);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            test.assertTrue(target.isRemoved() && player.getInventory().countItem(raw) == before + 1
                            && shovel.getDamageValue() == (shell.buried() ? 1 : 0), "Incorrect harvest of " + shell.path());
            checkDiscovered(test, player, type);
            tested++;
        }
        test.assertTrue(tested == 34, "Expected the 29 new species and five existing static entities");
        test.succeed();
    }

    @GameTest(template = "shore", batch = "mobile_catch")
    public static void allMobileSeafoodCanBeCaughtAndDropsLoot(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "MobileSeafood"));
        if (player.connection.getConnection().channel() == null) {
            new EmbeddedChannel(player.connection.getConnection());
        }
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        player.moveTo(pos.getX(), pos.getY(), pos.getZ(), 0, 0);
        test.assertTrue(Mari.MOBILE.size() == 14, "Expected 14 new mobile types");
        for (var mobile : Mari.MOBILE) {
            var type = mobile.type().get();
            var entry = Mari.SPECIES.snapshot().byType().get(type);
            test.assertTrue(entry != null && entry.definition().harvest() == CoastalSpecies.Harvest.NET,
                    "Missing net collection for " + mobile.path());
            var animal = test.spawn(type, 3, 2, 2);
            checkDictionaryEntry(test, type);
            var raw = entry.raw();
            int before = player.getInventory().countItem(raw);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.interactOn(animal, InteractionHand.MAIN_HAND);
            test.assertTrue(animal.isAlive(), "Empty hand collected " + mobile.path());
            var net = new ItemStack(Mari.NET.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, net);
            player.interactOn(animal, InteractionHand.MAIN_HAND);
            player.interactOn(animal, InteractionHand.MAIN_HAND);
            test.assertTrue(animal.isRemoved() && net.getDamageValue() == 1
                    && player.getInventory().countItem(raw) == before + 1, "Incorrect catch for " + mobile.path());
            checkDiscovered(test, player, type);

            var killed = test.spawn(type, 3, 2, 2);
            killed.hurt(level.damageSources().playerAttack(player), 100F);
            var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4), drop -> drop.getItem().is(raw));
            test.assertTrue(!killed.isAlive() && drops.size() == 1 && drops.getFirst().getItem().getCount() == 1,
                    "Missing kill loot for " + mobile.path());
            killed.discard();
            drops.getFirst().discard();
        }
        test.succeed();
    }

    @GameTest(template = "shore", batch = "mobile_movement", timeoutTicks = 700)
    public static void mobileSeafoodCanNavigate(GameTestHelper test) {
        var level = test.getLevel();
        var start = test.absolutePos(new BlockPos(3, 2, 3));
        var dryStart = start.above(5);
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 5; z++) {
                level.setBlockAndUpdate(start.offset(x, -1, z), Blocks.SANDSTONE.defaultBlockState());
                level.setBlockAndUpdate(dryStart.offset(x, -1, z), Blocks.SANDSTONE.defaultBlockState());
                for (int y = 0; y < 3; y++) level.setBlockAndUpdate(start.offset(x, y, z), Blocks.WATER.defaultBlockState());
            }
        }
        int tick = 1;
        for (var mobile : Mari.MOBILE) {
            int verifyAt = tick + 45;
            test.runAfterDelay(tick, () -> {
                var animal = mobile.type().get().create(level);
                test.assertTrue(animal != null, "Missing entity " + mobile.path());
                test.assertTrue(!animal.goalSelector.getAvailableGoals().isEmpty(), "Missing movement goal for " + mobile.path());
                // Keep the fixture path from being replaced by a fresh random idle goal.
                animal.removeAllGoals(goal -> true);
                var style = animal.movement();
                var origin = style == CoastalMobileSeafood.Movement.WALK || style == CoastalMobileSeafood.Movement.AMPHIBIOUS
                        ? dryStart : style == CoastalMobileSeafood.Movement.SWIM ? start.above() : start;
                animal.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5, 0F, 0F);
                level.addFreshEntity(animal);
                test.runAfterDelay(2, () -> test.assertTrue(
                        animal.getNavigation().moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 1),
                        "No navigation path for " + mobile.path() + " (water=" + animal.isInWater() + ")"));
                test.runAfterDelay(45, () -> {
                    var displacement = animal.position().subtract(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
                    boolean aquatic = style == CoastalMobileSeafood.Movement.SWIM
                            || style == CoastalMobileSeafood.Movement.BOTTOM;
                    test.assertTrue(displacement.z > 0.28 && animal.isAlive()
                                    && (aquatic ? animal.isInWater() : !animal.isInWater()),
                            "Invalid movement for " + mobile.path() + ": " + displacement
                                    + ", water=" + animal.isInWater());
                    animal.discard();
                });
            });
            tick = verifyAt + 1;
        }
        test.runAfterDelay(tick, test::succeed);
    }

    @GameTest(template = "shore", batch = "mobile_spawn", timeoutTicks = 115)
    public static void deterministicSpeciesConditionsAndCreation(GameTestHelper test) {
        var level = test.getLevel();
        var anchor = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "MobileSpawns"));
        if (anchor.connection.getConnection().channel() == null) new EmbeddedChannel(anchor.connection.getConnection());
        var playerPos = test.absolutePos(new BlockPos(2, 2, -15));
        anchor.moveTo(playerPos.getX() + 0.5, playerPos.getY(), playerPos.getZ() + 0.5, 0, 0);
        level.addNewPlayer(anchor);
        var snapshot = Mari.SPECIES.snapshot();
        var matrix = new com.google.gson.JsonArray();
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        int tick = 28;
        for (var entry : snapshot.spawning()) {
            test.runAfterDelay(tick++, () -> {
                    var spawn = entry.definition().spawn().orElseThrow();
                    var habitat = spawn.habitats().getFirst();
                    var biome = switch (habitat.region()) {
                        case SANDY_SHORE -> Biomes.BEACH;
                        case ROCKY_SHORE -> Biomes.STONY_SHORE;
                        case WARM_OCEAN -> Biomes.WARM_OCEAN;
                        case COLD_OCEAN -> Biomes.COLD_OCEAN;
                        case MANGROVE_MUDFLAT -> Biomes.MANGROVE_SWAMP;
                        case ESTUARY -> Biomes.RIVER;
                    };
                    var substrate = switch (habitat.substrates().getFirst().getPath()) {
                        case "substrate/sand" -> Blocks.SAND;
                        case "substrate/mud" -> Blocks.MUD;
                        default -> Blocks.STONE;
                    };
                    prepareWater(level, pos, biome, substrate);
                    if (spawn.maxDepth() == 0) level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    var site = CoastalEcology.inspect(level, pos);
                    test.assertTrue(site != null && site.accepts(habitat), "Invalid habitat fixture for " + entry.id());
                    int roll = rollFor(site, entry);
                    var spawned = CoastalSpawning.trySpawn(level, pos, ignored -> roll);
                    test.assertTrue(spawned != null && spawned.getType() == entry.type(),
                            "Natural spawn missing for " + entry.id() + ", spawned " + spawned);
                    var row = new com.google.gson.JsonObject();
                    row.addProperty("entity", entry.definition().entity().toString());
                    row.addProperty("static", entry.definition().stationary()); row.addProperty("reused_fida", entry.definition().reused());
                    row.addProperty("weight", spawn.weight()); row.addProperty("min_depth", spawn.minDepth()); row.addProperty("max_depth", spawn.maxDepth());
                    row.addProperty("local_species_cap", CoastalSettings.cap(entry)); row.addProperty("class_cap", entry.definition().stationary()?CoastalSettings.STATIC_LOCAL_LIMIT.get():CoastalSettings.ACTIVE_LOCAL_LIMIT.get());
                    row.addProperty("mob_category", entry.type().getCategory().getName()); row.addProperty("renew", spawn.renew());
                    var budget = level.getChunkSource().getLastSpawnState();
                    row.addProperty("mob_category_default_per_chunk", entry.type().getCategory().getMaxInstancesPerChunk());
                    row.addProperty("spawnable_chunks", budget == null ? 0 : budget.getSpawnableChunkCount());
                    row.addProperty("category_population", budget == null ? 0 : budget.getMobCategoryCounts().getInt(entry.type().getCategory()));
                    row.addProperty("category_budget_applies", !entry.definition().stationary());
                    row.addProperty("configured_period", CoastalSettings.PERIOD.get()); row.addProperty("configured_multiplier", CoastalSettings.MULTIPLIER.get());
                    row.addProperty("fixture_biome", site.biome().unwrapKey().orElseThrow().location().toString()); row.addProperty("fixture_depth", site.depth());
                    row.addProperty("fixture_substrate", BuiltInRegistries.BLOCK.getKey(site.ground().getBlock()).toString());
                    var habitats = new com.google.gson.JsonArray();
                    for (var h : spawn.habitats()) {
                        var record = new com.google.gson.JsonObject(); record.addProperty("region_tag", h.region().biomes.location().toString());
                        var resolved = new com.google.gson.JsonArray();
                        level.registryAccess().registryOrThrow(Registries.BIOME).holders().filter(b -> b.is(h.region().biomes)
                                && h.biomeFilter().map(id -> b.is(CoastalEcology.biomeTag(id))).orElse(true))
                                .forEach(b -> resolved.add(b.key().location().toString()));
                        record.add("resolved_biomes", resolved);
                        var ground = new com.google.gson.JsonArray();
                        for (var tag : h.substrates()) {
                            var t = new com.google.gson.JsonObject(); t.addProperty("tag", tag.toString()); var values = new com.google.gson.JsonArray();
                            BuiltInRegistries.BLOCK.getTag(CoastalEcology.blockTag(tag)).ifPresent(set -> set.forEach(block -> values.add(BuiltInRegistries.BLOCK.getKey(block.value()).toString())));
                            t.add("resolved_blocks", values); ground.add(t);
                        }
                        record.add("substrates", ground); habitats.add(record);
                    }
                    row.add("habitats", habitats); row.addProperty("deterministic_creation_passed", true);
                    row.addProperty("evidence_scope", "A: controlled conditions and direct internal creation; not natural tick evidence"); matrix.add(row);
                    spawned.discard();
            });
        }
        test.runAfterDelay(tick, () -> {
            level.removePlayerImmediately(anchor, Entity.RemovalReason.DISCARDED);
            try { java.nio.file.Files.writeString(java.nio.file.Path.of("natural_spawn_species_matrix.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(matrix),StandardCharsets.UTF_8); }
            catch(java.io.IOException error) { throw new java.io.UncheckedIOException(error); }
            test.succeed();
        });
    }

    static int rollFor(CoastalEcology.Site site, CoastalSpecies.Entry entry) {
        int draw = 0;
        for (var preceding : Mari.SPECIES.snapshot().spawning()) {
            if (preceding == entry) return draw;
            var rule = preceding.definition().spawn().orElseThrow();
            if (rule.renew() && site.depth() >= rule.minDepth() && site.depth() <= rule.maxDepth()
                    && rule.habitats().stream().anyMatch(site::accepts)) draw += rule.weight();
        }
        throw new IllegalArgumentException("Unknown spawn entry " + entry.id());
    }

    private static void assertSpawn(GameTestHelper test, BlockPos pos, int roll, ResourceLocation expected) {
        var entity = CoastalSpawning.trySpawn(test.getLevel(), pos, bound -> roll);
        test.assertTrue(entity != null && expected.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())),
                "Expected natural spawn " + expected + " at draw " + roll + ", got " + entity);
        entity.discard();
    }

    static void prepareWater(ServerLevel level, BlockPos pos, ResourceKey<Biome> biome, Block bottom) {
        var holder = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(biome);
        for (int dx : new int[]{-4, 4}) {
            for (int dz : new int[]{-4, 4}) {
                level.getChunkAt(pos.offset(dx, 0, dz)).fillBiomesFromNoise(
                        (x, y, z, sampler) -> holder, level.getChunkSource().randomState().sampler());
            }
        }
        for (int dy = 1; dy <= 12; dy++) {
            level.setBlockAndUpdate(pos.above(dy), Blocks.AIR.defaultBlockState());
        }
        // The flat test world may have livestock admitted before the fixture starts.
        var chunk = level.getChunkAt(pos).getPos();
        var column = new AABB(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                chunk.getMaxBlockX() + 1, level.getMaxBuildHeight(), chunk.getMaxBlockZ() + 1);
        level.getEntitiesOfClass(Entity.class, column, entity -> entity instanceof Animal || entity instanceof WaterAnimal)
                .forEach(Entity::discard);
        level.setBlockAndUpdate(pos.below(), bottom.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
    }

    @GameTest(template = "shore")
    public static void allNativeSeafoodCanBeHarvested(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "SeafoodTester"));
        if (player.connection.getConnection().channel() == null) {
            new EmbeddedChannel(player.connection.getConnection());
        }
        var pos = test.absolutePos(new BlockPos(3, 2, 3));
        player.moveTo(pos.getX(), pos.getY(), pos.getZ(), 0, 0);

        for (String path : List.of("king_crab", "brown_crab", "lobster", "hairy_crab", "prawn", "mud_crab", "swimming_crab")) {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.argo(path)).orElseThrow();
            var raw = BuiltInRegistries.ITEM.getOptional(Mari.argo("raw_" + path)).orElseThrow();
            var target = test.spawn(type, 3, 2, 4);
            var net = new ItemStack(Mari.NET.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, net);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            test.assertTrue(target.isRemoved() && net.getDamageValue() == 1
                    && player.getInventory().countItem(raw) == 1, "Net must yield one original raw " + path);
            checkDiscovered(test, player, type);
        }

        for (String path : List.of("manila_clam", "bamboo_razor_clam", "pacific_abalone", "fida_scallop", "fida_oyster")) {
            String rawPath = switch (path) {
                case "manila_clam" -> "clam";
                case "bamboo_razor_clam" -> "razor_clam";
                case "pacific_abalone" -> "abalone";
                case "fida_scallop" -> "scallop";
                case "fida_oyster" -> "oyster";
                default -> throw new IllegalArgumentException(path);
            };
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.id(path))
                    .orElseThrow(() -> new IllegalStateException("Missing shellfish entity " + path));
            var raw = BuiltInRegistries.ITEM.getOptional(Mari.argo("raw_" + rawPath)).orElseThrow();
            var target = test.spawn(type, 3, 2, 4);
            test.assertTrue(target instanceof net.minecraft.world.entity.Mob mob
                    && mob.isNoAi() && mob.canBreatheUnderwater() && !mob.isPushable(), "Static water traits for " + path);
            checkDictionaryEntry(test, type);
            boolean buried = rawPath.equals("clam") || rawPath.equals("razor_clam");
            var shovel = new ItemStack(Items.IRON_SHOVEL);
            player.setItemInHand(InteractionHand.MAIN_HAND, buried ? ItemStack.EMPTY : shovel);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            test.assertTrue(target.isAlive() && shovel.getDamageValue() == 0, "Wrong tool must leave " + path);
            player.setItemInHand(InteractionHand.MAIN_HAND, buried ? shovel : ItemStack.EMPTY);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            player.interactOn(target, InteractionHand.MAIN_HAND);
            test.assertTrue(target.isRemoved() && player.getInventory().countItem(raw) == 1
                    && shovel.getDamageValue() == (buried ? 1 : 0), "Collect original raw " + path + " once");
            checkDiscovered(test, player, type);

            String recipe = switch (rawPath) {
                case "clam" -> "stir_fried_clams";
                case "razor_clam" -> "razor_clam_scrambled_eggs";
                case "abalone" -> "braised_abalone";
                case "scallop" -> "roast_scallop_from_smelting";
                case "oyster" -> "oyster_sauce";
                default -> throw new IllegalArgumentException(rawPath);
            };
            var dish = level.getRecipeManager().byKey(Mari.argo(recipe)).orElseThrow();
            test.assertTrue(dish.value().getIngredients().stream().anyMatch(ingredient -> ingredient.test(new ItemStack(raw))),
                    "Original recipe must accept harvested " + rawPath);
        }
        test.succeed();
    }

    @GameTest(template = "shore")
    @SuppressWarnings("unchecked")
    public static void cookingAcceptsBothClams(GameTestHelper test) throws ReflectiveOperationException {
        var level = test.getLevel();
        var holder = level.getRecipeManager().byKey(Mari.argo("stir_fried_clams")).orElseThrow();
        var recipe = (Recipe<RecipeInput>) holder.value();
        test.assertTrue(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toString().equals("fidworkblock:cooking"),
                "FIDA recipe must retain its original cooking type");
        var input = Class.forName("com.fidtest.recipe.CookingRecipeInput").getConstructor(List.class);
        var pepper = BuiltInRegistries.ITEM.get(ResourceLocation.parse("flavor_immersed_daily:redrepper"));
        for (var clam : List.of(BuiltInRegistries.ITEM.get(Mari.argo("raw_clam")), Mari.HARD_CLAM.get())) {
            var mix = (RecipeInput) input.newInstance(List.of(new ItemStack(clam), new ItemStack(pepper)));
            test.assertTrue(recipe.matches(mix, level), "Unprocessed clam must match: " + clam);
            test.assertTrue(recipe.assemble(mix, level.registryAccess())
                    .is(BuiltInRegistries.ITEM.get(Mari.argo("stir_fried_clams"))), "Original dish must be retained");
        }
        test.succeed();
    }

    @GameTest(template = "shore", batch = "ingredient_compat")
    @SuppressWarnings("unchecked")
    public static void seafoodTagsAndCompatibilityRecipes(GameTestHelper test) throws Exception {
        var level = test.getLevel();
        var general = TagKey.create(Registries.ITEM, Mari.id("foods/raw_seafood"));
        int edible = 0;
        int collection = 0;
        for (var entry : Mari.SPECIES.snapshot().byType().values()) {
            var stack = new ItemStack(entry.raw());
            var tag = entry.definition().foodCategory();
            if (tag.isPresent()) {
                test.assertTrue(stack.is(TagKey.create(Registries.ITEM, tag.orElseThrow())) && stack.is(general),
                        "Food tags omit " + entry.id());
                edible++;
            } else {
                var profile = GeneratedContent.FOOD.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
                test.assertTrue(!stack.is(general) || profile != null && profile.edible() && !profile.toxic(), "Ornamental or toxic specimen in ordinary seafood tag " + entry.id());
                collection++;
            }
        }
        test.assertTrue(edible == 39 && collection == 16, "The complete food and specimen roster should be checked");
        var cookingInput = Class.forName("com.fidtest.recipe.CookingRecipeInput").getConstructor(List.class);
        try (var reader = new InputStreamReader(
                CoastalGameTests.class.getResourceAsStream("/coastal_compat_recipes.json"), StandardCharsets.UTF_8)) {
            var records = JsonParser.parseReader(reader).getAsJsonArray();
            test.assertTrue(records.size() == 41, "All packaged compatibility recipes should be checked");
            for (var element : records) {
                var record = element.getAsJsonObject();
                var id = ResourceLocation.parse(record.get("recipe").getAsString());
                var recipe = (Recipe<RecipeInput>) level.getRecipeManager().byKey(id).orElseThrow().value();
                String type = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toString();
                test.assertTrue(type.equals(record.get("type").getAsString()), "Processing type changed for " + id);
                var output = BuiltInRegistries.ITEM.get(ResourceLocation.parse(record.get("output").getAsString()));
                var expectedCount = record.get("count").getAsInt();
                var ingredients = recipe.getIngredients();
                for (var replacement : record.getAsJsonArray("modified")) {
                    var swap = replacement.getAsJsonObject();
                    int index = swap.get("index").getAsInt();
                    var tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(swap.get("tag").getAsString()));
                    var candidates = BuiltInRegistries.ITEM.getTag(tag).orElseThrow();
                    test.assertTrue(candidates.size() > 1, "Empty or unchanged compatibility tag " + tag);
                    for (var member : candidates) {
                        var inputStacks = new java.util.ArrayList<ItemStack>();
                        for (int i = 0; i < ingredients.size(); i++) {
                            inputStacks.add(i == index ? new ItemStack(member.value()) : ingredients.get(i).getItems()[0].copy());
                        }
                        var input = type.equals("fidworkblock:cooking") ? (RecipeInput) cookingInput.newInstance(inputStacks)
                                : new SingleRecipeInput(inputStacks.getFirst());
                        test.assertTrue(recipe.matches(input, level), "Incompatible ingredient for " + id + ": " + member);
                        var cooked = recipe.assemble(input, level.registryAccess());
                        test.assertTrue(cooked.is(output) && cooked.getCount() == expectedCount, "Incorrect output for " + id);
                    }
                }
            }
        }
        test.succeed();
    }

    private static void checkDictionaryEntry(GameTestHelper test, EntityType<?> type) throws ReflectiveOperationException {
        if (!ModList.get().isLoaded("biologydictionary")) return;
        var api = Class.forName("io.github.xienaoban.biologydictionary.api.EntityInfoApi");
        var entry = (Optional<?>) api.getMethod("getEntityEntry", EntityType.class).invoke(null, type);
        test.assertTrue(entry.isPresent(), "Biology Dictionary must recognize " + type);
        var found = entry.orElseThrow();
        test.assertTrue(!(Boolean) found.getClass().getMethod("isInstanceCreationFailed").invoke(found),
                "Biology Dictionary must create the display entity for " + type);
    }

    private static void checkDiscovered(GameTestHelper test, ServerPlayer player, EntityType<?> type) {
        if (!ModList.get().isLoaded("biologydictionary")) return;
        try {
            var api = Class.forName("io.github.xienaoban.biologydictionary.api.ServerDiscoveryApi");
            var record = (Optional<?>) api.getMethod("getRecord", ServerPlayer.class, EntityType.class)
                    .invoke(null, player, type);
            test.assertTrue(record.isPresent(), "Capture must leave a Biology Dictionary record for " + type);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Biology Dictionary test API call failed", e);
        }
    }
}
