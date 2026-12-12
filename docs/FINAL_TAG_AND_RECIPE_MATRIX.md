# 最终食材标签与配方矩阵

基础细类来自 55 个实际运行时定义。通用海鲜包含这些细类，专项替代标签面向指定体型或类群。收藏标本保留独立物品 ID。

| 食材标签 | 实际物品 |
|---|---|
| `flavor_immersed_daily_mari:foods/raw_abalones` | `flavor_immersed_daily_mari:raw_variegated_abalone`，`flavor_immersed_daily_argo:raw_abalone` |
| `flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_mari:raw_arctic_surf_clam`，`flavor_immersed_daily_mari:raw_asiatic_hard_clam`，`flavor_immersed_daily_mari:raw_geoduck`，`flavor_immersed_daily_mari:raw_white_hard_clam`，`flavor_immersed_daily_argo:raw_clam` |
| `flavor_immersed_daily_mari:foods/raw_cockles` | `flavor_immersed_daily_mari:raw_blood_cockle` |
| `flavor_immersed_daily_mari:foods/raw_crabs` | `flavor_immersed_daily_mari:raw_blue_swimming_crab`，`flavor_immersed_daily_mari:raw_snow_crab`，`flavor_immersed_daily_argo:raw_brown_crab`，`flavor_immersed_daily_argo:raw_hairy_crab`，`flavor_immersed_daily_argo:raw_king_crab`，`flavor_immersed_daily_argo:raw_mud_crab`，`flavor_immersed_daily_argo:raw_swimming_crab` |
| `flavor_immersed_daily_mari:foods/raw_large_prawns` | `flavor_immersed_daily_mari:raw_giant_tiger_prawn`，`flavor_immersed_daily_mari:raw_kuruma_prawn`，`flavor_immersed_daily_mari:raw_whiteleg_shrimp`，`flavor_immersed_daily_argo:raw_prawn` |
| `flavor_immersed_daily_mari:foods/raw_lobsters` | `flavor_immersed_daily_mari:raw_japanese_spiny_lobster`，`flavor_immersed_daily_mari:raw_ornate_spiny_lobster`，`flavor_immersed_daily_mari:raw_slipper_lobster`，`flavor_immersed_daily_argo:raw_lobster` |
| `flavor_immersed_daily_mari:foods/raw_mantis_shrimps` | `flavor_immersed_daily_argo:raw_mantis_shrimp` |
| `flavor_immersed_daily_mari:foods/raw_mussels` | `flavor_immersed_daily_mari:raw_blue_mussel` |
| `flavor_immersed_daily_mari:foods/raw_oysters` | `flavor_immersed_daily_mari:raw_pacific_oyster`，`flavor_immersed_daily_argo:raw_oyster` |
| `flavor_immersed_daily_mari:foods/raw_razor_clams` | `flavor_immersed_daily_mari:raw_chinese_razor_clam`，`flavor_immersed_daily_argo:raw_razor_clam` |
| `flavor_immersed_daily_mari:foods/raw_scallops` | `flavor_immersed_daily_mari:raw_bay_scallop`，`flavor_immersed_daily_mari:raw_yesso_scallop`，`flavor_immersed_daily_argo:raw_scallop` |
| `flavor_immersed_daily_mari:foods/raw_sea_cucumbers` | `flavor_immersed_daily_argo:raw_sea_cucumber` |
| `flavor_immersed_daily_mari:foods/raw_sea_squirts` | `flavor_immersed_daily_mari:raw_sea_pineapple` |
| `flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_mari:raw_purple_sea_urchin`，`flavor_immersed_daily_mari:raw_red_sea_urchin`，`flavor_immersed_daily_argo:raw_sea_urchin` |
| `flavor_immersed_daily_mari:foods/raw_shrimps` | `flavor_immersed_daily_mari:raw_giant_tiger_prawn`，`flavor_immersed_daily_mari:raw_kuruma_prawn`，`flavor_immersed_daily_mari:raw_northern_shrimp`，`flavor_immersed_daily_mari:raw_whiteleg_shrimp`，`flavor_immersed_daily_argo:raw_prawn` |
| `flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_mari:raw_blue_swimming_crab`，`flavor_immersed_daily_argo:raw_swimming_crab` |
| `flavor_immersed_daily_mari:foods/raw_whelks` | `flavor_immersed_daily_mari:raw_sea_whelk` |

