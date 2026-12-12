# 上游代码与资源复用清单

FIDA 路径以其源码根目录为基准。表中的原料均带有源码注册证据。鱼类一并收录为烹饪资源，不占 Registry 的 54 条赶海物种。

## 活动实体

| 实际实体 ID | 原料 ID | 实体类、移动和桶 | 模型、贴图、动画 | 原始生成 |
|---|---|---|---|---|
| `flavor_immersed_daily_argo:prawn` | `flavor_immersed_daily_argo:raw_prawn` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/prawn.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/Prawn.java` · AbstractFish（水生） · `flavor_immersed_daily_argo:prawn_bucket` | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/PrawnModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/prawn.png`；模型内关键帧 `prawn_go`, `prawn_no` | `fresh`，无专属群系限制；`fishing_handbook/prawn.json` |
| `flavor_immersed_daily_argo:swimming_crab` | `flavor_immersed_daily_argo:raw_swimming_crab` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/swimming_crab.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/SwimmingCrab.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · `flavor_immersed_daily_argo:swimming_crab_bucket` | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/SwimmingCrabModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/swimming_crab.png`；模型内关键帧 `swimming_crab` | `fresh`，无专属群系限制；`fishing_handbook/swimming_crab.json` |
| `flavor_immersed_daily_argo:mud_crab` | `flavor_immersed_daily_argo:raw_mud_crab` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/mud_crab.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/MudCrab.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · `flavor_immersed_daily_argo:mud_crab_bucket` | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/MudCrabModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/mud_crab.png`；模型内关键帧 `mud_crab_go` | `fresh`，无专属群系限制；`fishing_handbook/mud_crab.json` |
| `flavor_immersed_daily_argo:king_crab` | `flavor_immersed_daily_argo:raw_king_crab` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/king_crab.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/KingCrab.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · 鳕鱼桶 | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/KingCrabModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/king_crab.png`；模型内关键帧 `kingcrab_go`, `kingcrab_no` | `ocean`，无专属群系限制；`fishing_handbook/king_crab.json` |
| `flavor_immersed_daily_argo:brown_crab` | `flavor_immersed_daily_argo:raw_brown_crab` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/brown_crab.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/BrownCrab.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · 鳕鱼桶 | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/BrownCrabModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/brown_crab.png`；模型内关键帧 `brown_crab_go`, `brown_crab_no` | `ocean`，无专属群系限制；`fishing_handbook/brown_crab.json` |
| `flavor_immersed_daily_argo:lobster` | `flavor_immersed_daily_argo:raw_lobster` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/lobster.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/Lobster.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · 鳕鱼桶 | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/LobsterModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/lobster.png`；模型内关键帧 `lobster_swim`, `lobster_go`, `lobster_no` | `ocean`，无专属群系限制；`fishing_handbook/lobster.json` |
| `flavor_immersed_daily_argo:hairy_crab` | `flavor_immersed_daily_argo:raw_hairy_crab` · `src/main/resources/data/flavor_immersed_daily_argo/loot_table/entities/hairy_crab.json` | `src/main/java/com/flavor_immersed_daily_argo/entity/HairyCrab.java` · AmphibiousFish（水中游动，减少离水扑腾和窒息） · `flavor_immersed_daily_argo:hairy_crab_bucket` | `src/main/java/com/flavor_immersed_daily_argo/client/entity/model/HairyCrabModel.java`、`src/main/resources/assets/flavor_immersed_daily_argo/textures/entity/hairy_crab.png`；模型内关键帧 `hairy_crab_go`, `hairy_crab_no` | `fresh`，无专属群系限制；`fishing_handbook/hairy_crab.json` |

七例原始生成都走 FIDA 的 `herding/AnimalSpawning.java` 及配置开关，默认关闭，入场时也受 `herding/NaturalAnimalSpawnLimits.java` 约束。

## 原料、模型、配方

| 实际注册 ID | 中文语言值 | 物品注册证据 | 模型和贴图 | 使用它的配方文件 |
|---|---|---|---|---|
| `flavor_immersed_daily_argo:raw_abalone` | 生皱纹盘鲍 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:474` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_abalone.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_abalone.png | braised_abalone.json, river_silt_abalone.json, roast_abalone_from_campfire_cooking.json, roast_abalone_from_smelting.json, roast_abalone_from_smoking.json |
| `flavor_immersed_daily_argo:raw_akiami_shrimp` | 生毛虾 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:459` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_akiami_shrimp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_akiami_shrimp.png | dried_shrimp_from_campfire_cooking.json, dried_shrimp_from_smelting.json, dried_shrimp_from_smoking.json, river_silt_akiami_shrimp.json, shrimp_paste.json |
| `flavor_immersed_daily_argo:raw_bass` | 生加州鲈 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:303` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_bass.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_bass.png | roast_bass_from_campfire_cooking.json, roast_bass_from_smelting.json, roast_bass_from_smoking.json |
| `flavor_immersed_daily_argo:raw_bighead_carp` | 生花鲢 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:327` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_bighead_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_bighead_carp.png | roast_bighead_carp_from_campfire_cooking.json, roast_bighead_carp_from_smelting.json, roast_bighead_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_black_carp` | 生螺蛳青 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:321` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_black_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_black_carp.png | roast_black_carp_from_campfire_cooking.json, roast_black_carp_from_smelting.json, roast_black_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_black_fish` | 生乌鳢 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:288` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_black_fish.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_black_fish.png | roast_black_fish_from_campfire_cooking.json, roast_black_fish_from_smelting.json, roast_black_fish_from_smoking.json |
| `flavor_immersed_daily_argo:raw_brown_crab` | 生面包蟹 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:414` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_brown_crab.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/block/raw_brown_crab.png | cooked_brown_crab_meat_campfire.json, cooked_brown_crab_meat_furnace.json, cooked_brown_crab_meat_smoker.json, steamed_brown_crab_pot.json, steamed_brown_crab_pressurecooker.json, steamed_brown_crab_steambox.json |
| `flavor_immersed_daily_argo:raw_catfish` | 生八须鲶 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:312` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_catfish.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_catfish.png | roast_catfish_from_campfire_cooking.json, roast_catfish_from_smelting.json, roast_catfish_from_smoking.json |
| `flavor_immersed_daily_argo:raw_chinese_carp` | 生中华鲤鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:297` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_chinese_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_chinese_carp.png | roast_chinese_carp_from_campfire_cooking.json, roast_chinese_carp_from_smelting.json, roast_chinese_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_clam` | 生菲律宾花蛤 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:336` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_clam.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_clam.png | clam_chive_dough_drop_soup.json, river_silt_clam.json, roast_clam_from_campfire_cooking.json, roast_clam_from_smelting.json, roast_clam_from_smoking.json, stir_fried_clams.json |
| `flavor_immersed_daily_argo:raw_crayfish` | 生克氏原螯虾 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:359` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_crayfish.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_crayfish.png | river_silt_crayfish.json, roast_crayfish_from_campfire_cooking.json, roast_crayfish_from_smelting.json, roast_crayfish_from_smoking.json, spicy_crayfish.json |
| `flavor_immersed_daily_argo:raw_crucian_carp` | 生河鲫鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:294` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_crucian_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_crucian_carp.png | roast_crucian_carp_from_campfire_cooking.json, roast_crucian_carp_from_smelting.json, roast_crucian_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_goby` | 生虾虎鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:315` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_goby.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_goby.png | roast_goby_from_campfire_cooking.json, roast_goby_from_smelting.json, roast_goby_from_smoking.json |
| `flavor_immersed_daily_argo:raw_grass_carp` | 生草鲩 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:279` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_grass_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_grass_carp.png | roast_grass_carp_from_campfire_cooking.json, roast_grass_carp_from_smelting.json, roast_grass_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_grouper` | 生老虎斑 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:435` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_grouper.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_grouper.png | roast_grouper_from_campfire_cooking.json, roast_grouper_from_smelting.json, roast_grouper_from_smoking.json, steamed_grouper_pot.json, steamed_grouper_pressurecooker.json, steamed_grouper_steambox.json |
| `flavor_immersed_daily_argo:raw_hairy_crab` | 生中华绒螯蟹 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:330` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_hairy_crab.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_hairy_crab.png | roast_hairy_crab_from_campfire_cooking.json, roast_hairy_crab_from_smelting.json, roast_hairy_crab_from_smoking.json, steamed_hairy_crab_pot.json, steamed_hairy_crab_pressurecooker.json, steamed_hairy_crab_steambox.json |
| `flavor_immersed_daily_argo:raw_japanese_halfbeak` | 生马步鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:438` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_japanese_halfbeak.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_japanese_halfbeak.png | roast_japanese_halfbeak_from_campfire_cooking.json, roast_japanese_halfbeak_from_smelting.json, roast_japanese_halfbeak_from_smoking.json |
| `flavor_immersed_daily_argo:raw_jellyfish` | 生沙海蜇 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:456` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_jellyfish.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_jellyfish.png | river_silt_jellyfish.json, roast_jellyfish_from_campfire_cooking.json, roast_jellyfish_from_smelting.json, roast_jellyfish_from_smoking.json, vinegar_jellyfish_head.json |
| `flavor_immersed_daily_argo:raw_king_crab` | 生阿拉斯加帝王蟹 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:398` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_king_crab.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/block/raw_king_crab.png | cooked_king_crab_leg_campfire.json, cooked_king_crab_leg_furnace.json, cooked_king_crab_leg_smoker.json, steamed_king_crab_pot.json, steamed_king_crab_pressurecooker.json, steamed_king_crab_steambox.json |
| `flavor_immersed_daily_argo:raw_loach` | 生泥鳅 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:309` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_loach.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_loach.png | roast_loach_from_campfire_cooking.json, roast_loach_from_smelting.json, roast_loach_from_smoking.json |
| `flavor_immersed_daily_argo:raw_lobster` | 生美洲螯龙虾 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:406` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_lobster.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/block/raw_lobster.png | cooked_lobster_meat_campfire.json, cooked_lobster_meat_furnace.json, cooked_lobster_meat_smoker.json, steamed_lobster_pot.json, steamed_lobster_pressurecooker.json, steamed_lobster_steambox.json |
| `flavor_immersed_daily_argo:raw_mandarin_fish` | 生鳜鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:285` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_mandarin_fish.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_mandarin_fish.png | roast_mandarin_fish_from_campfire_cooking.json, roast_mandarin_fish_from_smelting.json, roast_mandarin_fish_from_smoking.json |
| `flavor_immersed_daily_argo:raw_mantis_shrimp` | 生口虾蛄 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:462` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_mantis_shrimp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_mantis_shrimp.png | river_silt_mantis_shrimp.json, roast_mantis_shrimp_from_campfire_cooking.json, roast_mantis_shrimp_from_smelting.json, roast_mantis_shrimp_from_smoking.json, salt_pepper_mantis_shrimp.json |
| `flavor_immersed_daily_argo:raw_mud_crab` | 生锯缘青蟹 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:350` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_mud_crab.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_mud_crab.png | roast_mud_crab_from_campfire_cooking.json, roast_mud_crab_from_smelting.json, roast_mud_crab_from_smoking.json, steamed_mud_crab_pot.json, steamed_mud_crab_pressurecooker.json, steamed_mud_crab_steambox.json |
| `flavor_immersed_daily_argo:raw_mud_shrimp` | 生土虾 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:471` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_mud_shrimp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_mud_shrimp.png | roast_mud_shrimp_from_campfire_cooking.json, roast_mud_shrimp_from_smelting.json, roast_mud_shrimp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_oyster` | 生乳山生蚝 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:468` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_oyster.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_oyster.png | oyster_sauce.json, river_silt_oyster.json, roast_oyster_from_campfire_cooking.json, roast_oyster_from_smelting.json, roast_oyster_from_smoking.json |
| `flavor_immersed_daily_argo:raw_pacific_saury` | 生日本秋刀鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:429` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_pacific_saury.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_pacific_saury.png | roast_pacific_saury_from_campfire_cooking.json, roast_pacific_saury_from_smelting.json, roast_pacific_saury_from_smoking.json |
| `flavor_immersed_daily_argo:raw_pleco` | 生多辐翼甲鲶 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:324` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_pleco.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_pleco.png | roast_pleco_from_campfire_cooking.json, roast_pleco_from_smelting.json, roast_pleco_from_smoking.json |
| `flavor_immersed_daily_argo:raw_prawn` | 生中国明对虾 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:333` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_prawn.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_prawn.png | boiled_prawn_pot.json, boiled_prawn_pressurecooker.json, boiled_prawn_steambox.json, shrimp_meat_from_campfire_cooking.json, shrimp_meat_from_smelting.json, shrimp_meat_from_smoking.json, typhoon_shelter_prawn.json |
| `flavor_immersed_daily_argo:raw_razor_clam` | 生竹蛏 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:441` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_razor_clam.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_razor_clam.png | razor_clam_scrambled_eggs.json, river_silt_razor_clam.json, roast_razor_clam_from_campfire_cooking.json, roast_razor_clam_from_smelting.json, roast_razor_clam_from_smoking.json |
| `flavor_immersed_daily_argo:raw_rectum` | 生长江鮰鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:291` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_rectum.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_rectum.png | roast_rectum_from_campfire_cooking.json, roast_rectum_from_smelting.json, roast_rectum_from_smoking.json |
| `flavor_immersed_daily_argo:raw_redfin` | 生翘嘴红鲌 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:318` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_redfin.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_redfin.png | roast_redfin_from_campfire_cooking.json, roast_redfin_from_smelting.json, roast_redfin_from_smoking.json |
| `flavor_immersed_daily_argo:raw_river_snail` | 生中华圆田螺 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:356` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_river_snail.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_river_snail.png | river_silt_river_snail.json, roast_river_snail_from_campfire_cooking.json, roast_river_snail_from_smelting.json, roast_river_snail_from_smoking.json, spicy_river_snail.json |
| `flavor_immersed_daily_argo:raw_sardine` | 生沙丁鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:432` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_sardine.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_sardine.png | roast_sardine_from_campfire_cooking.json, roast_sardine_from_smelting.json, roast_sardine_from_smoking.json |
| `flavor_immersed_daily_argo:raw_scallop` | 生威海扇贝 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:465` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_scallop.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_scallop.png | river_silt_scallop.json, roast_scallop_from_campfire_cooking.json, roast_scallop_from_smelting.json, roast_scallop_from_smoking.json |
| `flavor_immersed_daily_argo:raw_sea_cucumber` | 生仿刺参 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:444` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_sea_cucumber.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_sea_cucumber.png | river_silt_sea_cucumber.json, roast_sea_cucumber_from_campfire_cooking.json, roast_sea_cucumber_from_smelting.json, roast_sea_cucumber_from_smoking.json, scallion_sea_cucumber.json |
| `flavor_immersed_daily_argo:raw_sea_snail` | 生东风螺 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:453` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_sea_snail.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_sea_snail.png | oil_soaked_snail_slices.json, roast_sea_snail_from_campfire_cooking.json, roast_sea_snail_from_smelting.json, roast_sea_snail_from_smoking.json |
| `flavor_immersed_daily_argo:raw_sea_urchin` | 生马粪海胆 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:450` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_sea_urchin.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_sea_urchin.png | river_silt_sea_urchin.json, roast_sea_urchin_from_campfire_cooking.json, roast_sea_urchin_from_smelting.json, roast_sea_urchin_from_smoking.json, sea_urchin_luffa_soup.json, sea_urchin_steamed_egg.json |
| `flavor_immersed_daily_argo:raw_silver_carp` | 生白鲢 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:300` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_silver_carp.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_silver_carp.png | roast_silver_carp_from_campfire_cooking.json, roast_silver_carp_from_smelting.json, roast_silver_carp_from_smoking.json |
| `flavor_immersed_daily_argo:raw_silvery_pomfret` | 生银鲳 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:362` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_silvery_pomfret.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_silvery_pomfret.png | roast_silvery_pomfret_from_campfire_cooking.json, roast_silvery_pomfret_from_smelting.json, roast_silvery_pomfret_from_smoking.json |
| `flavor_immersed_daily_argo:raw_spoon_worm` | 生单环刺螠 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:447` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_spoon_worm.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_spoon_worm.png | river_silt_spoon_worm.json, roast_spoon_worm_from_campfire_cooking.json, roast_spoon_worm_from_smelting.json, roast_spoon_worm_from_smoking.json, spoon_worm_rice.json |
| `flavor_immersed_daily_argo:raw_squid` | 生鱿鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:617` | src/main/resources/assets/flavor_immersed_daily_argo/models/item/raw_squid.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_squid.png | 本次未找到直接引用 |
| `flavor_immersed_daily_argo:raw_squid_meat` | 生鱿鱼肉 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:620` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_squid_meat.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_squid_meat.png | cooked_squid_meat_campfire.json, cooked_squid_meat_furnace.json, cooked_squid_meat_smoker.json |
| `flavor_immersed_daily_argo:raw_squid_tentacle` | 生鱿鱼须 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:623` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_squid_tentacle.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_squid_tentacle.png | cooked_squid_tentacle_campfire.json, cooked_squid_tentacle_furnace.json, cooked_squid_tentacle_smoker.json |
| `flavor_immersed_daily_argo:raw_swimming_crab` | 生三疣梭子蟹 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:353` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_swimming_crab.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_swimming_crab.png | roast_swimming_crab_from_campfire_cooking.json, roast_swimming_crab_from_smelting.json, roast_swimming_crab_from_smoking.json, steamed_swimming_crab_pot.json, steamed_swimming_crab_pressurecooker.json, steamed_swimming_crab_steambox.json |
| `flavor_immersed_daily_argo:raw_tench` | 生丁鱥 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:282` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_tench.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_tench.png | roast_tench_from_campfire_cooking.json, roast_tench_from_smelting.json, roast_tench_from_smoking.json |
| `flavor_immersed_daily_argo:raw_tilapia` | 生非洲鲫鱼 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:306` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_tilapia.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_tilapia.png | roast_tilapia_from_campfire_cooking.json, roast_tilapia_from_smelting.json, roast_tilapia_from_smoking.json |
| `flavor_immersed_daily_argo:raw_turtle` | 生中华鳖 | `src/main/java/com/flavor_immersed_daily_argo/all/ModItems.java:339` | src/generated/resources/assets/flavor_immersed_daily_argo/models/item/raw_turtle.json, src/main/resources/assets/flavor_immersed_daily_argo/textures/item/raw_turtle.png | turtle_pigeon_soup.json |

