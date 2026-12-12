package com.flavor_immersed_daily_mari;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

final class CoastalSpawning {
    private static final int MIN_DISTANCE = 8;
    private static final int MAX_DISTANCE = 28;
    private static final int MAX_VERTICAL_DISTANCE = 16;
    private static final int SHARED_BUDGET_RADIUS = 32;
    private static final int MAX_RECENT_HARVESTS = 4096;
    private static final Map<ServerLevel, LinkedHashMap<Long, Long>> HARVESTS = new WeakHashMap<>();
    private static final Map<ServerLevel, CapUse> CAP_USE = new WeakHashMap<>();
    private static final BlockPos[] GROUP_OFFSETS = {
            BlockPos.ZERO, new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(-1, 0, 0)
    };

    private record Candidate(CoastalSpecies.Entry entry, int weight, int cap) {}
    private record CapUse(NaturalSpawner.SpawnState state, EnumMap<MobCategory, Integer> accepted) {}

    private CoastalSpawning() {}

    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var random = level.getRandom();
        replenish(level, level.getGameTime(), player -> player.blockPosition().offset(
                random.nextInt(2 * MAX_DISTANCE + 1) - MAX_DISTANCE, 0,
                random.nextInt(2 * MAX_DISTANCE + 1) - MAX_DISTANCE), random::nextInt);
    }

    // Returns the number of sampled columns, including unavailable columns.
    static int replenish(ServerLevel level, long tick, Function<ServerPlayer, BlockPos> sample, IntUnaryOperator draw) {
        int period = CoastalSettings.PERIOD.get();
        if (!CoastalSettings.RENEW.get() || period == 0 || !level.dimension().equals(Level.OVERWORLD)
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return 0;
        int attempts = 0;
        var players = level.players();
        if (players.isEmpty()) return 0;
        int first = Math.floorMod(tick / period, players.size());
        for (int offset = 0; offset < players.size(); offset++) {
            var player = players.get((first + offset) % players.size());
            if (player.isSpectator() || Math.floorMod(tick + player.getId(), period) != 0
                    || sharesPlayerBudget(players, player, first, offset)) continue;
            for (int i = 0; i < CoastalSettings.ATTEMPTS.get(); i++) {
                if (attempts == CoastalSettings.TICK_BUDGET.get()) return attempts;
                attempts++;
                BlockPos column = sample.apply(player);
                double dx = player.getX() - (column.getX() + 0.5);
                double dz = player.getZ() - (column.getZ() + 0.5);
                if (dx * dx + dz * dz > MAX_DISTANCE * MAX_DISTANCE || !CoastalEcology.loaded(level, column)) continue;
                BlockPos floor = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, column);
                if (Math.abs(floor.getY() - player.getY()) <= MAX_VERTICAL_DISTANCE) trySpawn(level, floor, draw, tick);
            }
        }
        return attempts;
    }

    private static boolean sharesPlayerBudget(List<ServerPlayer> players, ServerPlayer player,
                                              int first, int offset) {
        for (int i = 0; i < offset; i++) {
            var neighbor = players.get((first + i) % players.size());
            double dx = neighbor.getX() - player.getX();
            double dz = neighbor.getZ() - player.getZ();
            if (!neighbor.isSpectator() && Math.abs(neighbor.getY() - player.getY()) <= MAX_VERTICAL_DISTANCE
                    && dx * dx + dz * dz <= SHARED_BUDGET_RADIUS * SHARED_BUDGET_RADIUS) return true;
        }
        return false;
    }

    static Entity trySpawn(ServerLevel level, BlockPos pos, IntUnaryOperator draw) {
        return trySpawn(level, pos, draw, level.getGameTime());
    }

    private static Entity trySpawn(ServerLevel level, BlockPos pos, IntUnaryOperator draw, long tick) {
        var site = CoastalEcology.inspect(level, pos);
        if (site == null || site.regions().isEmpty() || closeToPlayer(level, pos)) return null;

        int baseWeight = 0;
        int total = 0;
        var eligible = new ArrayList<Candidate>();
        for (var entry : Mari.SPECIES.snapshot().spawning()) {
            var definition = entry.definition();
            var spawn = definition.spawn().orElseThrow();
            if (!spawn.renew() || !matches(site, spawn)) continue;
            baseWeight += spawn.weight();
            double multiplier = definition.stationary() ? CoastalSettings.STATIC_MULTIPLIER.get() : CoastalSettings.ACTIVE_MULTIPLIER.get();
            int weight = (int) Math.round(spawn.weight() * multiplier * CoastalSettings.MULTIPLIER.get());
            int cap = CoastalSettings.cap(entry);
            if (weight > 0 && cap > 0) {
                eligible.add(new Candidate(entry, weight, cap));
                total += weight;
            }
        }
        if (total == 0) return null;

        // Leave one fifth of dense habitats empty at the default multiplier.
        int roll = draw.applyAsInt(Math.max(100, Math.max(baseWeight + baseWeight / 4, total)));
        for (var candidate : eligible) {
            roll -= candidate.weight();
            if (roll < 0) return spawnGroup(level, pos, site, candidate, tick);
        }
        return null;
    }

    private static Entity spawnGroup(ServerLevel level, BlockPos center, CoastalEcology.Site site, Candidate candidate,
                                     long tick) {
        var entry = candidate.entry();
        var settings = entry.definition().spawn().orElseThrow();
        Entity first = null;
        for (int i = 0; i < settings.groupSize(); i++) {
            var pos = center.offset(GROUP_OFFSETS[i]);
            var candidateSite = i == 0 ? site : CoastalEcology.inspect(level, pos);
            if (candidateSite == null || !matches(candidateSite, settings) || closeToPlayer(level, pos)) continue;
            if (recentlyHarvested(level, pos, tick) || !available(level, pos, entry, candidate.cap())) continue;
            Entity entity = entry.type().create(level, null, pos, MobSpawnType.NATURAL, false, false);
            if (entity instanceof Mob && level.addFreshEntity(entity)) {
                if (!entry.definition().stationary()) {
                    currentBudget(level).accepted().merge(entry.type().getCategory(), 1, Integer::sum);
                }
                if (first == null) first = entity;
            }
        }
        return first;
    }

    private static boolean matches(CoastalEcology.Site site, CoastalSpecies.Spawn spawn) {
        return site.depth() >= spawn.minDepth() && site.depth() <= spawn.maxDepth()
                && spawn.habitats().stream().anyMatch(site::accepts);
    }

    private static boolean closeToPlayer(ServerLevel level, BlockPos pos) {
        for (var player : level.players()) {
            if (!player.isSpectator() && pos.distToCenterSqr(player.getX(), player.getY(), player.getZ())
                    < MIN_DISTANCE * MIN_DISTANCE) return true;
        }
        return false;
    }

    private static boolean available(ServerLevel level, BlockPos pos, CoastalSpecies.Entry entry, int cap) {
        var box = entry.type().getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        for (int x = (int) Math.floor(box.minX) >> 4; x <= ((int) Math.floor(box.maxX) >> 4); x++) {
            for (int z = (int) Math.floor(box.minZ) >> 4; z <= ((int) Math.floor(box.maxZ) >> 4); z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null) return false;
            }
        }
        if (!level.noCollision(box) || atLocalCap(level, pos, entry, cap)) return false;
        if (entry.definition().stationary()) return true;

        var budget = currentBudget(level);
        var state = budget.state();
        var category = entry.type().getCategory();
        return state != null && state.getMobCategoryCounts().getInt(category) + budget.accepted().getOrDefault(category, 0)
                < (long) category.getMaxInstancesPerChunk() * state.getSpawnableChunkCount() / 289;
    }

    private static CapUse currentBudget(ServerLevel level) {
        var state = level.getChunkSource().getLastSpawnState();
        var budget = CAP_USE.get(level);
        if (budget == null || budget.state() != state) {
            budget = new CapUse(state, new EnumMap<>(MobCategory.class));
            CAP_USE.put(level, budget);
        }
        return budget;
    }

    static void markHarvested(ServerLevel level, BlockPos pos) {
        if (CoastalSettings.COOLDOWN.get() == 0) return;
        var claims = HARVESTS.computeIfAbsent(level, ignored -> new LinkedHashMap<>());
        long key = pos.asLong();
        claims.remove(key);
        claims.put(key, level.getGameTime() + CoastalSettings.COOLDOWN.get());
        if (claims.size() > MAX_RECENT_HARVESTS) claims.pollFirstEntry();
    }

    private static boolean recentlyHarvested(ServerLevel level, BlockPos pos, long tick) {
        var claims = HARVESTS.get(level);
        if (claims == null || CoastalSettings.COOLDOWN.get() == 0) return false;
        long key = pos.asLong();
        var until = claims.get(key);
        if (until == null) return false;
        if (tick < until) return true;
        claims.remove(key);
        return false;
    }

    private static boolean atLocalCap(ServerLevel level, BlockPos pos, CoastalSpecies.Entry entry, int cap) {
        boolean stationary = entry.definition().stationary();
        int classCap = stationary ? CoastalSettings.STATIC_LOCAL_LIMIT.get() : CoastalSettings.ACTIVE_LOCAL_LIMIT.get();
        if (classCap == 0) return true;
        var entries = Mari.SPECIES.snapshot().byType();
        var population = level.getEntities((Entity) null, new AABB(pos).inflate(32, 16, 32),
                entity -> entity.isAlive() && entries.containsKey(entity.getType()));
        int sameSpecies = 0;
        int sameClass = 0;
        for (var entity : population) {
            if (entity.blockPosition().equals(pos)) return true;
            if (entity.getType() == entry.type() && ++sameSpecies >= cap) return true;
            if (entries.get(entity.getType()).definition().stationary() == stationary && ++sameClass >= classCap) return true;
        }
        return false;
    }

    static void onNaturalJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()
                || !(event.getEntity() instanceof Mob mob) || mob.isPersistenceRequired()
                || mob.getSpawnType() != MobSpawnType.NATURAL) return;
        var entry = Mari.SPECIES.snapshot().byType().get(mob.getType());
        if (entry == null || !entry.definition().reused() || entry.definition().spawn().isEmpty()
                || !CoastalSettings.RENEW.get() || CoastalSettings.PERIOD.get() == 0
                || CoastalSettings.MULTIPLIER.get() == 0 || CoastalSettings.ACTIVE_MULTIPLIER.get() == 0) return;
        var spawn = entry.definition().spawn().orElseThrow();
        if (!spawn.renew()) return;
        var cap = CoastalSettings.cap(entry);
        var pos = mob.blockPosition();
        var site = CoastalEcology.inspect(level, pos);
        if (cap > 0 && site != null && matches(site, spawn)
                && (recentlyHarvested(level, pos, level.getGameTime()) || atLocalCap(level, pos, entry, cap))) {
            event.setCanceled(true);
        }
    }
}
