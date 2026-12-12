# FID 与 FIDA 源码审计

## 工程与授权

| 项目 | 注册命名空间 | 本地源码构建 | 验证用发布 jar |
|---|---|---|---|
| Flavor Immersed Daily | `flavor_immersed_daily` | `1.21.1-neoforge-<日期>`，NeoForge 21.1.219 | `1.21.1-neoforge-2026.11.26` |
| Flavor Immersed Daily Argo | `flavor_immersed_daily_argo` | `yyyy.MM.dd`，NeoForge 21.1.219 | `2026.11.15` |
| FID 内附厨具 | `fidworkblock` | FID `settings.gradle` 复合构建 `fidworkblocks` | FID jar-in-jar 内的 1.0.0 |

两套主工程均由 NeoForge ModDevGradle 2.0.141 构建，工具链为 Java 21，带 1.21.1 Parchment。运行时模组信息由 `src/main/templates/META-INF/neoforge.mods.toml` 扩展生成。Argo 顶层解包目录 `META-INF/neoforge.mods.toml` 属于开发附带的 EMI，发布版本以真实 jar 内元数据为准。

FID 声明 Registrate 1.4.8 和 fidworkblock 的内嵌分发；JEI、EMI、Jade、KubeJS 等联动有各自的可选接入。Argo 把 FID 设为 `localRuntime`，运行时按注册名查找物品，发布元数据未声明 FID 为硬依赖。海岸附属同时要求实测基准发行版 FID/FIDA，原因是采集发放 FIDA 原料，炒花蛤依赖 FID 的辣椒和厨具。

FID 根 `LICENSE` 为 HaoZ_DAHA 的 MIT，但其源码导出的 Mod 元数据和 2026.11.26 jar 声明 All Rights Reserved。FIDA 的 `TEMPLATE_LICENSE.txt` 是 NeoForged MDK 的 MIT 声明，Argo 模组的元数据为 All Rights Reserved。FID `附属模板/` 有 `all.psd`、`logo.png`、`background.png`。这组视觉模板未给出逐资源授权条款，附属只借鉴布局结构和像素美术尺度。复制的 MDK wrapper 带原模板许可。上游模型、纹理和动画经原 mod 在运行时提供，附属的三张纹理与花蛤网格独立制作。

## 注册、实体与掉落

- FIDA `all/ModEntities.java:257–352` 注册了帝王蟹、面包蟹、龙虾、中华绒螯蟹、中国明对虾、三疣梭子蟹、锯缘青蟹。计数为七。若将中国明对虾以外的蟹和龙虾合计，则为六。
- `entity/AmphibiousFish.java` 继承 `AbstractFish`，覆写岸上呼吸与移动相关行为，FIDA 龙虾及五种蟹直接继承它，中国明对虾直接继承 `AbstractFish`。FIDA 用 `herding/AnimalSpawning.java:66–209` 自行按玩家周期补充，读取 `fishing_handbook/*.json` 的 habitat 和可选 biomes。默认海水、淡水和陆生生成开关均关闭。帝王蟹、面包蟹、龙虾是 ocean；其他四种活动实体为 fresh。这七条均无专属群系列表。水产每 400 tick 按 35% 概率尝试，最多采样十次，从加载区块内海底水位挑选。附属面包蟹额外要求岩砾基底、冷海或岩岸和浅水。FIDA `herding/NaturalAnimalSpawnLimits.java:100–128` 还对自然生成的 WaterAnimal 执行分区块入场上限，默认每区块两只，附属保留该约束。2026.11.15 发布 jar 另有 `allowsNaturalSpawn`，以最近一次 vanilla SpawnState 的可生成区块数计算全局类别容量。该发布逻辑与本地当前源码不同，测试使用真实玩家生成预算。FIDA 的刷怪蛋投放按 `saltwater_spawn_eggs`、`freshwater_spawn_eggs` 等标签分类。详见各实体、掉落和客户端类的 [复用表](RESOURCE_REUSE_MATRIX.md)。
- `entity/KingCrab.java:32`、`entity/BrownCrab.java:32`、`entity/Lobster.java:35` 均返回 `new ItemStack(Items.COD_BUCKET)`。另四种返回自身桶。上游 `entity/FishBucketEvents.java` 使用该方法。附属捕捞按已确认的 EntityType → 原料映射结算并 discard，击杀战利品和原桶行为由原 mod 决定。
- 五类原料的实际路径为 `flavor_immersed_daily_argo:raw_clam`、`raw_scallop`、`raw_oyster`、`raw_abalone`、`raw_razor_clam`。花蛤、皱纹盘鲍和竹蛏有中文明确证据，扇贝与生蚝带地名俗称，具体物种仍待确认。另核实马粪海胆、仿刺参和口虾蛄已有原料。

- 已有 `flavor_immersed_daily_argo:fishing_net`（`item/FishingNetItem.java`）保存 AbstractFish 的活体状态，最多三只，并与放生和鱼护联动。已有 `flavor_immersed_daily_argo:fish_net` 是放置型捕捞设备。附属的手持采集网走用户要求的原料直出流程，原网存放与放生活鱼的逻辑由上游保留。

## 数据、料理与公开接口

FID 通过 `all/ModItems.java`、`all/ModBlocks.java`、Registrate 注册物品方块，FIDA 的 `ModItems`、`ModBlocks`、`ModEntities` 用 NeoForge DeferredRegister。各 mod 的客户端事件注册独立实体渲染器和模型层，FIDA 生物模型调用 Java 关键帧。FIDA DataGen 位于 `datagen/`，包含物品模型和多语种生成器，烹饪与战利品数据也存在 `src/main/resources/data/`。FID 的生成资源与手写资源一并打包，内附厨具的 `recipe/ModRecipeTypes.java` 与 `CookingRecipe.java` 定义公开序列化契约。

`fidworkblock:cooking` 以 appliance 区分 wok、steamer 等设备，`Ingredient.CODEC_NONEMPTY` 允许实际物品或标签。代表性 FIDA 配方包括炒花蛤、蛤蜊韭菜面疙瘩汤、清蒸梭子蟹、清蒸面包蟹、蒜蓉粉丝扇贝、蚝油和葱烧海参。精确配方路径、类型和生鲜材料见复用表。FID 的 `fid:meat` 服务绞肉及若干饲料配方，实际成员为畜禽肉。Argo `economic_products` 是交易分类。炒花蛤原来按具体 ID 匹配，附属数据包仅替换该槽的 Ingredient 为同一清单下的花蛤标签。

附属用 NeoForge 公共事件、注册表、标签和数据包契约连接上游，避免引用内部实现类。所有上游源码与发布 jar 均以只读方式查看。
