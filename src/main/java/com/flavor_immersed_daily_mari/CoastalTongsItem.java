package com.flavor_immersed_daily_mari;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class CoastalTongsItem extends Item {
    static final int CAPTURE_TICKS = 10;

    private record Capture(ServerLevel level, UUID target, InteractionHand hand, ItemStack stack, long due) {}
    // Only ServerPlayer interaction and inventory ticks access this map.
    private static final Map<ServerPlayer, Capture> CAPTURES = new WeakHashMap<>();

    CoastalTongsItem(Properties properties) {
        super(properties);
    }

    boolean begin(ServerPlayer player, InteractionHand hand, Entity target) {
        if (CAPTURES.containsKey(player) || player.getCooldowns().isOnCooldown(this) || !eligible(player, target)) return false;
        var level = player.serverLevel();
        CAPTURES.put(player, new Capture(level, target.getUUID(), hand, player.getItemInHand(hand),
                level.getGameTime() + CAPTURE_TICKS));
        player.getCooldowns().addCooldown(this, CAPTURE_TICKS);
        return true;
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var capture = CAPTURES.get(player);
        if (capture == null) return;
        var level = capture.level();
        var target = level.getEntity(capture.target());
        if (player.serverLevel() != level || player.getItemInHand(capture.hand()) != capture.stack()
                || capture.stack().isEmpty() || !eligible(player, target)) {
            CAPTURES.remove(player);
            return;
        }
        if (level.getGameTime() < capture.due()) return;
        CAPTURES.remove(player);
        var species = Mari.SPECIES.snapshot().byType().get(target.getType());
        if (species == null || species.definition().harvest() != CoastalSpecies.Harvest.TONGS) return;
        CollectionEvents.complete(level, player, capture.hand(), target, species, species.raw());
        level.playSound(null, target.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.65F, 1F);
    }

    private static boolean eligible(ServerPlayer player, Entity target) {
        return player.isAlive() && !player.isSpectator() && target instanceof Mob && target.isAlive()
                && target.level() == player.level() && player.canInteractWithEntity(target, 0)
                && Reefs.aimed(player, target);
    }
}
