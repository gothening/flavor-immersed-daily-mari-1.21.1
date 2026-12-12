# 最终食材标签与配方矩阵

基础细类来自 55 个实际运行时定义。通用海鲜包含这些细类，专项替代标签面向指定体型或类群。收藏标本保留独立物品 ID。

| 食材标签 | 实际物品 |
|---|---|
| `fid_coastal_life:foods/raw_abalones` | `fid_coastal_life:raw_variegated_abalone`，`flavor_immersed_daily_argo:raw_abalone` |
| `fid_coastal_life:foods/raw_clams` | `fid_coastal_life:raw_arctic_surf_clam`，`fid_coastal_life:raw_asiatic_hard_clam`，`fid_coastal_life:raw_geoduck`，`fid_coastal_life:raw_white_hard_clam`，`flavor_immersed_daily_argo:raw_clam` |
| `fid_coastal_life:foods/raw_cockles` | `fid_coastal_life:raw_blood_cockle` |
| `fid_coastal_life:foods/raw_crabs` | `fid_coastal_life:raw_blue_swimming_crab`，`fid_coastal_life:raw_snow_crab`，`flavor_immersed_daily_argo:raw_brown_crab`，`flavor_immersed_daily_argo:raw_hairy_crab`，`flavor_immersed_daily_argo:raw_king_crab`，`flavor_immersed_daily_argo:raw_mud_crab`，`flavor_immersed_daily_argo:raw_swimming_crab` |
| `fid_coastal_life:foods/raw_large_prawns` | `fid_coastal_life:raw_giant_tiger_prawn`，`fid_coastal_life:raw_kuruma_prawn`，`fid_coastal_life:raw_whiteleg_shrimp`，`flavor_immersed_daily_argo:raw_prawn` |
| `fid_coastal_life:foods/raw_lobsters` | `fid_coastal_life:raw_japanese_spiny_lobster`，`fid_coastal_life:raw_ornate_spiny_lobster`，`fid_coastal_life:raw_slipper_lobster`，`flavor_immersed_daily_argo:raw_lobster` |
| `fid_coastal_life:foods/raw_mantis_shrimps` | `flavor_immersed_daily_argo:raw_mantis_shrimp` |
| `fid_coastal_life:foods/raw_mussels` | `fid_coastal_life:raw_blue_mussel` |
| `fid_coastal_life:foods/raw_oysters` | `fid_coastal_life:raw_pacific_oyster`，`flavor_immersed_daily_argo:raw_oyster` |
| `fid_coastal_life:foods/raw_razor_clams` | `fid_coastal_life:raw_chinese_razor_clam`，`flavor_immersed_daily_argo:raw_razor_clam` |
| `fid_coastal_life:foods/raw_scallops` | `fid_coastal_life:raw_bay_scallop`，`fid_coastal_life:raw_yesso_scallop`，`flavor_immersed_daily_argo:raw_scallop` |
| `fid_coastal_life:foods/raw_sea_cucumbers` | `flavor_immersed_daily_argo:raw_sea_cucumber` |
| `fid_coastal_life:foods/raw_sea_squirts` | `fid_coastal_life:raw_sea_pineapple` |
| `fid_coastal_life:foods/raw_sea_urchins` | `fid_coastal_life:raw_purple_sea_urchin`，`fid_coastal_life:raw_red_sea_urchin`，`flavor_immersed_daily_argo:raw_sea_urchin` |
| `fid_coastal_life:foods/raw_shrimps` | `fid_coastal_life:raw_giant_tiger_prawn`，`fid_coastal_life:raw_kuruma_prawn`，`fid_coastal_life:raw_northern_shrimp`，`fid_coastal_life:raw_whiteleg_shrimp`，`flavor_immersed_daily_argo:raw_prawn` |
| `fid_coastal_life:foods/raw_swimming_crabs` | `fid_coastal_life:raw_blue_swimming_crab`，`flavor_immersed_daily_argo:raw_swimming_crab` |
| `fid_coastal_life:foods/raw_whelks` | `fid_coastal_life:raw_sea_whelk` |

覆盖 41 个 FIDA 配方。范围从发布 JAR 内原配方核对，保留原 ID、设备、配料位置、输出、时长、容器和附加参数。

