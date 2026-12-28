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
    private static final int MAX_VERTICAL_DISTANCE = CoastalEcology.MAX_WATER_DEPTH + 16;
    private static final int SHARED_BUDGET_RADIUS = 32;
    private static final int MAX_RECENT_HARVESTS = 4096;
    private static final Map<ServerLevel, LinkedHashMap<Long, Long>> HARVESTS = new WeakHashMap<>();
    private static final Map<ServerLevel, CapUse> CAP_USE = new WeakHashMap<>();
    private static final BlockPos[] GROUP_OFFSETS = {
            BlockPos.ZERO, new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(-1, 0, 0)
    };

    private record Candidate(CoastalSpecies.Entry entry, int weight, int cap) {}
    record CapUse(NaturalSpawner.SpawnState state, EnumMap<MobCategory, Integer> accepted) {}

    private CoastalSpawning() {}

    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Breaker.tick(level);
        ShoalWorldgen.restoreShallows(level);
        long start = CoastalSpawnDiagnostics.ENABLED ? System.nanoTime() : 0;
        var random = level.getRandom();
        if (CoastalSpawnDiagnostics.ENABLED) CoastalSpawnDiagnostics.tickDriven = true;
        try {
        int columns = replenish(level, level.getGameTime(), player -> player.blockPosition().offset(
                random.nextInt(2 * MAX_DISTANCE + 1) - MAX_DISTANCE, 0,
                random.nextInt(2 * MAX_DISTANCE + 1) - MAX_DISTANCE), random::nextInt);
        if (CoastalSpawnDiagnostics.ENABLED) CoastalSpawnDiagnostics.cycle(level, columns, System.nanoTime() - start);
        } finally { if (CoastalSpawnDiagnostics.ENABLED) CoastalSpawnDiagnostics.tickDriven = false; }
    }

    // Returns the number of sampled columns, including unavailable columns.
    static int replenish(ServerLevel level, long tick, Function<ServerPlayer, BlockPos> sample, IntUnaryOperator draw) {
        int period = CoastalSettings.PERIOD.get();
        if (!CoastalSettings.RENEW.get() || period == 0 || !level.dimension().equals(Level.OVERWORLD)
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return 0;
        int attempts = 0;
        var players = level.players();
        if (players.isEmpty()) return 0;
        period = Math.max(1, period / 4);
        int first = Math.floorMod(tick / period, players.size());
        for (int offset = 0; offset < players.size(); offset++) {
            var player = players.get((first + offset) % players.size());
            if (player.isSpectator() || Math.floorMod(tick + player.getId(), period) != 0
                    || sharesPlayerBudget(players, player, first, offset)) continue;
            int attemptsHere = CoastalSettings.ATTEMPTS.get();
            attemptsHere *= 2;
            int maxRate = Math.max(100, Math.max(Math.max(CoastalSettings.shallowRate.get(), CoastalSettings.dryRate.get()),
                    Math.max(CoastalSettings.twoRate.get(), CoastalSettings.coastRate.get())));
            int passes=(maxRate+99)/100;
            for (int i = 0; i < attemptsHere*passes; i++) {
                if (attempts == CoastalSettings.TICK_BUDGET.get()) return attempts;
                attempts++;
                BlockPos column = sample.apply(player);
                double dx = player.getX() - (column.getX() + 0.5);
                double dz = player.getZ() - (column.getZ() + 0.5);
                if (dx * dx + dz * dz > MAX_DISTANCE * MAX_DISTANCE) { CoastalSpawnDiagnostics.reject(level, "horizontal_distance"); continue; }
                if (!CoastalEcology.loaded(level, column)) { CoastalSpawnDiagnostics.reject(level, "chunk_not_loaded"); continue; }
                BlockPos floor = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, column);
                int rate=rate(level,floor);
                int extra=rate-100*(i/attemptsHere);
                if (extra<=0 || (extra<100 && draw.applyAsInt(100)>=extra)) continue;
                if (Math.abs(floor.getY() - player.getY()) <= MAX_VERTICAL_DISTANCE) trySpawn(level, floor, draw, tick);
                else CoastalSpawnDiagnostics.reject(level, "vertical_distance");
            }
        }
        return attempts;
    }

    private static int rate(ServerLevel level, BlockPos floor) {
        var biome=level.getBiome(floor);
        boolean shoal=biome.is(ShoalWorldgen.SHOAL);
        if (!shoal && !biome.is(ShoalWorldgen.COAST) && !biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return 100;
        int depth=level.getSeaLevel()-floor.getY();
        if (depth<=0 && depth>=-3 && level.isEmptyBlock(floor)) return shoal ? CoastalSettings.dryRate.get() : CoastalSettings.coastRate.get();
        if (depth<1 || depth>2 || !level.isEmptyBlock(floor.above(depth))) return 100;
        for (int y=0; y<depth; y++) if (!SeaweedSand.source(level,floor.above(y))) return 100;
        if (!shoal && !openSea(level,floor.above(depth-1))) return 100;
        return depth==1 ? CoastalSettings.shallowRate.get() : CoastalSettings.twoRate.get();
    }

    static boolean openSea(ServerLevel level, BlockPos surface) {
        for (var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            for (int i=1;i<=16;i++) {
                var p=surface.relative(direction,i);
                if (!SeaweedSand.source(level,p) || !level.isEmptyBlock(p.above())) break;
                if (i>=4 && level.getBiome(p).is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return true;
            }
        }
        return false;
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
        if (site == null) return null;
        if (site.ground().getBlock() instanceof SeaweedSand) {
            int percent = CoastalSettings.seaweedSandSpawnPercent.get();
            if (!CoastalSettings.seaweedSandSpawns.get() || percent == 0
                    || (percent < 100 && draw.applyAsInt(100) >= percent)) return null;
        }
        if (site.regions().isEmpty()) return null;
        if (closeToPlayer(level, pos)) { CoastalSpawnDiagnostics.reject(level, "player_too_close"); return null; }

        int baseWeight = 0;
        int total = 0;
        var eligible = new ArrayList<Candidate>();
        for (var entry : Mari.SPECIES.snapshot().spawning()) {
            var definition = entry.definition();
            var spawn = definition.spawn().orElseThrow();
            if (definition.reefRole().equals("lobster")) continue;
            boolean burrowing = definition.burrows();
            if (burrowing && !Burrows.suitable(level, pos.below(), entry)) continue;
            if (!spawn.renew()) { CoastalSpawnDiagnostics.reject(level, "species_disabled"); continue; }
            if (!burrowing && (site.depth() < spawn.minDepth() || site.depth() > spawn.maxDepth())) { CoastalSpawnDiagnostics.reject(level, "species_depth"); continue; }
            if (!burrowing && !matches(site, spawn)) {
                if (CoastalSpawnDiagnostics.ENABLED) {
                    boolean biome = spawn.habitats().stream().anyMatch(h -> site.regions().contains(h.region())
                            && CoastalSettings.regionEnabled(h.region()) && h.biomeFilter().map(id -> site.biome().is(CoastalEcology.biomeTag(id))).orElse(true));
                    CoastalSpawnDiagnostics.reject(level, biome ? "species_substrate" : "species_biome");
                }
                continue;
            }
            baseWeight += spawn.weight();
            double multiplier = definition.stationary() ? CoastalSettings.STATIC_MULTIPLIER.get() : CoastalSettings.ACTIVE_MULTIPLIER.get();
            int weight = (int) Math.round(spawn.weight() * multiplier * CoastalSettings.MULTIPLIER.get());
            int cap = CoastalSettings.cap(entry);
            if (weight > 0 && cap > 0) {
                eligible.add(new Candidate(entry, weight, cap));
                total += weight;
            } else CoastalSpawnDiagnostics.reject(level, "species_weight_or_cap_disabled");
        }
        if (total == 0) { CoastalSpawnDiagnostics.reject(level, "no_eligible_species"); return null; }

        // Leave one fifth of dense habitats empty at the default multiplier.
        int roll = draw.applyAsInt(Math.max(100, Math.max(baseWeight + baseWeight / 4, total)));
        for (var candidate : eligible) {
            roll -= candidate.weight();
            if (roll < 0) return spawnGroup(level, pos, site, candidate, tick);
        }
        CoastalSpawnDiagnostics.reject(level, "weighted_empty_roll"); return null;
    }

    private static Entity spawnGroup(ServerLevel level, BlockPos center, CoastalEcology.Site site, Candidate candidate,
                                     long tick) {
        var entry = candidate.entry();
        if (!CoastalSettings.allow(entry.definition().entity().getPath(), level.random)) return null;
        var settings = entry.definition().spawn().orElseThrow();
        Entity first = null;
        for (int i = 0; i < settings.groupSize(); i++) {
            var pos = center.offset(GROUP_OFFSETS[i]);
            var candidateSite = i == 0 ? site : CoastalEcology.inspect(level, pos);
            if (candidateSite == null || closeToPlayer(level, pos)
                    || (!entry.definition().burrows() && !matches(candidateSite, settings))) continue;
            if (recentlyHarvested(level, pos, tick)) { CoastalSpawnDiagnostics.reject(level, "harvest_cooldown"); continue; }
            if (entry.definition().burrows() && !Burrows.suitable(level, pos.below(), entry)) continue;
            if (!available(level, pos, entry, candidate.cap())) continue;
            Entity entity = entry.type().create(level, null, pos, MobSpawnType.NATURAL, false, false);
            if (!(entity instanceof Mob)) { CoastalSpawnDiagnostics.reject(level, "entity_creation_failed"); continue; }
            if (entity instanceof Mob && !entry.definition().burrows())
                entity.getPersistentData().putBoolean("MariNaturalShore",true);
            if (entry.definition().burrows() && entity instanceof CoastalShellfish shell) shell.natural();
            if (entity instanceof Mob && level.addFreshEntity(entity)) {
                CoastalSpawnDiagnostics.accepted(level, entity, candidateSite);
                if (!entry.definition().stationary()) {
                    currentBudget(level).accepted().merge(entry.type().getCategory(), 1, Integer::sum);
                }
                if (first == null) first = entity;
            } else CoastalSpawnDiagnostics.reject(level, "join_event_or_add_rejected");
        }
        return first;
    }

    private static boolean matches(CoastalEcology.Site site, CoastalSpecies.Spawn spawn) {
        return site.depth() >= spawn.minDepth() && site.depth() <= spawn.maxDepth()
                && spawn.habitats().stream().anyMatch(site::accepts);
    }

    static boolean closeToPlayer(ServerLevel level, BlockPos pos) {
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
                if (level.getChunkSource().getChunkNow(x, z) == null) { CoastalSpawnDiagnostics.reject(level, "entity_chunk_not_loaded"); return false; }
            }
        }
        if (!level.noCollision(box)) { CoastalSpawnDiagnostics.reject(level, "collision"); return false; }
        if (atLocalCap(level, pos, entry, cap)) { CoastalSpawnDiagnostics.reject(level, "local_population_cap"); return false; }
        if (level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(16,8,16)).size()>=128) return false;
        if (entry.definition().stationary()) return true;

        return capacity(level,entry);
    }

    static boolean capacity(ServerLevel level, CoastalSpecies.Entry entry) {
        if (entry.definition().stationary()) return true;
        var budget = currentBudget(level);
        var state = budget.state();
        var category = entry.type().getCategory();
        boolean available = state != null && state.getMobCategoryCounts().getInt(category) + budget.accepted().getOrDefault(category, 0)
                < (long) category.getMaxInstancesPerChunk() * state.getSpawnableChunkCount() / 289;
        if (!available) CoastalSpawnDiagnostics.reject(level, "mob_category_capacity"); return available;
    }

    static CapUse currentBudget(ServerLevel level) {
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

    static boolean recentlyHarvested(ServerLevel level, BlockPos pos, long tick) {
        var claims = HARVESTS.get(level);
        if (claims == null || CoastalSettings.COOLDOWN.get() == 0) return false;
        long key = pos.asLong();
        var until = claims.get(key);
        if (until == null) return false;
        if (tick < until) return true;
        claims.remove(key);
        return false;
    }

    static boolean atLocalCap(ServerLevel level, BlockPos pos, CoastalSpecies.Entry entry, int cap) {
        boolean stationary = entry.definition().stationary();
        int classCap = stationary ? CoastalSettings.STATIC_LOCAL_LIMIT.get() : CoastalSettings.ACTIVE_LOCAL_LIMIT.get();
        if (cap <= 0 || classCap == 0) return true;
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
        if (Reefs.get(level).full(level,pos,entry,sameSpecies,sameClass,cap,classCap)) return true;
        return stationary && Burrows.get(level).full(pos, entry.definition().entity().toString(), sameSpecies, sameClass, cap, classCap);
    }

    static void onNaturalJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()
                || !(event.getEntity() instanceof Mob mob)) return;
        var entry = Mari.SPECIES.snapshot().byType().get(mob.getType());
        var reason = mob.getSpawnType();
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return;
        if (!ArgoSpawning.admitLand(level, mob)) {
            event.setCanceled(true);
            return;
        }
        if (entry != null && entry.definition().reefRole().equals("lobster")) {
            if (!Reefs.authorized(mob)) event.setCanceled(true);
            return;
        }
        var type = mob.getType();
        if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString().equals("spawn:clam")) {
            var nearby = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(10, 4, 10),
                    other -> other.getType() == type && other.isAlive());
            if (nearby.size() >= 6) event.setCanceled(true);
            return;
        }
        if (reason != MobSpawnType.NATURAL || mob.isPersistenceRequired()) return;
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
            CoastalSpawnDiagnostics.reject(level, "upstream_overlap_local_cap_or_cooldown");
        }
    }
}
