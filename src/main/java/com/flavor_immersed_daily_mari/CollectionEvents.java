package com.flavor_immersed_daily_mari;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.InteractionResult;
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

    private CollectionEvents() {}

    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        var player = event.getEntity();
        var target = event.getTarget();
        if (!(player.level() instanceof ServerLevel level) || target.level() != level || player.isSpectator()
                || !(target instanceof Mob) || !target.isAlive() || target.isRemoved()) return;

        var tool = event.getItemStack();
        var species = Mari.SPECIES.snapshot().byType().get(target.getType());
        if (species == null && target instanceof CoastalShellfish) return;
        var method = species == null ? CoastalSpecies.Harvest.NET : species.definition().harvest();
        if (!matches(method, tool)) return;
        Item raw = method == CoastalSpecies.Harvest.NET ? netIngredient(target.getType(), species) : species.raw();
        if (raw == Items.AIR) return;

        // The server runs interactions in order. Removal closes repeat and competing requests before any payout.
        target.discard();
        if (species != null) CoastalSpawning.markHarvested(level, target.blockPosition());
        player.getInventory().placeItemBackInInventory(new ItemStack(raw));
        if (method != CoastalSpecies.Harvest.HAND) {
            tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
        }
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    private static boolean matches(CoastalSpecies.Harvest method, ItemStack tool) {
        return switch (method) {
            case HAND -> tool.isEmpty();
            case NET -> tool.is(Mari.NET.get());
            case SHOVEL -> tool.is(ItemTags.SHOVELS) || tool.is(COMMON_SHOVELS)
                    || tool.canPerformAction(ItemAbilities.SHOVEL_DIG);
        };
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