覆盖 41 个 FIDA 配方。范围从发布 JAR 内原配方核对，保留原 ID、设备、配料位置、输出、时长、容器和附加参数。

| 上游配方 ID | 原料输入 | 原有产物 |
|---|---|---|
| `flavor_immersed_daily_argo:boiled_prawn_pot` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:boiled_prawn_pressurecooker` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:boiled_prawn_steambox` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:braised_abalone` | `flavor_immersed_daily_argo:raw_abalone` → `#flavor_immersed_daily_mari:foods/raw_abalones` | `flavor_immersed_daily_argo:braised_abalone` ×1 |
| `flavor_immersed_daily_argo:clam_chive_dough_drop_soup` | `flavor_immersed_daily_argo:raw_clam` → `#flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_argo:clam_chive_dough_drop_soup` ×1 |
| `flavor_immersed_daily_argo:oyster_sauce` | `flavor_immersed_daily_argo:raw_oyster` → `#flavor_immersed_daily_mari:foods/raw_oysters` | `flavor_immersed_daily_argo:oyster_sauce` ×2 |
| `flavor_immersed_daily_argo:razor_clam_scrambled_eggs` | `flavor_immersed_daily_argo:raw_razor_clam` → `#flavor_immersed_daily_mari:foods/raw_razor_clams` | `flavor_immersed_daily_argo:razor_clam_scrambled_eggs` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_abalone` → `#flavor_immersed_daily_mari:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_smelting` | `flavor_immersed_daily_argo:raw_abalone` → `#flavor_immersed_daily_mari:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_smoking` | `flavor_immersed_daily_argo:raw_abalone` → `#flavor_immersed_daily_mari:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_clam` → `#flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_smelting` | `flavor_immersed_daily_argo:raw_clam` → `#flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_smoking` | `flavor_immersed_daily_argo:raw_clam` → `#flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_oyster` → `#flavor_immersed_daily_mari:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_smelting` | `flavor_immersed_daily_argo:raw_oyster` → `#flavor_immersed_daily_mari:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_smoking` | `flavor_immersed_daily_argo:raw_oyster` → `#flavor_immersed_daily_mari:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_razor_clam` → `#flavor_immersed_daily_mari:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_smelting` | `flavor_immersed_daily_argo:raw_razor_clam` → `#flavor_immersed_daily_mari:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_smoking` | `flavor_immersed_daily_argo:raw_razor_clam` → `#flavor_immersed_daily_mari:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_scallop` → `#flavor_immersed_daily_mari:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_smelting` | `flavor_immersed_daily_argo:raw_scallop` → `#flavor_immersed_daily_mari:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_smoking` | `flavor_immersed_daily_argo:raw_scallop` → `#flavor_immersed_daily_mari:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_smelting` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_smoking` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_smelting` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_smoking` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:sea_urchin_luffa_soup` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:sea_urchin_luffa_soup` ×1 |
| `flavor_immersed_daily_argo:sea_urchin_steamed_egg` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#flavor_immersed_daily_mari:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:sea_urchin_steamed_egg` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_smelting` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_smoking` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_pot` | `flavor_immersed_daily_argo:raw_lobster` → `#flavor_immersed_daily_mari:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_pressurecooker` | `flavor_immersed_daily_argo:raw_lobster` → `#flavor_immersed_daily_mari:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_steambox` | `flavor_immersed_daily_argo:raw_lobster` → `#flavor_immersed_daily_mari:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_pot` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_pressurecooker` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_steambox` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#flavor_immersed_daily_mari:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:stir_fried_clams` | `flavor_immersed_daily_argo:raw_clam` → `#flavor_immersed_daily_mari:foods/raw_clams` | `flavor_immersed_daily_argo:stir_fried_clams` ×1 |
| `flavor_immersed_daily_argo:typhoon_shelter_prawn` | `flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_large_prawns`，`flavor_immersed_daily_argo:raw_prawn` → `#flavor_immersed_daily_mari:foods/raw_large_prawns` | `flavor_immersed_daily_argo:typhoon_shelter_prawn` ×1 |

