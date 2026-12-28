package com.flavor_immersed_daily_mari;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import static com.flavor_immersed_daily_mari.SeaweedSand.*;

final class Burrows extends SavedData {
    private static final String KEY = "mari_burrows";
    private final Map<Long, Map<BlockPos, CompoundTag>> hidden = new HashMap<>();
    private final Map<UUID, CompoundTag> pending = new LinkedHashMap<>();
    BlockPos shovelPos;
    private final Set<UUID> buriedIds = new HashSet<>();

    static void rejectDuplicate(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof CoastalShellfish shell
                && get(level).buriedIds.contains(shell.getUUID())) event.setCanceled(true);
    }

    static Burrows get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(Burrows::new, Burrows::load), KEY);
    }

    static Burrows load(CompoundTag root, HolderLookup.Provider provider) {
        var data = new Burrows();
        for (Tag tag : root.getList("occupants", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag) tag;
            var pos = BlockPos.of(row.getLong("anchor"));
            if (row.getBoolean("released")) data.pending.put(row.getUUID("UUID"), row);
            else if (data.buriedIds.add(row.getUUID("UUID"))) data.bucket(pos).put(pos, row);
        }
        return data;
    }

    @Override public CompoundTag save(CompoundTag root, HolderLookup.Provider provider) {
        var rows = new ListTag();
        hidden.values().forEach(bucket -> bucket.values().forEach(row -> rows.add(row.copy())));
        pending.values().forEach(row -> rows.add(row.copy()));
        root.put("occupants", rows);
        return root;
    }

    private Map<BlockPos, CompoundTag> bucket(BlockPos pos) {
        return hidden.computeIfAbsent(ChunkPos.asLong(pos), ignored -> new HashMap<>());
    }

    boolean occupied(BlockPos pos) {
        var entries = hidden.get(ChunkPos.asLong(pos));
        return entries != null && entries.containsKey(pos);
    }

    boolean full(BlockPos center, String id, int same, int count, int cap, int classCap) {
        for (int x = (center.getX() >> 4) - 2; x <= (center.getX() >> 4) + 2; x++) {
            for (int z = (center.getZ() >> 4) - 2; z <= (center.getZ() >> 4) + 2; z++) {
                var entries = hidden.get(ChunkPos.asLong(x, z));
                if (entries == null) continue;
                for (var row : entries.entrySet()) {
                    var p = row.getKey();
                    if (Math.abs(center.getX() - p.getX()) > 32 || Math.abs(center.getZ() - p.getZ()) > 32
                            || Math.abs(center.getY() - p.getY() - 1) > 16) continue;
                    count++;
                    if (id.equals(row.getValue().getString("id"))) same++;
                }
            }
        }
        for (var row : pending.values()) {
            var offset = BlockPos.of(row.getLong("anchor")).above().subtract(center);
            if (Math.abs(offset.getX()) > 32 || Math.abs(offset.getZ()) > 32 || Math.abs(offset.getY()) > 16) continue;
            count++;
            if (id.equals(row.getString("id"))) same++;
        }
        return BurrowRules.full(same, count, cap, classCap);
    }

    static boolean suitable(ServerLevel level, BlockPos pos, CoastalSpecies.Entry entry) {
        if (!CoastalEcology.loaded(level, pos)) return false;
        var state = level.getBlockState(pos);
        if (!(state.is(SAND.get()) || state.is(HOLE.get())) || state.getValue(OCCUPIED)) return false;
        var site = CoastalEcology.inspect(level, pos.above());
        if (site == null) return false;
        var climate = ShoreClimate.at(level, pos.above());
        var spawn = entry.definition().spawn().orElseThrow();
        boolean cold = climate.ocean().is(CoastalEcology.Region.COLD_OCEAN.biomes)
                || climate.temperature(pos, true) < .15F;
        if (!entry.definition().waters().contains(cold ? "cold" :
                climate.ocean().is(CoastalEcology.Region.WARM_OCEAN.biomes) ? "warm" : "temperate")) return false;
        if (site.depth() > spawn.maxDepth()) return false;
        return spawn.habitats().stream().anyMatch(h -> site.accepts(h)
                || (CoastalSettings.regionEnabled(h.region()) && climate.ocean().is(h.region().biomes)
                && h.biomeFilter().map(id -> climate.ocean().is(CoastalEcology.biomeTag(id))).orElse(true)
                && h.substrates().stream().anyMatch(id -> state.is(CoastalEcology.blockTag(id)))));
    }

    static void seed(ServerLevel level, BlockPos pos, boolean generated, boolean creative) {
        if (!BurrowRules.maySeed(generated, creative)) return;
        if (generated && !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
        var rng = net.minecraft.util.RandomSource.create(generated ? level.getSeed() ^ pos.asLong() : level.random.nextLong());
        CoastalSpecies.Entry chosen = null;
        int total = 0;
        for (var entry : Mari.SPECIES.snapshot().spawning()) {
            if (!entry.definition().burrows() || !suitable(level, pos, entry)) continue;
            var spawn = entry.definition().spawn().orElseThrow();
            if (generated && (!spawn.renew() || CoastalSpawning.recentlyHarvested(level, pos.above(), level.getGameTime()) || CoastalSpawning.atLocalCap(level, pos.above(), entry, CoastalSettings.cap(entry)))) continue;
            total += spawn.weight();
            if (rng.nextInt(total) < spawn.weight()) chosen = entry;
        }
        if (chosen != null && (!generated || CoastalSettings.allow(chosen.definition().entity().getPath(), rng))
                && chosen.type().create(level) instanceof CoastalShellfish shell) {
            shell.setPos(pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5);
            get(level).store(level, pos, shell);
        }
    }

    boolean reserve(BlockPos pos, CompoundTag row) {
        var id = row.getUUID("UUID");
        if (occupied(pos) || pending.containsKey(id) || !buriedIds.add(id)) return false;
        row.putLong("anchor", pos.asLong());
        bucket(pos).put(pos.immutable(), row);
        return true;
    }

    boolean store(ServerLevel level, BlockPos pos, CoastalShellfish shell) {
        var state = level.getBlockState(pos);
        if (!shell.isAlive() || shell.isRemoved() || !(state.is(SAND.get()) || state.is(HOLE.get()))
                || state.getValue(OCCUPIED) || occupied(pos)) return false;
        var row = new CompoundTag();
        if (!shell.save(row) || !reserve(pos, row)) return false;
        var occupied = state(true,
                state.getValue(FILM)).setValue(OCCUPIED, true);
        if (!level.setBlockAndUpdate(pos, occupied)) {
            bucket(pos).remove(pos);
            buriedIds.remove(shell.getUUID());
            return false;
        }
        if (!occupied(pos)) {
            // A synchronous neighbour update removed the new hole before commit.
            pending.remove(shell.getUUID());
            return false;
        }
        shell.discard();
        setDirty();
        level.scheduleTick(pos, HOLE.get(), 1);
        return true;
    }

    void release(BlockPos pos) {
        var entries = hidden.get(ChunkPos.asLong(pos));
        if (entries == null) return;
        var row = entries.remove(pos);
        if (row == null) return;
        if (entries.isEmpty()) hidden.remove(ChunkPos.asLong(pos));
        row.putBoolean("released", true);
        buriedIds.remove(row.getUUID("UUID"));
        row.putBoolean("shovel", pos.equals(shovelPos));
        pending.put(row.getUUID("UUID"), row);
        setDirty();
    }

    private final Set<Long> loadedChunks = new HashSet<>();

    static void loaded(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            long key = event.getChunk().getPos().toLong();
            level.getServer().execute(() -> {
                var data = get(level);
                if (data.hidden.containsKey(key)) data.loadedChunks.add(key);
            });
        }
    }

    private void reconcile(ServerLevel level) {
        for (long key : loadedChunks) {
            var entries = hidden.get(key);
            if (entries == null) continue;
            for (var pos : List.copyOf(entries.keySet())) {
                if (!CoastalEcology.loaded(level, pos)) continue;
                var state = level.getBlockState(pos);
                if (!state.is(HOLE.get())) release(pos);
                else if (!state.getValue(OCCUPIED)) {
                    level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, true));
                    level.scheduleTick(pos, HOLE.get(), 1);
                }
            }
        }
        loadedChunks.clear();
    }

    static void retry(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var data = get(level);
        if (!data.loadedChunks.isEmpty()) data.reconcile(level);
        if (data.pending.isEmpty()) return;
        int budget = 16;
        for (var id : List.copyOf(data.pending.keySet())) {
            var row = data.pending.get(id);
            var pos = BlockPos.of(row.getLong("anchor"));
            if (!CoastalEcology.loaded(level, pos)) continue;
            if (!level.isPositionEntityTicking(pos)) continue;
            if (--budget < 0) break;
            // Rotate before retrying so a blocked anchor cannot starve later releases.
            data.pending.remove(id);
            data.pending.put(id, row);
            if (level.getEntity(id) == null) {
                if (!(EntityType.loadEntityRecursive(row.copy(), level, entity -> entity) instanceof CoastalShellfish shell)) continue;
                boolean placed = false;
                for (var target : BlockPos.withinManhattan(pos, 2, 2, 2)) {
                    if (!CoastalEcology.loaded(level, target)) continue;
                    shell.setPos(target.getX() + .5, target.getY(), target.getZ() + .5);
                    if (level.noCollision(shell)) { placed = true; break; }
                }
                if (!placed) continue;
                shell.released(level.getGameTime(), row.getBoolean("shovel"));
                if (!level.addFreshEntity(shell)) continue;
            }
            data.pending.remove(id);
            data.setDirty();
        }
    }
}
