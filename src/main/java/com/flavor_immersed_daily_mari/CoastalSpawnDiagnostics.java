package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** Development-only counters. The default JVM has no sessions, timers or spawn logs. */
@EventBusSubscriber(modid = Mari.ID)
final class CoastalSpawnDiagnostics {
    static final boolean ENABLED = Boolean.getBoolean("mari.spawnDiagnostics");
    static boolean tickDriven;
    private static final Map<ServerLevel, Session> SESSIONS = new WeakHashMap<>();
    private static final class Session {
        final Map<String, Long> reasons = new TreeMap<>();
        final Map<String, JsonObject> first = new TreeMap<>();
        long columns, accepted, nanos;
    }
    private static Session session(ServerLevel level) { return SESSIONS.computeIfAbsent(level, ignored -> new Session()); }
    static void reject(ServerLevel level, String reason) {
        if (ENABLED) session(level).reasons.merge(reason, 1L, Long::sum);
    }
    static void cycle(ServerLevel level, int columns, long nanos) {
        if (ENABLED) { var s = session(level); s.columns += columns; s.nanos += nanos; }
    }
    static void accepted(ServerLevel level, Entity entity, CoastalEcology.Site site) {
        if (!ENABLED) return;
        if (!tickDriven) { reject(level, "direct_internal_call_not_natural_evidence"); return; }
        var s = session(level); s.accepted++;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (s.first.containsKey(id)) return;
        var row = new JsonObject();
        row.addProperty("entity", id); row.addProperty("tick", level.getGameTime());
        row.addProperty("uuid", entity.getUUID().toString());
        row.addProperty("biome", site.biome().unwrapKey().orElseThrow().location().toString());
        row.addProperty("depth", site.depth()); row.addProperty("substrate", BuiltInRegistries.BLOCK.getKey(site.ground().getBlock()).toString());
        row.addProperty("position", entity.blockPosition().toShortString());
        row.addProperty("source", "LevelTickEvent.Post -> CoastalSpawning scheduler -> MobSpawnType.NATURAL");
        s.first.put(id, row); LogUtils.getLogger().info("MARI_NATURAL_FIRST {}", row);
    }
    static void reset(ServerLevel level) { if (ENABLED) SESSIONS.remove(level); }
    static JsonObject snapshot(ServerLevel level) {
        var result = new JsonObject(); result.addProperty("enabled", ENABLED);
        var s = SESSIONS.get(level); if (s == null) return result;
        result.add("first_events", new Gson().toJsonTree(s.first)); result.add("rejections", new Gson().toJsonTree(s.reasons));
        result.addProperty("sampled_columns", s.columns); result.addProperty("accepted_entities", s.accepted);
        result.addProperty("scheduler_nanos", s.nanos); return result;
    }
    @SubscribeEvent static void stopping(ServerStoppingEvent event) {
        if (!ENABLED) return;
        var result = new JsonObject();
        event.getServer().getAllLevels().forEach(level -> result.add(level.dimension().location().toString(), snapshot(level)));
        try {
            Files.writeString(Path.of(System.getProperty("mari.spawnDiagnosticsOutput", "mari_natural_spawn_diagnostics.json")),
                    new GsonBuilder().setPrettyPrinting().create().toJson(result), StandardCharsets.UTF_8);
        } catch (java.io.IOException error) { LogUtils.getLogger().error("Could not save development spawn diagnostics", error); }
    }
    @SubscribeEvent static void commands(RegisterCommandsEvent event) {
        if (!ENABLED) return;
        event.getDispatcher().register(Commands.literal("mari_spawn_diagnostics").requires(source -> source.hasPermission(2))
                .executes(context -> { var result = snapshot(context.getSource().getLevel());
                    context.getSource().sendSuccess(() -> Component.literal(result.toString()), false); return 1; })
                .then(Commands.literal("reset").executes(context -> { reset(context.getSource().getLevel()); return 1; }))
                .then(Commands.literal("export").executes(context -> {
                    var result = snapshot(context.getSource().getLevel());
                    try { Files.writeString(Path.of("mari_natural_spawn_checkpoint.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result),StandardCharsets.UTF_8); }
                    catch (java.io.IOException error) { throw new java.io.UncheckedIOException(error); }
                    context.getSource().sendSuccess(() -> Component.literal("Saved development spawn checkpoint"), false); return 1;
                })));
    }
}
