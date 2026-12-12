package com.flavor_immersed_daily_mari;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

final class CoastalCuisine {
    static final List<Supplier<Item>> FOODS = new ArrayList<>();
    static final List<Supplier<Item>> INGREDIENTS = new ArrayList<>();

    private CoastalCuisine() {}

    static void register(DeferredRegister.Items items) {
        for (var dish : CoastalDishes.MENU) {
            var portion = new FoodProperties.Builder().nutrition(dish.nutrition())
                    .saturationModifier(dish.saturation());
            var properties = new Item.Properties();
            if (dish.bowl()) {
                portion.usingConvertsTo(Items.BOWL);
                properties.stacksTo(16);
            }
            FOODS.add(items.registerSimpleItem(dish.id(), properties.food(portion.build())));
        }
        for (String path : CoastalDishes.INGREDIENTS) INGREDIENTS.add(items.registerSimpleItem(path));
    }

    record Dish(String id, int nutrition, float saturation, boolean bowl) {}
}
