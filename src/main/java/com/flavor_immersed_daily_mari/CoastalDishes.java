package com.flavor_immersed_daily_mari;

import java.util.List;

final class CoastalDishes {
    private CoastalDishes() {}

    static final List<CoastalCuisine.Dish> MENU = List.of(
        new CoastalCuisine.Dish("steamed_garlic_oyster", 7, 0.60F, false),
        new CoastalCuisine.Dish("steamed_abalone", 8, 0.65F, false),
        new CoastalCuisine.Dish("steamed_sea_pineapple", 6, 0.60F, false),
        new CoastalCuisine.Dish("ginger_scallion_crab", 8, 0.65F, false),
        new CoastalCuisine.Dish("flash_fried_razor_clam", 7, 0.60F, false),
        new CoastalCuisine.Dish("typhoon_shelter_crab", 10, 0.65F, false),
        new CoastalCuisine.Dish("black_pepper_shrimp", 7, 0.60F, false),
        new CoastalCuisine.Dish("spicy_sea_cucumber", 8, 0.65F, false),
        new CoastalCuisine.Dish("grilled_garlic_scallop", 7, 0.60F, false),
        new CoastalCuisine.Dish("cheese_baked_lobster", 10, 0.70F, false),
        new CoastalCuisine.Dish("butter_grilled_prawn", 7, 0.60F, false),
        new CoastalCuisine.Dish("salt_grilled_prawn", 6, 0.60F, false),
        new CoastalCuisine.Dish("cheese_baked_oyster", 8, 0.65F, false),
        new CoastalCuisine.Dish("seafood_congee", 8, 0.65F, true),
        new CoastalCuisine.Dish("clam_tofu_soup", 7, 0.65F, true),
        new CoastalCuisine.Dish("seafood_mushroom_soup", 8, 0.65F, true),
        new CoastalCuisine.Dish("lobster_bisque", 9, 0.70F, true),
        new CoastalCuisine.Dish("abalone_chicken_stew", 10, 0.70F, true),
        new CoastalCuisine.Dish("buddha_jumps_over_wall", 12, 0.70F, true),
        new CoastalCuisine.Dish("seafood_miso_soup", 7, 0.65F, true),
        new CoastalCuisine.Dish("sea_urchin_sushi", 6, 0.60F, false),
        new CoastalCuisine.Dish("sea_urchin_rice", 8, 0.65F, true),
        new CoastalCuisine.Dish("sweet_shrimp_sushi", 6, 0.60F, false),
        new CoastalCuisine.Dish("abalone_sashimi", 6, 0.60F, false),
        new CoastalCuisine.Dish("sea_squirt_rice", 8, 0.65F, true),
        new CoastalCuisine.Dish("seafood_tempura", 7, 0.60F, false),
        new CoastalCuisine.Dish("seafood_pancake", 8, 0.65F, false),
        new CoastalCuisine.Dish("seafood_udon", 8, 0.65F, true),
        new CoastalCuisine.Dish("spanish_seafood_rice", 10, 0.65F, false),
        new CoastalCuisine.Dish("lobster_roll", 8, 0.65F, false),
        new CoastalCuisine.Dish("creamy_seafood_pasta", 8, 0.65F, false),
        new CoastalCuisine.Dish("clam_chowder", 9, 0.70F, true),
        new CoastalCuisine.Dish("crab_cakes", 8, 0.65F, false),
        new CoastalCuisine.Dish("lemon_butter_shrimp", 8, 0.65F, false),
        new CoastalCuisine.Dish("mussels_in_white_sauce", 8, 0.65F, false),
        new CoastalCuisine.Dish("seafood_pizza", 10, 0.65F, false)
    );

    static final List<String> INGREDIENTS = List.of(
        "coastal_cheese", "black_pepper_blend", "white_miso", "unbaked_seafood_pizza"
    );
}
