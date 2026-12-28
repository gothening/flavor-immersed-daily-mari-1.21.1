package com.flavor_immersed_daily_mari;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

final class MariSpawnEggs {
    static void register(DeferredRegister.Items items) {
        Mari.SHELLFISH.forEach(species -> egg(items, species.path(), species.type()));
        Mari.MOBILE.forEach(species -> egg(items, species.path(), species.type()));
    }
    private static void egg(DeferredRegister.Items items, String path, Supplier<? extends EntityType<? extends Mob>> entity) {
        // Own generated item models have no tint index. White tint is also an identity fallback.
        items.register(path + "_spawn_egg", () -> new DeferredSpawnEggItem(entity, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    }
}