## 配方及标签

| 配方文件 | 实际类型 | 涉及原料 |
|---|---|---|
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/boiled_prawn_pot.json` | `fidworkblock:cooking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/boiled_prawn_pressurecooker.json` | `fidworkblock:cooking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/boiled_prawn_steambox.json` | `fidworkblock:cooking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/braised_abalone.json` | `fidworkblock:cooking` | raw_abalone |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/clam_chive_dough_drop_soup.json` | `fidworkblock:cooking` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_brown_crab_meat_campfire.json` | `minecraft:campfire_cooking` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_brown_crab_meat_furnace.json` | `minecraft:smelting` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_brown_crab_meat_smoker.json` | `minecraft:smoking` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_king_crab_leg_campfire.json` | `minecraft:campfire_cooking` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_king_crab_leg_furnace.json` | `minecraft:smelting` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_king_crab_leg_smoker.json` | `minecraft:smoking` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_lobster_meat_campfire.json` | `minecraft:campfire_cooking` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_lobster_meat_furnace.json` | `minecraft:smelting` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_lobster_meat_smoker.json` | `minecraft:smoking` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_meat_campfire.json` | `minecraft:campfire_cooking` | raw_squid_meat |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_meat_furnace.json` | `minecraft:smelting` | raw_squid_meat |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_meat_smoker.json` | `minecraft:smoking` | raw_squid_meat |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_tentacle_campfire.json` | `minecraft:campfire_cooking` | raw_squid_tentacle |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_tentacle_furnace.json` | `minecraft:smelting` | raw_squid_tentacle |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/cooked_squid_tentacle_smoker.json` | `minecraft:smoking` | raw_squid_tentacle |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/dried_shrimp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_akiami_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/dried_shrimp_from_smelting.json` | `minecraft:smelting` | raw_akiami_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/dried_shrimp_from_smoking.json` | `minecraft:smoking` | raw_akiami_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/oil_soaked_snail_slices.json` | `fidworkblock:cooking` | raw_sea_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/oyster_sauce.json` | `fidworkblock:cooking` | raw_oyster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/razor_clam_scrambled_eggs.json` | `fidworkblock:cooking` | raw_razor_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_abalone.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_abalone |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_akiami_shrimp.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_akiami_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_clam.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_crayfish.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_crayfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_jellyfish.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_jellyfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_mantis_shrimp.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_mantis_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_oyster.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_oyster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_razor_clam.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_razor_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_river_snail.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_river_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_scallop.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_scallop |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_sea_cucumber.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_sea_cucumber |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_sea_urchin.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/river_silt_spoon_worm.json` | `flavor_immersed_daily_argo:river_silt_farming` | raw_spoon_worm |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_abalone_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_abalone |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_abalone_from_smelting.json` | `minecraft:smelting` | raw_abalone |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_abalone_from_smoking.json` | `minecraft:smoking` | raw_abalone |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bass_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_bass |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bass_from_smelting.json` | `minecraft:smelting` | raw_bass |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bass_from_smoking.json` | `minecraft:smoking` | raw_bass |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bighead_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_bighead_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bighead_carp_from_smelting.json` | `minecraft:smelting` | raw_bighead_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_bighead_carp_from_smoking.json` | `minecraft:smoking` | raw_bighead_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_black_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_carp_from_smelting.json` | `minecraft:smelting` | raw_black_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_carp_from_smoking.json` | `minecraft:smoking` | raw_black_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_fish_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_black_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_fish_from_smelting.json` | `minecraft:smelting` | raw_black_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_black_fish_from_smoking.json` | `minecraft:smoking` | raw_black_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_catfish_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_catfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_catfish_from_smelting.json` | `minecraft:smelting` | raw_catfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_catfish_from_smoking.json` | `minecraft:smoking` | raw_catfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_chinese_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_chinese_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_chinese_carp_from_smelting.json` | `minecraft:smelting` | raw_chinese_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_chinese_carp_from_smoking.json` | `minecraft:smoking` | raw_chinese_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_clam_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_clam_from_smelting.json` | `minecraft:smelting` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_clam_from_smoking.json` | `minecraft:smoking` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crayfish_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_crayfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crayfish_from_smelting.json` | `minecraft:smelting` | raw_crayfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crayfish_from_smoking.json` | `minecraft:smoking` | raw_crayfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crucian_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_crucian_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crucian_carp_from_smelting.json` | `minecraft:smelting` | raw_crucian_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_crucian_carp_from_smoking.json` | `minecraft:smoking` | raw_crucian_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_goby_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_goby |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_goby_from_smelting.json` | `minecraft:smelting` | raw_goby |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_goby_from_smoking.json` | `minecraft:smoking` | raw_goby |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grass_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_grass_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grass_carp_from_smelting.json` | `minecraft:smelting` | raw_grass_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grass_carp_from_smoking.json` | `minecraft:smoking` | raw_grass_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grouper_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grouper_from_smelting.json` | `minecraft:smelting` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_grouper_from_smoking.json` | `minecraft:smoking` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_hairy_crab_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_hairy_crab_from_smelting.json` | `minecraft:smelting` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_hairy_crab_from_smoking.json` | `minecraft:smoking` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_japanese_halfbeak_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_japanese_halfbeak |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_japanese_halfbeak_from_smelting.json` | `minecraft:smelting` | raw_japanese_halfbeak |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_japanese_halfbeak_from_smoking.json` | `minecraft:smoking` | raw_japanese_halfbeak |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_jellyfish_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_jellyfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_jellyfish_from_smelting.json` | `minecraft:smelting` | raw_jellyfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_jellyfish_from_smoking.json` | `minecraft:smoking` | raw_jellyfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_loach_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_loach |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_loach_from_smelting.json` | `minecraft:smelting` | raw_loach |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_loach_from_smoking.json` | `minecraft:smoking` | raw_loach |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mandarin_fish_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_mandarin_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mandarin_fish_from_smelting.json` | `minecraft:smelting` | raw_mandarin_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mandarin_fish_from_smoking.json` | `minecraft:smoking` | raw_mandarin_fish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mantis_shrimp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_mantis_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mantis_shrimp_from_smelting.json` | `minecraft:smelting` | raw_mantis_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mantis_shrimp_from_smoking.json` | `minecraft:smoking` | raw_mantis_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_crab_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_crab_from_smelting.json` | `minecraft:smelting` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_crab_from_smoking.json` | `minecraft:smoking` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_shrimp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_mud_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_shrimp_from_smelting.json` | `minecraft:smelting` | raw_mud_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_mud_shrimp_from_smoking.json` | `minecraft:smoking` | raw_mud_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_oyster_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_oyster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_oyster_from_smelting.json` | `minecraft:smelting` | raw_oyster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_oyster_from_smoking.json` | `minecraft:smoking` | raw_oyster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pacific_saury_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_pacific_saury |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pacific_saury_from_smelting.json` | `minecraft:smelting` | raw_pacific_saury |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pacific_saury_from_smoking.json` | `minecraft:smoking` | raw_pacific_saury |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pleco_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_pleco |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pleco_from_smelting.json` | `minecraft:smelting` | raw_pleco |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_pleco_from_smoking.json` | `minecraft:smoking` | raw_pleco |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_razor_clam_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_razor_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_razor_clam_from_smelting.json` | `minecraft:smelting` | raw_razor_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_razor_clam_from_smoking.json` | `minecraft:smoking` | raw_razor_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_rectum_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_rectum |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_rectum_from_smelting.json` | `minecraft:smelting` | raw_rectum |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_rectum_from_smoking.json` | `minecraft:smoking` | raw_rectum |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_redfin_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_redfin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_redfin_from_smelting.json` | `minecraft:smelting` | raw_redfin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_redfin_from_smoking.json` | `minecraft:smoking` | raw_redfin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_river_snail_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_river_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_river_snail_from_smelting.json` | `minecraft:smelting` | raw_river_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_river_snail_from_smoking.json` | `minecraft:smoking` | raw_river_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sardine_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_sardine |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sardine_from_smelting.json` | `minecraft:smelting` | raw_sardine |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sardine_from_smoking.json` | `minecraft:smoking` | raw_sardine |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_scallop_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_scallop |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_scallop_from_smelting.json` | `minecraft:smelting` | raw_scallop |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_scallop_from_smoking.json` | `minecraft:smoking` | raw_scallop |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_cucumber_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_sea_cucumber |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_cucumber_from_smelting.json` | `minecraft:smelting` | raw_sea_cucumber |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_cucumber_from_smoking.json` | `minecraft:smoking` | raw_sea_cucumber |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_snail_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_sea_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_snail_from_smelting.json` | `minecraft:smelting` | raw_sea_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_snail_from_smoking.json` | `minecraft:smoking` | raw_sea_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_urchin_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_urchin_from_smelting.json` | `minecraft:smelting` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_sea_urchin_from_smoking.json` | `minecraft:smoking` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silver_carp_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_silver_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silver_carp_from_smelting.json` | `minecraft:smelting` | raw_silver_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silver_carp_from_smoking.json` | `minecraft:smoking` | raw_silver_carp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silvery_pomfret_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_silvery_pomfret |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silvery_pomfret_from_smelting.json` | `minecraft:smelting` | raw_silvery_pomfret |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_silvery_pomfret_from_smoking.json` | `minecraft:smoking` | raw_silvery_pomfret |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_spoon_worm_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_spoon_worm |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_spoon_worm_from_smelting.json` | `minecraft:smelting` | raw_spoon_worm |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_spoon_worm_from_smoking.json` | `minecraft:smoking` | raw_spoon_worm |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_swimming_crab_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_swimming_crab_from_smelting.json` | `minecraft:smelting` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_swimming_crab_from_smoking.json` | `minecraft:smoking` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tench_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_tench |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tench_from_smelting.json` | `minecraft:smelting` | raw_tench |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tench_from_smoking.json` | `minecraft:smoking` | raw_tench |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tilapia_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_tilapia |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tilapia_from_smelting.json` | `minecraft:smelting` | raw_tilapia |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/roast_tilapia_from_smoking.json` | `minecraft:smoking` | raw_tilapia |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/salt_pepper_mantis_shrimp.json` | `fidworkblock:cooking` | raw_mantis_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/scallion_sea_cucumber.json` | `fidworkblock:cooking` | raw_sea_cucumber |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/sea_urchin_luffa_soup.json` | `fidworkblock:cooking` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/sea_urchin_steamed_egg.json` | `fidworkblock:cooking` | raw_sea_urchin |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/shrimp_meat_from_campfire_cooking.json` | `minecraft:campfire_cooking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/shrimp_meat_from_smelting.json` | `minecraft:smelting` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/shrimp_meat_from_smoking.json` | `minecraft:smoking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/shrimp_paste.json` | `fidworkblock:cooking` | raw_akiami_shrimp |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/spicy_crayfish.json` | `fidworkblock:cooking` | raw_crayfish |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/spicy_river_snail.json` | `fidworkblock:cooking` | raw_river_snail |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/spoon_worm_rice.json` | `fidworkblock:cooking` | raw_spoon_worm |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_brown_crab_pot.json` | `fidworkblock:cooking` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_brown_crab_pressurecooker.json` | `fidworkblock:cooking` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_brown_crab_steambox.json` | `fidworkblock:cooking` | raw_brown_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_grouper_pot.json` | `fidworkblock:cooking` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_grouper_pressurecooker.json` | `fidworkblock:cooking` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_grouper_steambox.json` | `fidworkblock:cooking` | raw_grouper |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_hairy_crab_pot.json` | `fidworkblock:cooking` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_hairy_crab_pressurecooker.json` | `fidworkblock:cooking` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_hairy_crab_steambox.json` | `fidworkblock:cooking` | raw_hairy_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_king_crab_pot.json` | `fidworkblock:cooking` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_king_crab_pressurecooker.json` | `fidworkblock:cooking` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_king_crab_steambox.json` | `fidworkblock:cooking` | raw_king_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_lobster_pot.json` | `fidworkblock:cooking` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_lobster_pressurecooker.json` | `fidworkblock:cooking` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_lobster_steambox.json` | `fidworkblock:cooking` | raw_lobster |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_mud_crab_pot.json` | `fidworkblock:cooking` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_mud_crab_pressurecooker.json` | `fidworkblock:cooking` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_mud_crab_steambox.json` | `fidworkblock:cooking` | raw_mud_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_swimming_crab_pot.json` | `fidworkblock:cooking` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_swimming_crab_pressurecooker.json` | `fidworkblock:cooking` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/steamed_swimming_crab_steambox.json` | `fidworkblock:cooking` | raw_swimming_crab |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/stir_fried_clams.json` | `fidworkblock:cooking` | raw_clam |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/turtle_pigeon_soup.json` | `fidworkblock:cooking` | raw_turtle |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/typhoon_shelter_prawn.json` | `fidworkblock:cooking` | raw_prawn |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/vinegar_jellyfish_head.json` | `fidworkblock:cooking` | raw_jellyfish |

物品标签实际命中下列文件。交易分类和料理配方分类用途需要按消费者核定。

- `src/main/resources/data/flavor_immersed_daily_argo/tags/item/economic_products.json` · raw_grass_carp, raw_tench, raw_mandarin_fish, raw_black_fish, raw_rectum, raw_crucian_carp, raw_chinese_carp, raw_silver_carp, raw_bass, raw_tilapia, raw_loach, raw_catfish, raw_goby, raw_redfin, raw_black_carp, raw_pleco, raw_bighead_carp, raw_hairy_crab, raw_prawn, raw_clam, raw_turtle, raw_mud_crab, raw_swimming_crab, raw_river_snail, raw_crayfish, raw_silvery_pomfret, raw_king_crab, raw_lobster, raw_brown_crab, raw_pacific_saury, raw_sardine, raw_grouper, raw_japanese_halfbeak, raw_razor_clam, raw_sea_cucumber, raw_spoon_worm, raw_sea_urchin, raw_sea_snail, raw_jellyfish, raw_akiami_shrimp, raw_mantis_shrimp, raw_scallop, raw_oyster, raw_mud_shrimp, raw_abalone, raw_squid, raw_squid_meat, raw_squid_tentacle。

## 复用边界

- 可在运行时引用 FIDA 已注册实体、食材与内部渲染结果，附属 jar 不携带上游美术二进制。
- 复用 FID 内置 fidworkblock 的烹饪配方类型和 wok。花蛤、捕捞网及生文蛤使用独立像素纹理。
