# FID 菜品资产审计与变体候选

## 原模组资产审计

以本机 `flavor_immersed_daily-1.21.1-neoforge-2026.11.26.jar` 及其内嵌 `META-INF/jarjar/com.fidtest.fidworkblock-1.0.0.jar` 为基线。文件哈希、源码对应关系和资源目录均见 [逐项清单](FID_DISH_ASSET_INVENTORY.json)。

- 登记 1,141 个源码可定位且在发布 JAR 注册类中查到 ID 的物品。依照原模组创造栏的「食物佳肴」分区索引 473 种成品，包括菜肴、主食、点心与饮品。其中 472 种关联到成品配方 JSON。烤全羊登记了图标和渲染路径，查无成品配方 JSON。
- 食材可按「田间耕种」260 项、「畜牧产品」78 项、「食材杂项」249 项查阅，分区可能交叉并包含非食用物品。另有 360 个本体 ID 由成品配方的实际材料槽或本体标签成员反查确认。清单逐项列出证据。
- 审计 1,451 份配方 JSON，其中本体 1,035 份、内嵌厨具 416 份。内嵌厨具包含 398 份 `fidworkblock:cooking`。73 份只在安装 JAR 中找到，均已编入清单。四个候选所用配方与对应本地源码 JSON 等值，原型 PNG 与对应源码 PNG 字节一致。
- 清单内每种成品附注册位置、配方、模型和已解析的原始纹理路径。可落图的替换及其像素坐标见 `candidates`。其他成品保留实际筛选状态。
- 另查当前工程及已安装的 Argo、Mari 的配方和语言资源。四个候选在已扫描数据中均无同名或同设备材料匹配冲突，四个新配方彼此的材料组合也不同。Argo 和 Mari 只用于查重。

## 待确认的候选

像素坐标从原图左上角 `(0,0)` 开始。四张原图均为 `16×16`，拟改像素均为全不透明像素。表中的矩形是外接范围，清单给出了逐 RGBA 的坐标白名单。实施时仅改白名单内的食材像素，保留餐具、其他食材、构图和画布。

