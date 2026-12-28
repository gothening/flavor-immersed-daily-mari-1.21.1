package com.flavor_immersed_daily_mari;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

final class ArgoSpawning {
    private static final List<String> poultry = List.of(
            "duck", "goose", "quail", "pigeon", "turkey");
    private static final List<String> fresh = List.of(
            "bass", "bighead_carp", "black_carp", "black_fish", "catfish",
            "chinese_carp", "crucian_carp", "goby", "grass_carp", "hairy_crab",
            "loach", "mandarin_fish", "mud_crab", "pleco", "prawn",
            "rectum", "redfin", "silver_carp", "swimming_crab", "tench",
            "tilapia", "turtle");
    private static final List<String> salt = List.of(
            "anglerfish", "brown_crab", "chinese_mackerel", "eel", "grouper",
            "hairtail", "japanese_halfbeak", "king_crab", "lobster", "pacific_saury",
            "sardine", "silvery_pomfret", "swordfish", "tuna");
    private static final List<String> bottomDwellers = List.of(
            "anglerfish", "brown_crab", "eel", "grouper", "king_crab",
            "lobster");

    static List<String> aquaticIds() {
        return java.util.stream.Stream.concat(fresh.stream(), salt.stream()).toList();
    }

    private record LandKey(long chunk, String species) {}
    private static final class LandRound {
        private int round = -1;
        private final Map<LandKey, Integer> attempts = new HashMap<>();

        boolean reserve(int tick, long chunk, String species) {
            if (round != tick / 400) {
                round = tick / 400;
                attempts.clear();
            }
            return attempts.merge(new LandKey(chunk, species), 1, Integer::sum) <= 2;
        }
    }

    private static final Map<ServerLevel, LandRound> landRounds = new WeakHashMap<>();

    private static boolean landSpecies(String name) {
        return poultry.contains(name) || name.equals("bullfrog") || name.equals("bamboorat");
    }

    // Both FIDA herds and Mari's optional spawner enter here before world insertion.
    static boolean admitLand(ServerLevel level, Mob mob) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (!id.getNamespace().equals("flavor_immersed_daily_argo") || !landSpecies(id.getPath())) return true;
        var round = landRounds.computeIfAbsent(level, ignored -> new LandRound());
        return round.reserve(level.getServer().getTickCount(), mob.chunkPosition().toLong(), id.getPath())
                && room(level, mob.blockPosition(), false);
    }

    static void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % 400 != 0 || !CoastalSettings.argoSpawns.get()) return;
        var level = server.overworld();
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        for (var player : level.players()) {
            if (player.isSpectator()) continue;
            if (level.random.nextInt(5) == 0) attempt(level, player, false);
            if (CoastalSettings.argoChunkCap.get() > 0 && CoastalSettings.argoAreaCap.get() > 0
                    && level.random.nextInt(100) < CoastalSettings.argoFishPercent.get()) attempt(level, player, true);
        }
    }

    private static boolean room(ServerLevel level, BlockPos p, boolean water) {
        int local = 0, area = 0;
        var box = new AABB(p.getX()-64, level.getMinBuildHeight(), p.getZ()-64,
                p.getX()+65, level.getMaxBuildHeight(), p.getZ()+65);
        for (var mob : level.getEntitiesOfClass(Mob.class, box, Mob::isAlive)) {
            var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
            if (!id.getNamespace().equals("flavor_immersed_daily_argo")) continue;
            String name = id.getPath();
            if (!(water ? fresh.contains(name) || salt.contains(name)
                    : landSpecies(name))) continue;
            double dx = mob.getX()-p.getX(), dz = mob.getZ()-p.getZ();
            if (dx*dx + dz*dz <= 4096 && ++area >= (water ? CoastalSettings.argoAreaCap.get() : 6)) return false;
            if (mob.chunkPosition().x == (p.getX() >> 4) && mob.chunkPosition().z == (p.getZ() >> 4)
                    && ++local >= (water ? CoastalSettings.argoChunkCap.get() : 2)) return false;
        }
        return true;
    }

    private static void attempt(ServerLevel level, ServerPlayer player, boolean water) {
        var rng = level.random;
        for (int i = 0; i < (water ? 8 : 2); i++) {
            double angle = rng.nextDouble()*Math.PI*2, radius = 24 + rng.nextDouble()*24;
            var column = BlockPos.containing(player.getX()+Math.cos(angle)*radius,
                    level.getMinBuildHeight(), player.getZ()+Math.sin(angle)*radius);
            if (!level.isLoaded(column)) continue;
            var pos = level.getHeightmapPos(water ? Types.OCEAN_FLOOR : Types.MOTION_BLOCKING_NO_LEAVES, column);
            var biome = level.getBiome(pos);
            String name;
            if (water) {
                boolean ocean = biome.is(BiomeTags.IS_OCEAN);
                var pool = ocean ? salt : fresh;
                name = pool.get(rng.nextInt(pool.size()));
                if (ocean && !bottomDwellers.contains(name)) {
                    int depth = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, column).getY()-pos.getY();
                    if (depth < 2) continue;
                    pos = pos.above(rng.nextInt(depth-1));
                }
                if (!level.getFluidState(pos).is(FluidTags.WATER)
                        || !level.getFluidState(pos.above()).is(FluidTags.WATER)) continue;
            } else {
                var floor = level.getBlockState(pos.below());
                if (!(floor.is(BlockTags.DIRT) || floor.is(BlockTags.SAND)
                        || floor.is(Blocks.GRAVEL) || floor.is(Blocks.MUD))) continue;
                if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())
                        || level.getMaxLocalRawBrightness(pos) < 9) continue;
                String path = biome.unwrapKey().map(key -> key.location().getPath()).orElse("");
                name = path.contains("bamboo_jungle") ? "bamboorat"
                        : path.contains("swamp") || path.contains("mangrove") ? "bullfrog"
                        : path.contains("river") || path.contains("beach") ? "duck"
                        : poultry.get(rng.nextInt(poultry.size()));
            }
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Mari.argo(name)).orElse(null);
            if (type == null || !room(level, pos, water) || !(type.create(level) instanceof Mob mob)) continue;
            if (water && !CoastalSettings.allow(name, rng)) return;
            mob.moveTo(pos.getX()+.5, pos.getY()+(water ? .2 : 0), pos.getZ()+.5, rng.nextFloat()*360, 0);
            if (!level.noCollision(mob)) continue;
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
            if (level.addFreshEntity(mob)) return;
        }
    }
}
