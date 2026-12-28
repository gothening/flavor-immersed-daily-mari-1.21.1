package com.flavor_immersed_daily_mari;

import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

record Breaker(BlockPos beach, Direction land, long start) {
    private static final Map<ServerLevel,Map<Long,Long>> COOLDOWN=new WeakHashMap<>();
    private static final net.minecraft.tags.TagKey<EntityType<?>> ALLOWED=net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE,Mari.id("wash_ashore"));

    private static boolean clear(Level l,BlockPos p) {
        return l.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null
                && l.isEmptyBlock(p.above()) && l.canSeeSky(p.above());
    }

    static void find(Level l,BlockPos eye,int radius,Consumer<Breaker> emit) {
        int travel=CoastalSettings.waveTravel.get();
        int duration=CoastalSettings.waveTicks.get();
        for (int x=(eye.getX()-radius)>>3;x<=(eye.getX()+radius)>>3;x++)
            for (int z=(eye.getZ()-radius)>>3;z<=(eye.getZ()+radius)>>3;z++) {
                long now=l.getGameTime();
                long age=Math.floorMod(now+31L*x+53L*z,duration);
                var origin=new BlockPos(x*8+4,l.getSeaLevel()-1,z*8+4);
                if (origin.distSqr(eye)>radius*radius || !clear(l,origin)) continue;
                var biome=l.getBiome(origin);
                if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(ShoalWorldgen.SHOAL)) continue;
                if (!l.getBlockState(origin).is(Blocks.WATER)) continue;
                for (Direction d:Direction.Plane.HORIZONTAL) {
                    for (int n=1;n<=8;n++) {
                        var p=origin.relative(d,n);
                        if (!clear(l,p)) break;
                        var state=l.getBlockState(p);
                        if (state.is(Blocks.WATER)) continue;
                        if (!(state.is(CoastalEcology.COVER)||state.is(Blocks.SAND)||state.is(Blocks.GRASS_BLOCK)||state.is(Blocks.STONE))) break;
                        if (!channel(l,p,d,travel)) break;
                        emit.accept(new Breaker(p,d,now-age));
                        break;
                    }
                }
            }
    }

    private static boolean channel(Level level,BlockPos p,Direction d,int travel) {
        for (int n=1;n<=travel+8;n++) {
            var q=p.relative(d.getOpposite(),n);
            if (!clear(level,q) || level.getBiome(q).is(BiomeTags.IS_RIVER) || !level.getBlockState(q).is(Blocks.WATER)
                    || !level.getFluidState(q).isSource()) return false;
            if (n>=travel+3 && level.getBiome(q).is(BiomeTags.IS_OCEAN)) return true;
        }
        return false;
    }

    static void tick(ServerLevel level) {
        long day=Math.floorMod(level.getDayTime(),24000);
        if (!CoastalSettings.waves.get() || level.dimension()!=Level.OVERWORLD || level.getGameTime()%10!=0
                || day<12000 || day>=12000+CoastalSettings.ebbTicks.get()) return;
        var times=COOLDOWN.computeIfAbsent(level,k->new HashMap<>());
        times.values().removeIf(t->t<=level.getGameTime());
        for (var player:level.players()) if (!player.isSpectator())
            find(level,player.blockPosition(),32,wave->wave.wash(level,times));
    }

    private void wash(ServerLevel level,Map<Long,Long> times) {
        long key=net.minecraft.world.level.ChunkPos.asLong(beach);
        long age=level.getGameTime()-start;
        int impact=CoastalSettings.waveTicks.get()*3/4;
        if (times.containsKey(key)||age<impact||age>=impact+10||Math.floorMod(start+beach.asLong(),3)!=0) return;
        var target=beach.above();
        if (!level.hasChunksAt(target.offset(-2,0,-2),target.offset(2,0,2))) return;
        for (Direction d:Direction.Plane.HORIZONTAL) {
            var adjacent=level.getBlockState(target.relative(d));
            if (adjacent.is(Blocks.LAVA) || adjacent.is(Blocks.CACTUS) || adjacent.is(Blocks.FIRE)
                    || adjacent.is(Blocks.SOUL_FIRE) || adjacent.is(Blocks.CAMPFIRE)) return;
        }
        var site=CoastalEcology.inspect(level,target);
        if (site==null || level.getBlockState(beach).is(SeaweedSand.HOLE.get()) || site.depth()!=0 || !level.isEmptyBlock(target.above())) return;
        for (int n=1;n<=CoastalSettings.waveTravel.get();n++) {
            var p=beach.relative(land.getOpposite(),n);
            var bed=level.getBlockState(p.below());
            if (!(bed.is(CoastalEcology.SAND) || bed.is(CoastalEcology.MUD) || bed.is(CoastalEcology.COVER))) break;
            for (var mob:level.getEntitiesOfClass(Mob.class,new AABB(p))) {
                var entry=Mari.SPECIES.snapshot().byType().get(mob.getType());
                if (entry==null || !entry.definition().entity().getNamespace().equals(Mari.ID)
                        || !mob.getType().is(ALLOWED) || entry.definition().burrows() || !mob.isAlive()
                        || mob.isPassenger() || mob.isVehicle() || mob.isLeashed() || mob.hasCustomName()
                        || !mob.getPersistentData().getBoolean("MariNaturalShore") || mob.getPersistentData().getBoolean("Protected") || Reefs.resident(mob) || mob instanceof TamableAnimal
                        || !mob.getTags().isEmpty()) continue;
                var spawn=entry.definition().spawn().orElseThrow();
                if (spawn.habitats().stream().noneMatch(site::accepts)) continue;
                var box=entry.type().getSpawnAABB(target.getX()+.5,target.getY(),target.getZ()+.5);
                if (!level.noCollision(mob,box) || !level.getEntities(mob,box).isEmpty()) continue;
                if (CoastalSpawning.atLocalCap(level,target,entry,CoastalSettings.cap(entry)+1)) continue;
                if (!level.noCollision(mob,mob.getBoundingBox().expandTowards(
                        target.getX()+.5-mob.getX(),0,target.getZ()+.5-mob.getZ()))) continue;
                mob.setPos(target.getX()+.5,target.getY(),target.getZ()+.5);
                times.put(key,level.getGameTime()+CoastalSettings.washCooldown.get());
                return;
            }
        }
    }
}
