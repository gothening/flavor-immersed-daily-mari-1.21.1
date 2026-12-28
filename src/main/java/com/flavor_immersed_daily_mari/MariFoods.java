package com.flavor_immersed_daily_mari;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Food components are authoritative; no eating-event or tooltip-only toxicity. */
final class MariFoods {
    static FoodProperties food(String id, int nutrition, float saturation, boolean bowl) {
        var builder = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
        if (bowl) builder.usingConvertsTo(Items.BOWL);
        var profile = GeneratedContent.FOOD.get(id);
        if (profile != null && profile.toxic()) toxic(builder);
        return builder.build();
    }

    static FoodProperties.Builder toxic(FoodProperties.Builder builder) {
        for (var effect : java.util.List.of(MobEffects.POISON, MobEffects.CONFUSION, MobEffects.BLINDNESS))
            builder.effect(() -> new MobEffectInstance(effect, 300, 1), 1.0F);
        return builder;
    }

    static Item.Properties material(String id) {
        var properties = new Item.Properties(); var profile = GeneratedContent.FOOD.get(id);
        if (profile != null && profile.edible()) properties.food(food(id, profile.nutrition(), profile.saturation(), profile.bowl()));
        return properties;
    }
}
