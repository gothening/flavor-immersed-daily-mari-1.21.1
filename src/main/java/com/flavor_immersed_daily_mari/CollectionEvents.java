package com.flavor_immersed_daily_mari;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

final class CollectionEvents {
    private static final TagKey<Item> COMMON_SHOVELS =
            TagKey.create(Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath("c", "tools/shovels"));
    private static final TagKey<Item> COASTAL_NETS = TagKey.create(Registries.ITEM, Mari.id("tools/coastal_nets"));

    private static final TagKey<Item> COASTAL_TONGS = TagKey.create(Registries.ITEM, Mari.id("tools/coastal_tongs"));

    private CollectionEvents() {}

    static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        // The position-specific packet arrives first. Consume eligible tongs and bucket interactions there.
        var result = tongsInteraction(event, event.getTarget());
        if (result == InteractionResult.PASS) return;
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    private static InteractionResult tongsInteraction(PlayerInteractEvent event, Entity target) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return InteractionResult.PASS;
        var species = Mari.SPECIES.snapshot().byType().get(target.getType());
        if (species == null || species.definition().harvest() != CoastalSpecies.Harvest.TONGS) return InteractionResult.PASS;
        var tool = event.getItemStack();
        // FIDA catches with an empty bucket, and AbstractFish catches with a water bucket.
        if (tool.is(Items.BUCKET) || tool.is(Items.WATER_BUCKET)) return InteractionResult.FAIL;
        if (!tool.is(COASTAL_TONGS) || !(tool.getItem() instanceof CoastalTongsItem tongs)) return InteractionResult.PASS;
        return tongs.begin(player, event.getHand(), target) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    static void onTongsInteract(PlayerInteractEvent.EntityInteract event) {
        var result = tongsInteraction(event, event.getTarget());
        if (result == InteractionResult.PASS) return;
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        var player = event.getEntity();
        var target = event.getTarget();
        if (!(player.level() instanceof ServerLevel level) || target.level() != level || player.isSpectator()
                || !(target instanceof Mob) || !target.isAlive() || target.isRemoved()) return;

        var tool = event.getItemStack();
        var species = Mari.SPECIES.snapshot().byType().get(target.getType());
        if (species == null && target instanceof CoastalShellfish) return;
        var method = species == null ? CoastalSpecies.Harvest.NET : species.definition().harvest();
        if (species != null && species.definition().burrows()) {
            if (!tool.isEmpty() || !(target instanceof CoastalShellfish shell) || !shell.collectible(level.getGameTime())) return;
        } else if (!matches(method, tool)) return;
        Item raw = method == CoastalSpecies.Harvest.NET ? netIngredient(target.getType(), species) : species.raw();
        if (raw == Items.AIR) return;

        if (Reefs.resident(target) && !Reefs.aimed(player, target)) return;
        complete(level, player, event.getHand(), target, species, raw);
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    static void complete(ServerLevel level, Player player,
                         InteractionHand hand, Entity target,
                         CoastalSpecies.Entry species, Item raw) {
        // Removal precedes inventory payout, so two players can never claim the same live entity.
        target.discard();
        if (species != null) CoastalSpawning.markHarvested(level, target.blockPosition());
        player.getInventory().placeItemBackInInventory(new ItemStack(raw));
        player.getItemInHand(hand).hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    private static boolean matches(CoastalSpecies.Harvest method, ItemStack tool) {
        return switch (method) {
            case HAND -> tool.isEmpty();
            case NET -> tool.is(COASTAL_NETS);
            case TONGS -> false; // Settled by CoastalTongsItem after the use duration.
            case SHOVEL -> shovel(tool);
        };
    }

    static boolean shovel(ItemStack tool) {
        return tool.is(ItemTags.SHOVELS) || tool.is(COMMON_SHOVELS)
                    || tool.canPerformAction(ItemAbilities.SHOVEL_DIG);
    }

    static Item netIngredient(EntityType<?> type, CoastalSpecies.Entry species) {
        if (species != null && !species.definition().reused()) return species.raw();
        var legacy = CoastalSettings.NET_TARGETS.get();
        if (legacy.equals(CoastalSettings.LEGACY_DEFAULT_NET)) return species == null ? Items.AIR : species.raw();
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        for (var mapping : legacy) {
            var parsed = CoastalSettings.parseMapping(mapping);
            if (parsed != null && id.equals(parsed.type())) {
                return BuiltInRegistries.ITEM.getOptional(parsed.raw()).orElse(Items.AIR);
            }
        }
        return Items.AIR;
    }
}