| 上游配方 ID | 原料输入 | 原有产物 |
|---|---|---|
| `flavor_immersed_daily_argo:boiled_prawn_pot` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:boiled_prawn_pressurecooker` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:boiled_prawn_steambox` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_large_prawns` | `flavor_immersed_daily_argo:boiled_prawn` ×1 |
| `flavor_immersed_daily_argo:braised_abalone` | `flavor_immersed_daily_argo:raw_abalone` → `#fid_coastal_life:foods/raw_abalones` | `flavor_immersed_daily_argo:braised_abalone` ×1 |
| `flavor_immersed_daily_argo:clam_chive_dough_drop_soup` | `flavor_immersed_daily_argo:raw_clam` → `#fid_coastal_life:foods/raw_clams` | `flavor_immersed_daily_argo:clam_chive_dough_drop_soup` ×1 |
| `flavor_immersed_daily_argo:oyster_sauce` | `flavor_immersed_daily_argo:raw_oyster` → `#fid_coastal_life:foods/raw_oysters` | `flavor_immersed_daily_argo:oyster_sauce` ×2 |
| `flavor_immersed_daily_argo:razor_clam_scrambled_eggs` | `flavor_immersed_daily_argo:raw_razor_clam` → `#fid_coastal_life:foods/raw_razor_clams` | `flavor_immersed_daily_argo:razor_clam_scrambled_eggs` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_abalone` → `#fid_coastal_life:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_smelting` | `flavor_immersed_daily_argo:raw_abalone` → `#fid_coastal_life:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_abalone_from_smoking` | `flavor_immersed_daily_argo:raw_abalone` → `#fid_coastal_life:foods/raw_abalones` | `flavor_immersed_daily_argo:roast_abalone` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_clam` → `#fid_coastal_life:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_smelting` | `flavor_immersed_daily_argo:raw_clam` → `#fid_coastal_life:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_clam_from_smoking` | `flavor_immersed_daily_argo:raw_clam` → `#fid_coastal_life:foods/raw_clams` | `flavor_immersed_daily_argo:roast_clam` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_oyster` → `#fid_coastal_life:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_smelting` | `flavor_immersed_daily_argo:raw_oyster` → `#fid_coastal_life:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_oyster_from_smoking` | `flavor_immersed_daily_argo:raw_oyster` → `#fid_coastal_life:foods/raw_oysters` | `flavor_immersed_daily_argo:roast_oyster` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_razor_clam` → `#fid_coastal_life:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_smelting` | `flavor_immersed_daily_argo:raw_razor_clam` → `#fid_coastal_life:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_razor_clam_from_smoking` | `flavor_immersed_daily_argo:raw_razor_clam` → `#fid_coastal_life:foods/raw_razor_clams` | `flavor_immersed_daily_argo:roast_razor_clam` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_scallop` → `#fid_coastal_life:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_smelting` | `flavor_immersed_daily_argo:raw_scallop` → `#fid_coastal_life:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_scallop_from_smoking` | `flavor_immersed_daily_argo:raw_scallop` → `#fid_coastal_life:foods/raw_scallops` | `flavor_immersed_daily_argo:roast_scallop` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#fid_coastal_life:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_smelting` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#fid_coastal_life:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_sea_urchin_from_smoking` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#fid_coastal_life:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:roast_sea_urchin` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_smelting` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:roast_swimming_crab_from_smoking` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:roast_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:sea_urchin_luffa_soup` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#fid_coastal_life:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:sea_urchin_luffa_soup` ×1 |
| `flavor_immersed_daily_argo:sea_urchin_steamed_egg` | `flavor_immersed_daily_argo:raw_sea_urchin` → `#fid_coastal_life:foods/raw_sea_urchins` | `flavor_immersed_daily_argo:sea_urchin_steamed_egg` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_campfire_cooking` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_smelting` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:shrimp_meat_from_smoking` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_shrimps` | `flavor_immersed_daily_argo:shrimp_meat` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_pot` | `flavor_immersed_daily_argo:raw_lobster` → `#fid_coastal_life:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_pressurecooker` | `flavor_immersed_daily_argo:raw_lobster` → `#fid_coastal_life:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_lobster_steambox` | `flavor_immersed_daily_argo:raw_lobster` → `#fid_coastal_life:foods/raw_lobsters` | `flavor_immersed_daily_argo:steamed_lobster` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_pot` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_pressurecooker` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:steamed_swimming_crab_steambox` | `flavor_immersed_daily_argo:raw_swimming_crab` → `#fid_coastal_life:foods/raw_swimming_crabs` | `flavor_immersed_daily_argo:steamed_swimming_crab` ×1 |
| `flavor_immersed_daily_argo:stir_fried_clams` | `flavor_immersed_daily_argo:raw_clam` → `#fid_coastal_life:foods/raw_clams` | `flavor_immersed_daily_argo:stir_fried_clams` ×1 |
| `flavor_immersed_daily_argo:typhoon_shelter_prawn` | `flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_large_prawns`，`flavor_immersed_daily_argo:raw_prawn` → `#fid_coastal_life:foods/raw_large_prawns` | `flavor_immersed_daily_argo:typhoon_shelter_prawn` ×1 |