| 原型菜品 | 原型物品 ID | 新菜品名称 | 原食材 | 替换食材 | 替换食材 ID | 原配方路径 | 原贴图路径 | 像素修改方案 | 合理性说明 |
|---|---|---|---|---|---|---|---|---|---|
| 番茄炒蛋 | `flavor_immersed_daily:scrambledeggwithtomato` | 青椒炒蛋 | 切块西红柿 | 青椒圈 | `flavor_immersed_daily:dicedsweetpepper` | [`data/fidworkblock/recipe/wok/scrambledeggwithtomato.json`](../../Flavor-Immersed-Daily-1.21.1/fidworkblocks/src/main/resources/data/fidworkblock/recipe/wok/scrambledeggwithtomato.json) | [`assets/flavor_immersed_daily/textures/item/scrambledeggwithtomato.png`](../../Flavor-Immersed-Daily-1.21.1/src/main/resources/assets/flavor_immersed_daily/textures/item/scrambledeggwithtomato.png) | 将番茄红色像素改为青椒圈贴图上的两级绿色。12 像素，x=4–11，y=6–9。 | 青椒圈和蛋液可沿用炒锅快炒，蛋块形状保留。 [现实菜谱](https://hsadmin.fotile.com/h5happylife/menu/menudetail.html?id=9326) |
| 丝瓜炒蛋 | `flavor_immersed_daily:stewedeggswithloofah` | 西葫芦炒蛋 | 丝瓜段 | 西葫芦片 | `flavor_immersed_daily:dicedzucchini` | [`data/fidworkblock/recipe/pot/pot_stewedeggswithloofah.json`](../../Flavor-Immersed-Daily-1.21.1/fidworkblocks/src/main/resources/data/fidworkblock/recipe/pot/pot_stewedeggswithloofah.json) | [`assets/flavor_immersed_daily/textures/item/stewedeggswithloofah.png`](../../Flavor-Immersed-Daily-1.21.1/src/main/resources/assets/flavor_immersed_daily/textures/item/stewedeggswithloofah.png) | 用西葫芦片贴图的深皮、浅肉色替换丝瓜绿，保留蛋块。21 像素，x=4–11，y=6–10。 | 两种瓜都可切片配蛋。继承原模组的汤锅配方。 [现实菜谱](https://m.jiaonizuocai.com/h5/caipu/shareInfo?code=90858168) |
| 红枣银耳粥 | `flavor_immersed_daily:reddatesandtremellaporridge` | 冰糖梨银耳羹 | 红枣 | 梨 | `flavor_immersed_daily:pear` | [`data/fidworkblock/recipe/pot/pot_reddatesandtremellaporridge.json`](../../Flavor-Immersed-Daily-1.21.1/fidworkblocks/src/main/resources/data/fidworkblock/recipe/pot/pot_reddatesandtremellaporridge.json) | [`assets/flavor_immersed_daily/textures/item/reddatesandtremellaporridge.png`](../../Flavor-Immersed-Daily-1.21.1/src/main/resources/assets/flavor_immersed_daily/textures/item/reddatesandtremellaporridge.png) | 将左侧红枣簇转为熟梨的浅黄色，右侧银耳及汤色照原样保留。11 像素，x=3–7，y=6–8。 | 梨、银耳和冰糖可同煮成甜羹。新名称采用模组中已注册的梨。 [现实菜谱](https://hsadmin.fotile.com/h5happylife/menu/menudetail.html?id=1357) |
| 冰糖熟梨 | `flavor_immersed_daily:ripepearwithrocksugar` | 冰糖黄桃 | 梨 | 黄桃 | `flavor_immersed_daily:yellowpeach` | [`data/fidworkblock/recipe/pot/pot_ripepearwithrocksugar.json`](../../Flavor-Immersed-Daily-1.21.1/fidworkblocks/src/main/resources/data/fidworkblock/recipe/pot/pot_ripepearwithrocksugar.json) | [`assets/flavor_immersed_daily/textures/item/ripepearwithrocksugar.png`](../../Flavor-Immersed-Daily-1.21.1/src/main/resources/assets/flavor_immersed_daily/textures/item/ripepearwithrocksugar.png) | 仅将中央果肉的明暗像素改作黄桃金黄色，保留糖水、碗和匙。13 像素，x=5–10，y=5–8。 | 黄桃可直接与冰糖和水同煮，沿用原糖水果品的做法。 [现实菜谱](https://home.meishichina.com/recipe-409158.html) |

### 配方与注册核对

| 新菜品 | 拟用注册 ID | 允许修改的原配方字段 | 保留的设备和参数 |
|---|---|---|---|
| 青椒炒蛋 | `flavor_immersed_daily_mari:green_pepper_scrambled_eggs` | `/ingredients/1/item`、`/result/id` | `wok`，`cookingTime: 0`，2 个材料槽，产出 1 |
| 西葫芦炒蛋 | `flavor_immersed_daily_mari:zucchini_scrambled_eggs` | `/ingredients/0/item`、`/result/id` | `pot`，`cookingTime: 120`，`experience: 0.5`，2 个材料槽，产出 1 |
| 冰糖梨银耳羹 | `flavor_immersed_daily_mari:pear_and_tremella_sweet_soup` | `/ingredients/0/item`、`/result/id` | `pot`，`cookingTime: 120`，`experience: 0.5`，4 个材料槽，产出 1 |
| 冰糖黄桃 | `flavor_immersed_daily_mari:yellow_peach_in_rock_sugar_syrup` | `/ingredients/0/item`、`/result/id` | `pot`，`cookingTime: 120`，`experience: 0.5`，3 个材料槽，产出 1 |

红枣银耳粥另有一份高压锅配方，使用三个材料槽。冰糖梨银耳羹选用保留冰糖的汤锅配方。

青椒圈、西葫芦片来自本体砧板。梨和黄桃均在本体注册，黄桃有成熟桃采摘事件作为获取路径。 [物品注册](../../Flavor-Immersed-Daily-1.21.1/src/main/java/com/flavor_immersed_daily/all/ModItems.java#L1229) [黄桃采摘](../../Flavor-Immersed-Daily-1.21.1/src/main/java/com/flavor_immersed_daily/gameplay/FruitHarvestHandler.java#L144)

Mari 生成器目前拒绝零时长配方，而 FID 炒锅在翻炒收锅时按材料匹配原配方，原始番茄炒蛋明确配置 `cookingTime: 0`。青椒炒蛋的开发需要让生成器接受该已核实的炒锅参数。 [Mari 校验](../tools/content/rules.py#L130) [FID 炒锅匹配](../../Flavor-Immersed-Daily-1.21.1/fidworkblocks/src/main/java/com/fidtest/block/entity/WokBlockEntity.java#L181)

## 已筛除的候选

| 原型物品 ID | 候选名 | 放弃原因 |
|---|---|---|
| `flavor_immersed_daily:bakedwhitemushroomswithcream` | 奶油焗香菇 | 白菇像素和奶油高光共用浅色，无法可靠分离应编辑的菇块。 |
| `flavor_immersed_daily:stewedchickensoupwithmushrooms` | 杏鲍菇鸡汤 | 棕灰像素连在汤面阴影上，无法可靠区分全部白菇像素。 |
| `flavor_immersed_daily:colachickenwings` | 可乐鸡腿 | 鸡翅与鸡腿的特征形态不同，原肉块区域无法在保留轮廓的前提下清楚表现鸡腿。 |
| `flavor_immersed_daily:currystewedchicken` | 咖喱牛肉 | 咖喱酱、鸡肉和配料交叠，图标找不到能单独指认的鸡肉像素簇。 |
| `flavor_immersed_daily:stewedchickenlivers` | 卤猪肝 | 图标几乎完全是肝脏主体，区分肉种需要改动主体。 |
| `flavor_immersed_daily:pineapple_sweetand_sour_pork` | 菠萝咕噜鸡 | 原型可摆放，盘中猪肉、挂汁和菠萝像素交叠，无法为物品与摆放资源都划出可靠局部。 |
| `flavor_immersed_daily:saltedeggyolkfriedcauliflower` | 咸蛋黄炒西蓝花 | 原型可摆放，图标和方块阶段贴图中菜花与咸蛋黄裹层需要同时保留，未建立可独立核对的掩膜。 |
| `flavor_immersed_daily:friedlivertipwithspinach` | 菠菜炒鸡肝 | 原型可摆放，需同步证明独立方块阶段纹理中的肉类边界，现有像素证据不足。 |
| `flavor_immersed_daily:sliced_fishin_hot_chili_oil` | 水煮肉片 | 猪里脊、豆芽、油和红尖椒的汤锅配方已经产出原模组的水煮肉片。 |
| `flavor_immersed_daily:hotandsourricenoodles` | 红尖椒版酸辣粉 | 原模组已登记使用红尖椒的酸辣粉配方。 |
| `flavor_immersed_daily:friedcowpea` | 炒四季豆 | 本体已有以四季豆为主的干煸四季豆，本轮也未找到能明确区分豇豆段与四季豆段的局部贴图处理。 |
| `flavor_immersed_daily:scrambledeggswithfungusandcucumber` | 木耳西葫芦炒蛋 | 保留西葫芦炒蛋作为单一候选，避免同轮加入风格近似的西葫芦鸡蛋菜。 |

阶段一与阶段二仅产出清单和候选。候选确认后才加入配方、贴图、注册和构建产物，之后逐像素输出差异图、修改区域和改动计数。
