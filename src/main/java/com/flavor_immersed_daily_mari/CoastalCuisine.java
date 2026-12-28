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
        for (var dish : java.util.stream.Stream.concat(CoastalDishes.MENU.stream(), GeneratedContent.DISHES.stream()).toList()) {
            var properties = new Item.Properties();
            if (dish.bowl()) {
                properties.stacksTo(16);
            }
            FOODS.add(items.register(dish.id(), () -> MariDisplays.item(dish.id(), properties.food(MariFoods.food(dish.id(), dish.nutrition(), dish.saturation(), dish.bowl())))));
        }
        for (String path : CoastalDishes.INGREDIENTS) INGREDIENTS.add(items.registerSimpleItem(path, MariFoods.material(path)));
    }

    record Dish(String id, int nutrition, float saturation, boolean bowl) {}
}