贻贝、真海鞘、海螺和蚶已有 0.8.0 的食谱用途。下表给出新料理的原料引用。

| 新料理 | 设备 | 材料与标签 |
|---|---|---|
| `fid_coastal_life:steamed_garlic_oyster` | steambox | `#fid_coastal_life:foods/raw_oysters`, `flavor_immersed_daily_argo:garlic_mince` |
| `fid_coastal_life:steamed_abalone` | steambox | `#fid_coastal_life:foods/raw_abalones`, `flavor_immersed_daily:ginger` |
| `fid_coastal_life:steamed_sea_pineapple` | steambox | `#fid_coastal_life:foods/raw_sea_squirts`, `flavor_immersed_daily:ginger` |
| `fid_coastal_life:ginger_scallion_crab` | wok | `#fid_coastal_life:foods/raw_crabs`, `flavor_immersed_daily:ginger`, `flavor_immersed_daily:scallion_2` |
| `fid_coastal_life:flash_fried_razor_clam` | wok | `#fid_coastal_life:foods/raw_razor_clams`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:greenpepper` |
| `fid_coastal_life:typhoon_shelter_crab` | wok | `#fid_coastal_life:foods/raw_crabs`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:drieddicedbread`, `flavor_immersed_daily:chillipowder` |
| `fid_coastal_life:black_pepper_shrimp` | wok | `#fid_coastal_life:foods/raw_shrimps`, `fid_coastal_life:black_pepper_blend` |
| `fid_coastal_life:spicy_sea_cucumber` | wok | `#fid_coastal_life:foods/raw_sea_cucumbers`, `flavor_immersed_daily:chillipowder`, `flavor_immersed_daily:scallion_2`, `flavor_immersed_daily:soy` |
| `fid_coastal_life:grilled_garlic_scallop` | pot | `#fid_coastal_life:foods/raw_scallops`, `flavor_immersed_daily_argo:garlic_mince` |
| `fid_coastal_life:cheese_baked_lobster` | pot | `#fid_coastal_life:foods/raw_lobsters`, `fid_coastal_life:coastal_cheese`, `flavor_immersed_daily:butter` |
| `fid_coastal_life:butter_grilled_prawn` | wok | `#fid_coastal_life:foods/raw_large_prawns`, `flavor_immersed_daily:butter` |
| `fid_coastal_life:salt_grilled_prawn` | wok | `#fid_coastal_life:foods/raw_large_prawns`, `flavor_immersed_daily:salt` |
| `fid_coastal_life:cheese_baked_oyster` | pot | `#fid_coastal_life:foods/raw_oysters`, `fid_coastal_life:coastal_cheese`, `flavor_immersed_daily_argo:garlic_mince` |
| `fid_coastal_life:seafood_congee` | pot | `flavor_immersed_daily:paddygrain`, `#fid_coastal_life:foods/raw_shrimps`, `#fid_coastal_life:foods/raw_clams`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:clam_tofu_soup` | pot | `#fid_coastal_life:foods/raw_clams`, `flavor_immersed_daily:toufu`, `flavor_immersed_daily:tidywater`, `flavor_immersed_daily:ginger` |
| `fid_coastal_life:seafood_mushroom_soup` | pot | `#fid_coastal_life:foods/raw_whelks`, `flavor_immersed_daily:fragrantmushroom`, `flavor_immersed_daily:tidywater`, `flavor_immersed_daily:scallion_2` |
| `fid_coastal_life:lobster_bisque` | pot | `#fid_coastal_life:foods/raw_lobsters`, `flavor_immersed_daily:cream`, `flavor_immersed_daily:tomato`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:abalone_chicken_stew` | pot | `#fid_coastal_life:foods/raw_abalones`, `minecraft:chicken`, `flavor_immersed_daily:ginger`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:buddha_jumps_over_wall` | pot | `#fid_coastal_life:foods/raw_abalones`, `#fid_coastal_life:foods/raw_sea_cucumbers`, `#fid_coastal_life:foods/raw_scallops`, `minecraft:chicken`, `flavor_immersed_daily:fragrantmushroom`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:seafood_miso_soup` | pot | `#fid_coastal_life:foods/raw_cockles`, `fid_coastal_life:white_miso`, `flavor_immersed_daily:toufu`, `minecraft:dried_kelp`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:sea_urchin_sushi` | crafting | `#fid_coastal_life:foods/raw_sea_urchins`, `flavor_immersed_daily:rice`, `minecraft:dried_kelp` |
| `fid_coastal_life:sea_urchin_rice` | crafting | `#fid_coastal_life:foods/raw_sea_urchins`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:soy`, `minecraft:bowl` |
| `fid_coastal_life:sweet_shrimp_sushi` | crafting | `fid_coastal_life:raw_northern_shrimp`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:vinegar` |
| `fid_coastal_life:abalone_sashimi` | crafting | `#fid_coastal_life:foods/raw_abalones`, `flavor_immersed_daily:soy`, `flavor_immersed_daily:ginger` |
| `fid_coastal_life:sea_squirt_rice` | crafting | `#fid_coastal_life:foods/raw_sea_squirts`, `flavor_immersed_daily:rice`, `flavor_immersed_daily:sesameoil`, `minecraft:bowl` |
| `fid_coastal_life:seafood_tempura` | wok | `#fid_coastal_life:foods/raw_seafood`, `flavor_immersed_daily:wheatflour` |
| `fid_coastal_life:seafood_pancake` | wok | `#fid_coastal_life:foods/raw_seafood`, `flavor_immersed_daily:flourpaste` |
| `fid_coastal_life:seafood_udon` | pot | `#fid_coastal_life:foods/raw_shrimps`, `flavor_immersed_daily:rawcoarsenoodles`, `flavor_immersed_daily:soy`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:spanish_seafood_rice` | wok | `#fid_coastal_life:foods/raw_shrimps`, `#fid_coastal_life:foods/raw_mussels`, `flavor_immersed_daily:paddygrain`, `flavor_immersed_daily:tomato` |
| `fid_coastal_life:lobster_roll` | pot | `#fid_coastal_life:foods/raw_lobsters`, `minecraft:bread`, `flavor_immersed_daily:butter` |
| `fid_coastal_life:creamy_seafood_pasta` | pot | `#fid_coastal_life:foods/raw_seafood`, `flavor_immersed_daily:rawnoodles`, `flavor_immersed_daily:cream`, `flavor_immersed_daily_argo:garlic_mince` |
| `fid_coastal_life:clam_chowder` | pot | `#fid_coastal_life:foods/raw_clams`, `flavor_immersed_daily:cream`, `minecraft:potato`, `flavor_immersed_daily:celery`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:crab_cakes` | wok | `#fid_coastal_life:foods/raw_crabs`, `flavor_immersed_daily:drieddicedbread` |
| `fid_coastal_life:lemon_butter_shrimp` | wok | `#fid_coastal_life:foods/raw_shrimps`, `flavor_immersed_daily:butter`, `flavor_immersed_daily:lemon` |
| `fid_coastal_life:mussels_in_white_sauce` | pot | `#fid_coastal_life:foods/raw_mussels`, `flavor_immersed_daily:cream`, `flavor_immersed_daily_argo:garlic_mince`, `flavor_immersed_daily:tidywater` |
| `fid_coastal_life:seafood_pizza` | dryer | `fid_coastal_life:unbaked_seafood_pizza` |
