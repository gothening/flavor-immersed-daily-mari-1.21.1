package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.*;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** B-tier: real server ticks and player movement. Never calls trySpawn/replenish or creates a mob. */
@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class NaturalSpawnGameTests {
    record Arena(String name, ResourceKey<Biome> biome, int depth, List<Block> ground, BlockPos center) {}
    static final class Survey {
        final GameTestHelper test;
        final ServerLevel level;
        final ServerPlayer player;
        final List<Arena> arenas;
        final JsonObject survival = new JsonObject();
        final Set<ChunkPos> forced = new HashSet<>();
        final int period=CoastalSettings.PERIOD.get(),attempts=CoastalSettings.ATTEMPTS.get();
        final boolean rule;
        int frame;
        boolean cleaned;
        Survey(GameTestHelper test) {
            this.test=test;level=test.getLevel();rule=level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
            player=FakePlayerFactory.get(level,new GameProfile(UUID.randomUUID(),"MariTickSurvey"));
            if(player.connection.getConnection().channel()==null)new EmbeddedChannel(player.connection.getConnection());
            var base=test.absolutePos(new BlockPos(0,0,1024));
            arenas=List.of(
                arena("dry_beach",Biomes.BEACH,0,List.of(Blocks.SAND),base,0),
                arena("sand",Biomes.BEACH,2,List.of(Blocks.SAND),base,1),
                arena("rock",Biomes.STONY_SHORE,2,List.of(Blocks.STONE),base,2),
                arena("warm_reef",Biomes.WARM_OCEAN,4,List.of(Blocks.TUBE_CORAL_BLOCK,Blocks.STONE,Blocks.SAND),base,3),
                arena("cold",Biomes.COLD_OCEAN,4,List.of(Blocks.GRAVEL,Blocks.SAND),base,4),
                arena("mangrove",Biomes.MANGROVE_SWAMP,2,List.of(Blocks.MUD,Blocks.SAND),base,5),
                arena("estuary",Biomes.RIVER,2,List.of(Blocks.MUD),base,6),
                arena("deep_cold",Biomes.DEEP_COLD_OCEAN,48,List.of(Blocks.GRAVEL),base,7));
        }
        static Arena arena(String name,ResourceKey<Biome> biome,int depth,List<Block> ground,BlockPos base,int i) {
            return new Arena(name,biome,depth,ground,new BlockPos(base.getX()+512*i,80,base.getZ()));
        }
        void start() {
            test.assertTrue(CoastalSpawnDiagnostics.ENABLED,"Enable development diagnostics in the GameTest run");
            for(var arena:arenas)build(arena);
            move(arenas.getFirst());level.addNewPlayer(player);
            level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,level.getServer());
            CoastalSettings.PERIOD.set(1);CoastalSettings.ATTEMPTS.set(8);
            CoastalSpawnDiagnostics.reset(level);
            test.testInfo.addListener(new GameTestListener() {
                public void testStructureLoaded(GameTestInfo info) {}
                public void testAddedForRerun(GameTestInfo a,GameTestInfo b,GameTestRunner runner) {}
                public void testPassed(GameTestInfo info,GameTestRunner runner) {cleanup();}
                public void testFailed(GameTestInfo info,GameTestRunner runner) {write(false);cleanup();}
            });
            test.runAfterDelay(1,this::step);
        }
        void build(Arena arena) {
            var holder=level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(arena.biome());
            var center=arena.center();
            for(int cx=(center.getX()-32)>>4;cx<=(center.getX()+32)>>4;cx++)for(int cz=(center.getZ()-32)>>4;cz<=(center.getZ()+32)>>4;cz++) {
                var chunk=new ChunkPos(cx,cz);if(!level.getForcedChunks().contains(chunk.toLong())) {level.setChunkForced(cx,cz,true);forced.add(chunk);}
                level.getChunk(cx,cz).fillBiomesFromNoise((x,y,z,sampler)->holder,level.getChunkSource().randomState().sampler());
            }
            // Flat-world livestock below the raised arena count against FIDA's full-column admission cap.
            level.getEntitiesOfClass(Mob.class,new AABB(center.getX()-32,level.getMinBuildHeight(),center.getZ()-32,
                    center.getX()+33,level.getMaxBuildHeight(),center.getZ()+33)).forEach(Entity::discard);
            for(int x=-30;x<=30;x++)for(int z=-30;z<=30;z++) {
                var floor=center.offset(x,0,z);var ground=arena.ground().get(Math.floorMod(x/4+z/4,arena.ground().size()));
                level.setBlock(floor.below(2),Blocks.STONE.defaultBlockState(),2);
                level.setBlock(floor.below(),ground.defaultBlockState(),2);
                for(int y=0;y<arena.depth();y++)level.setBlock(floor.above(y),Blocks.WATER.defaultBlockState(),2);
                level.setBlock(floor.above(arena.depth()),Blocks.AIR.defaultBlockState(),2);
            }
        }
        void move(Arena arena) {
            var center=arena.center();player.moveTo(center.getX()+.5,center.getY()+arena.depth()+.2,center.getZ()+.5,0,0);
        }
        void step() {
            if(test.testInfo.isDone())return;
            frame++;
            if(frame%90==0)move(arenas.get((frame/90)%arenas.size()));
            var snapshot=CoastalSpawnDiagnostics.snapshot(level);
            var events=snapshot.has("first_events")?snapshot.getAsJsonObject("first_events"):new JsonObject();
            for(var entry:events.entrySet()) {
                var row=entry.getValue().getAsJsonObject();
                if(survival.has(entry.getKey())||level.getGameTime()-row.get("tick").getAsLong()<10)continue;
                var entity=level.getEntity(UUID.fromString(row.get("uuid").getAsString()));
                if(entity!=null&&entity.isAlive()) {var check=new JsonObject();check.addProperty("alive_after_ticks",level.getGameTime()-row.get("tick").getAsLong());check.addProperty("health",((LivingEntity)entity).getHealth());survival.add(entry.getKey(),check);}
            }
            // Remove only already-observed stock, to free the controlled survey's quotas. Never a default-density test.
            if(frame%25==0)for(var arena:arenas)
                level.getEntitiesOfClass(Mob.class,new AABB(arena.center()).inflate(38,60,38),e->Mari.SPECIES.snapshot().byType().containsKey(e.getType())&&e.tickCount>15).forEach(Entity::discard);
            if(survival.size()==55) {write(true);cleanup();test.succeed();return;}
            if(frame>=12000) {write(false);cleanup();test.fail("Natural tick evidence missing: "+missing(events)+"; survival="+survival.keySet());return;}
            test.runAfterDelay(1,this::step);
        }
        String missing(JsonObject events) {
            return Mari.SPECIES.snapshot().byType().values().stream().map(e->e.definition().entity().toString()).filter(id->!events.has(id)).sorted().toList().toString();
        }
        void write(boolean passed) {
            var result=CoastalSpawnDiagnostics.snapshot(level);result.addProperty("passed",passed);result.addProperty("test_tier","B");result.addProperty("elapsed_server_ticks",frame);
            result.addProperty("test_period",1);result.addProperty("test_attempts",8);result.addProperty("weight_multiplier",CoastalSettings.MULTIPLIER.get());
            result.addProperty("scope","Controlled artificial habitats; simulated ServerPlayer movement; real LevelTickEvent.Post; no direct spawn calls, summon, eggs or mob creation. Stock removed after observation. This is not default-world density evidence.");
            result.add("survival_checks",survival);
            try {Files.writeString(Path.of("natural_spawn_tick_test_results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result),StandardCharsets.UTF_8);}
            catch(java.io.IOException error) {throw new java.io.UncheckedIOException(error);}
        }
        void cleanup() {
            if(cleaned)return;cleaned=true;
            CoastalSettings.PERIOD.set(period);CoastalSettings.ATTEMPTS.set(attempts);
            level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(rule,level.getServer());
            level.removePlayerImmediately(player,Entity.RemovalReason.DISCARDED);
            for(var arena:arenas)level.getEntitiesOfClass(Mob.class,new AABB(arena.center()).inflate(40,64,40),e->Mari.SPECIES.snapshot().byType().containsKey(e.getType())).forEach(Entity::discard);
            forced.forEach(chunk->level.setChunkForced(chunk.x,chunk.z,false));
        }
    }
    @GameTest(template="shore",batch="z_mari_tick_survey",timeoutTicks=12500)
    public static void all55ReachableThroughRealServerTickEvents(GameTestHelper test) {new Survey(test).start();}
}