贻贝、真海鞘、海螺和蚶已有 0.8.0 的食谱用途。下表给出新料理的原料引用。

| 新料理 | 设备 | 材料与标签 |
|---|---|---|
| `flavor_immersed_daily_mari:steamed_garlic_oyster` | steambox | `#flavor_immersed_daily_mari:foods/raw_oysters`, `flavor_immersed_daily_argo:garlic_mince` |
| `flavor_immersed_daily_mari:steamed_abalone` | steambox | `#flavor_immersed_daily_mari:foods/raw_abalones`, `flavor_immersed_daily:ginger` |
| `flavor_immersed_daily_mari:steamed_sea_pineapple` | steambox | `#flavor_immersed_daily_mari:foods/raw_sea_squirts`, `flavor_immersed_daily:ginger` |
| `flavor_immersed_daily_mari:ginger_scallion_crab` | wok | `#flavor_immersed_daily_mari:foods/raw_crabs`, `flavor_immersed_daily:ginger`, `flavor_immersed_daily:scallion_2` |
| `flavor_immersed_daily_mari:flash_fried_razor_clam` | wok | `#flavor_immersed_daily_mari:foods/raw_razor_clams`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:greenpepper` |
| `flavor_immersed_daily_mari:typhoon_shelter_crab` | wok | `#flavor_immersed_daily_mari:foods/raw_crabs`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:drieddicedbread`, `flavor_immersed_daily:chillipowder` |
| `flavor_immersed_daily_mari:black_pepper_shrimp` | wok | `#flavor_immersed_daily_mari:foods/raw_shrimps`, `flavor_immersed_daily_mari:black_pepper_blend` |
| `flavor_immersed_daily_mari:spicy_sea_cucumber` | wok | `#flavor_immersed_daily_mari:foods/raw_sea_cucumbers`, `flavor_immersed_daily:chillipowder`, `flavor_immersed_daily:scallion_2`, `flavor_immersed_daily:soy` |
| `flavor_immersed_daily_mari:grilled_garlic_scallop` | pot | `#flavor_immersed_daily_mari:foods/raw_scallops`, `flavor_immersed_daily_argo:garlic_mince` |
| `flavor_immersed_daily_mari:cheese_baked_lobster` | pot | `#flavor_immersed_daily_mari:foods/raw_lobsters`, `flavor_immersed_daily_mari:coastal_cheese`, `flavor_immersed_daily:butter` |
| `flavor_immersed_daily_mari:butter_grilled_prawn` | wok | `#flavor_immersed_daily_mari:foods/raw_large_prawns`, `flavor_immersed_daily:butter` |
| `flavor_immersed_daily_mari:salt_grilled_prawn` | wok | `#flavor_immersed_daily_mari:foods/raw_large_prawns`, `flavor_immersed_daily:salt` |
| `flavor_immersed_daily_mari:cheese_baked_oyster` | pot | `#flavor_immersed_daily_mari:foods/raw_oysters`, `flavor_immersed_daily_mari:coastal_cheese`, `flavor_immersed_daily_argo:garlic_mince` |
| `flavor_immersed_daily_mari:seafood_congee` | pot | `flavor_immersed_daily:paddygrain`, `#flavor_immersed_daily_mari:foods/raw_shrimps`, `#flavor_immersed_daily_mari:foods/raw_clams`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:clam_tofu_soup` | pot | `#flavor_immersed_daily_mari:foods/raw_clams`, `flavor_immersed_daily:toufu`, `flavor_immersed_daily:tidywater`, `flavor_immersed_daily:ginger` |
| `flavor_immersed_daily_mari:seafood_mushroom_soup` | pot | `#flavor_immersed_daily_mari:foods/raw_whelks`, `flavor_immersed_daily:fragrantmushroom`, `flavor_immersed_daily:tidywater`, `flavor_immersed_daily:scallion_2` |
| `flavor_immersed_daily_mari:lobster_bisque` | pot | `#flavor_immersed_daily_mari:foods/raw_lobsters`, `flavor_immersed_daily:cream`, `flavor_immersed_daily:tomato`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:abalone_chicken_stew` | pot | `#flavor_immersed_daily_mari:foods/raw_abalones`, `minecraft:chicken`, `flavor_immersed_daily:ginger`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:buddha_jumps_over_wall` | pot | `#flavor_immersed_daily_mari:foods/raw_abalones`, `#flavor_immersed_daily_mari:foods/raw_sea_cucumbers`, `#flavor_immersed_daily_mari:foods/raw_scallops`, `minecraft:chicken`, `flavor_immersed_daily:fragrantmushroom`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:seafood_miso_soup` | pot | `#flavor_immersed_daily_mari:foods/raw_cockles`, `flavor_immersed_daily_mari:white_miso`, `flavor_immersed_daily:toufu`, `minecraft:dried_kelp`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:sea_urchin_sushi` | crafting | `#flavor_immersed_daily_mari:foods/raw_sea_urchins`, `flavor_immersed_daily:rice`, `minecraft:dried_kelp` |
| `flavor_immersed_daily_mari:sea_urchin_rice` | crafting | `#flavor_immersed_daily_mari:foods/raw_sea_urchins`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:soy`, `minecraft:bowl` |
| `flavor_immersed_daily_mari:sweet_shrimp_sushi` | crafting | `flavor_immersed_daily_mari:raw_northern_shrimp`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:vinegar` |
| `flavor_immersed_daily_mari:abalone_sashimi` | crafting | `#flavor_immersed_daily_mari:foods/raw_abalones`, `flavor_immersed_daily:soy`, `flavor_immersed_daily:ginger` |
| `flavor_immersed_daily_mari:sea_squirt_rice` | crafting | `#flavor_immersed_daily_mari:foods/raw_sea_squirts`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:sesameoil`, `minecraft:bowl` |
| `flavor_immersed_daily_mari:seafood_tempura` | wok | `#flavor_immersed_daily_mari:foods/raw_seafood`, `flavor_immersed_daily:wheatflour` |
| `flavor_immersed_daily_mari:seafood_pancake` | wok | `#flavor_immersed_daily_mari:foods/raw_seafood`, `flavor_immersed_daily:flourpaste` |
| `flavor_immersed_daily_mari:seafood_udon` | pot | `#flavor_immersed_daily_mari:foods/raw_shrimps`, `flavor_immersed_daily:rawcoarsenoodles`, `flavor_immersed_daily:soy`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:spanish_seafood_rice` | wok | `#flavor_immersed_daily_mari:foods/raw_shrimps`, `#flavor_immersed_daily_mari:foods/raw_mussels`, `flavor_immersed_daily:paddygrain`, `flavor_immersed_daily:tomato` |
| `flavor_immersed_daily_mari:lobster_roll` | pot | `#flavor_immersed_daily_mari:foods/raw_lobsters`, `minecraft:bread`, `flavor_immersed_daily:butter` |
| `flavor_immersed_daily_mari:creamy_seafood_pasta` | pot | `#flavor_immersed_daily_mari:foods/raw_seafood`, `flavor_immersed_daily:rawnoodles`, `flavor_immersed_daily:cream`, `flavor_immersed_daily_argo:garlic_mince` |
| `flavor_immersed_daily_mari:clam_chowder` | pot | `#flavor_immersed_daily_mari:foods/raw_clams`, `flavor_immersed_daily:cream`, `minecraft:potato`, `flavor_immersed_daily:celery`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:crab_cakes` | wok | `#flavor_immersed_daily_mari:foods/raw_crabs`, `flavor_immersed_daily:drieddicedbread` |
| `flavor_immersed_daily_mari:lemon_butter_shrimp` | wok | `#flavor_immersed_daily_mari:foods/raw_shrimps`, `flavor_immersed_daily:butter`, `flavor_immersed_daily:lemon` |
| `flavor_immersed_daily_mari:mussels_in_white_sauce` | pot | `#flavor_immersed_daily_mari:foods/raw_mussels`, `flavor_immersed_daily:cream`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:tidywater` |
| `flavor_immersed_daily_mari:seafood_pizza` | dryer | `flavor_immersed_daily_mari:unbaked_seafood_pizza` |
