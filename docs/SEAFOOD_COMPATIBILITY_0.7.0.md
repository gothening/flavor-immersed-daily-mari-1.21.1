# 海鲜食材标签与料理兼容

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

配方养殖、明确命名的特殊物种料理及 FID 原版鱼类标签保持原有规则。贻贝、真海鞘、海螺和蚶的直接料理用途由 0.8.0 接入。
