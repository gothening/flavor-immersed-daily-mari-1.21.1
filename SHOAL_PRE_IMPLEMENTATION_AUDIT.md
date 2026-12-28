# 浅滩生态 M 0 工程审计

2026-12-13 · 设计基准为外层 [SHOAL_ECOLOGY_DESIGN.md](../SHOAL_ECOLOGY_DESIGN.md)。正式目标为 Minecraft 1.21.1、NeoForge **21.1.219**、Java 21。现分支仍使用 21.1.259，正式降级归 M 5。

## 工作树与资源

- 外层目录含设计、两个只读上游、历史 Coastal Life 路径与 Mari-Art。交付文件放在含 `.git` 和 [AGENTS.md](AGENTS.md) 的内层 Mari 根。`main` 起点 `684799a`，审计前 46 项修改、48 项删除、66 项未跟踪条目（Git 默认折叠目录）；另有 `verify/20261213v1` 工作树。全仓 `git diff --check` 报既有 CRLF 尾随空白，新增文件独立校验。未使用历史工作树替代当前快照。
- 核对了 [当前交接](HANDOFF.md)、[扩展指南](CONTENT_EXTENSION_GUIDE.md)、[项目技能](.agents/skills/mari-content-expansion/SKILL.md)及其运行约定、[架构](docs/ARCHITECTURE.md)、[开发进度](docs/DEVELOPMENT_PROGRESS.md)、[历史路线](docs/ROADMAP.md)、[物种载入](docs/SPECIES_RUNTIME_SCHEMA.md)、[生成补充](docs/SPAWN_AND_REGENERATION.md)、[上游审计](docs/UPSTREAM_AUDIT.md)、[兼容报告](docs/FINAL_COMPATIBILITY_REPORT.md)和[图鉴兼容](docs/BIOLOGY_DICTIONARY_COMPAT.md)。历史文档关于无 Git、料理无摆放、图鉴条目数的陈述有其版本范围。项目规则的历史启动指令与潮汐禁令按本轮授权处理，潮汐范围为纯客户端表现，构建限离线验证与增量编译。
- `src/main/resources` 有 353 个 JSON、132 张 PNG；生成资源树有 174 个 JSON、74 张 PNG，另有 2 个扩展名为空的文件。Mari 命名空间下手写／生成配方为 41／15 份，含工具等类别。55 个物种定义和 55 个图鉴记录在 `src/main`，48 个本地实体蛋由生成器提供。16 种可摆放标本与 10 道可摆放料理依当前交接和生成定义保留，六道已取消摆放的料理仍保留食品与毒性组件。
- `Mari` 注册实体、别名、物品、事件，`StaticSeafood`、`MobileSeafood`、`GeneratedContent` 批量注册独立 EntityType，`MariSpawnEggs` 只注册本地蛋。`MariDisplays` 管理可摆放食品和标本，`CoastalClient` 管实体模型和动画。既有 `build/libs/*20261213v1.jar`（843 个 ZIP 条目）仅作发布参照，尚无新浅滩群系或新礁石的注册资源。
- 对照设计 21 个植物、9 个食材、4 道料理、12 个礁石变体以及海藻沙/气孔、礁石块/穴、`shoal`、`coastal_guide` ID，当前源码及既有 JAR 中唯一同名路径为既有方块标签 `substrate/reef`，与 `reef` Feature 分属不同注册表。该标签现收录原版活/死珊瑚块，可作为底质兼容入口。

## 现有运行链与扩展缺口

| 入口 | 静态结论与衔接 |
| --- | --- |
| `CoastalSpecies.Definition/Spawn/Habitat`、`Snapshot` | 按 `coastal_species` 重载，Codec 校验后通过 EntityType 索引查产物、工具、地区、底质、连续水深、组大小、权重和局部上限。现有手段为徒手 26、钳 14、铲 8、网 7。图鉴和 Tooltip 的后续行为应消费同一生态定义。 |
| `CoastalEcology.inspect`、`CoastalSpawning` | 当前 `Site` 只有当前群系、基底、连续水深、六类区域。`LevelTickEvent.Post` 调度、`trySpawn` 通过 `NATURAL` 创建，沿用游戏规则、已加载区块、玩家距离、原版活动生物类别预算、局部上限和采集点冷却。缺原岸海气候、占用计数和埋沙/礁石状态。 |
| `CoastalShellfish`、`CoastalMobileSeafood` | 前者共享静止行为，`Mari.Shellfish.buried` 属现有实体/呈现配置，不能充作气孔占用。后者有既有寻路与水域移动。实心水膜不增加真实水深，水生呼吸与可达性分别验证，涉及 FIDA 的 `AbstractFish`／`AmphibiousFish`。 |
| `CollectionEvents`、`CoastalTongsItem` | 捕捞网 `coastal_net`，赶海钳 `coastal_tongs`，铲识别原版标签、`c:tools/shovels`、`SHOVEL_DIG`。实体交互分别接收 `EntityInteractSpecific`／`EntityInteract`，钳的目标记录为 UUID，延迟 10 ticks 并校验距离、视线、手中物品。礁穴需要补服务端最近实体与岩体碰撞射线，接入既有先移除再发放、记冷却的结算。当前钳类在两种交互上拦截空桶与水桶，礁穴须保持防绕过。 |
| FIDA `AnimalSpawning`、`NaturalAnimalSpawnLimits` | 本地源码与发布 JAR 已知有差异。JAR 含 `fishing_handbook`、`AnimalSpawning` 与 `NaturalAnimalSpawnLimits`。上游独立自然补充可依配置启用，默认关闭；现 `CoastalSpawning.onNaturalJoin` 只在补充启用且匹配站点时挡超额/冷却。全局龙虾限定必须在这些前置过滤之外执行，同时识别专用礁穴入场、磁盘回载、人为来源。参见 [上游审计](docs/UPSTREAM_AUDIT.md)。 |
| 原版四鱼 | 当前 `src/main` 与 `src/generated` 无浅滩 biome、Biome Modifier、或四鱼的自然生成衰减实现。M 3 补齐鳕鱼、鲑鱼、热带鱼、河豚的自然池降频，倍率从设计历史建议 0.25 起；结合海洋群系与第三方添加项检查事件列表及空滚动语义，保持钓鱼、桶、命令与蛋。 |
| FID 料理与资源 | 实际类型 `fidworkblock:cooking`。`CookingRecipe.CODEC` 接受 `Ingredient.CODEC_NONEMPTY`（含标签）及 `ItemStack` 容器，真实水输入 `flavor_immersed_daily:tidywater` 可见于 FIDA `steamed_lobster_pot`。已有 `garlic`、`vinegar`、`salt`、`rawpigstreakypork`，FIDA 有 `garlic_mince`，FID `tomatosaladmaking` 证实凉拌有原版无序合成先例。M 4 使用 `pot`、`wok` 和已有凉拌路径，验证实际容器槽与配方冲突。 |
| 沙子和海草 | 1.21.1 资源中玻璃配方使用 `minecraft:smelts_to_glass`，砂岩写死普通沙，TNT 的沙槽兼容沙/红沙，混凝土粉末写死普通沙，红砂岩维持红沙。M 1 同步 `minecraft:sand` 方块及实际 `c:sands` 族，M 4 校验烹饪/建筑配方及第三方重载优先级。真正水域才可放 `minecraft:seagrass`；`BubbleColumnBlock.updateColumn` 的默认柱体判定须核对自定义向上支撑与拆除恢复。 |
| 图鉴与 Tooltip | `CoastalGuide` 从物种、配方、掉落、FIDA 手册等建立获取指引，`CoastalGuideSync` 同步；Biology Dictionary 用实际 `<namespace>.<entity_path>.json` 和原生发现/渲染。数据应同步新生命周期，保留实体类型与玩家已有发现。 |

## NeoForge 21.1.219 与可选依赖

| 依赖实物 | JAR 声明的最低线与结论 |
| --- | --- |
| FID `1.21.1-neoforge-2026.11.26` | NeoForge `[21.1.219,)`、MC `1.21.1`；JavaFML `[1,)`。SHA-256 `28656c9147c21b7d7ee0dc660d6ac784a202d8433d70c805fc292756bed0f9f1`。 |
| FIDA `2026.11.15` | NeoForge `[21.1.219,)`、MC `1.21.1`；JavaFML `[1,)`，本地 Gradle 同设 219。SHA-256 `97185640a91e4b64c4261947ae55286ea51afe8519c4424a80eedd5dddcf5da5`。 |
| Patchouli `1.21.1-93-NEOFORGE` | NeoForge `[21.0.31-beta,)`、MC `[1.21.1,1.21.2)`、JavaFML `[4,)`。Mari M 4 以实物 93 作为已审 API 基线，候选最低支持也设 93，正式组合待 M 5。`IPatchouliAPI` 导出 `getBookStack(ResourceLocation)`、`openBookGUI(ResourceLocation)` 和服务器玩家双参数重载。 |
| Biology Dictionary `1.4.0`、Architectury `13.0.11`、Cloth Config `15.0.140` | 图鉴声明 NeoForge `[21,)`、Minecraft `1.21.1`、Architectury ≥13.0.8、Cloth Config ≥15.0.0；后两者实物各声明 NeoForge ≥21.0.110-beta。Mari 的图鉴依赖保持可选。 |
| Trailblazer `0.10.2`（外挂组合） | 实际 JAR 使用 JavaFML `[4,)`、NeoForge `[21.1.0,)`、MC `[1.21.1,1.22)`、Curios ≥9.5.1；开发配置使用 21.1.248。本机 Curios `9.5.1+1.21.1` 声明 NeoForge ≥21.1.60。Mari 不链接 Trailblazer/Curios。智库组合须单独检查 219 上的实际启动，由用户实机验证。 |
| JEI / JEED（可选实机组合） | FID 声明可选 JEI ≥19.27.0.336。现有 JEI `19.51.0.417` 与 `19.44.0.403` 均要求 NeoForge ≥21.1.238。取 [JEI 19.27.0.336](https://modrinth.com/mod/jei/version/Zgmbmpd4) 原始 JAR 并核对发布 SHA-512，声明 NeoForge ≥21.0.118-beta、JavaFML ≥4；其 MC `[1.21,1.21.1)` 可由 219 所带 FML 4.0.42 内建 `VersionSupportMatrix` 对 MC 1.21.1 提供的 1.21 兼容项满足，已检查该类字节码。JEED `2.3.5` 声明 MC `1.21.1`、NeoForge `*`。19.27.0.336 为 219 的组合候选，实际 JEI/JEED 联动待用户验收。 |

- 取 219 `sources`、`universal`、`userdev` 与本地 259 制品比较，两镜像的 219 三件制品两两 SHA-256 一致。NeoForm 同为 `1.21.1-20240808.144430`；219→259 的关键依赖版本为 FML 4.0.42→4.0.45、Mixin 0.15.2→0.16.4（均底层 0.8.7）、MixinExtras 0.5.0→0.5.5、ASM 9.8→9.10.1。NeoForge 源包 57 个共同条目内容变化，新增 Java 类型含 `TooltipFlagExtension` 和 `Strippable`，当前业务直接导入的 21 个 NeoForge 源文件 CRC 一致。219 实物包含 `BiomeModifiers`、`ModLoadedCondition`、`LevelEvent.PotentialSpawns`、`LivingDamageEvent.Post`、`LivingBreatheEvent`、区块事件与数据附件。 [219 制品](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.219/) · [259 变更记录](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.259/neoforge-21.1.259-changelog.txt)
- 219 缺少 231 的 `_WG` 高度图持久化修复、245 的 registry alias 环检测修复、246 的 `ConditionalOps.withParent` 修复。世界生成在中间状态重载验证高度图/生成确定性；别名保持单向至规范 ID；书籍条件与配方 Codec 验证实际资源加载路径。海平面取 `ChunkGenerator.getSeaLevel()`；避免依赖 238 的额外 Tooltip 方法和 228 的斧剥皮数据映射。Mixin 优先使用基础注入，确需扩展时以 0.5.0 为限。
- 219 隔离副本已通过真实 `createMinecraftArtifacts → compileJava`，输出 219 merged/编译/源码制品，使用与当前分支相同的 FIDA 发布 JAR。只对副本命令传入 `-Pneo_version=21.1.219`，独占镜像解析 219 的 NeoForge 坐标，其余依赖使用已配置镜像。仅用一个镜像曾因该站缺 `neoform-runtime:2.0.31` 失败，分仓后成功。259 工作树 `compileJava` 同样成功；两边均有既有 `EventBusSubscriber.bus` 等 8 个待删除警告。编译证据覆盖当前主源码，依赖组合运行、后续浅滩代码和正式发布仍待验证。
- 219 生成的目标源码中 `Biome`、`MobSpawnSettings`、`BiomeGenerationSettings`、`MultiNoiseBiomeSource`、`NoiseBasedChunkGenerator`、`ChunkAccess`、`NaturalSpawner`、`SavedData`、`BubbleColumnBlock`、`FallingBlock` 及 `ModLoadedCondition` 与当前 259 制品逐文件内容相同。选择 `NoiseBasedChunkGenerator` 的 biomes/surface 接缝与独立的新世界门控有实际签名依据，需在 M 1 验证执行时序。
- `Biome.DIRECT_CODEC` 依实际 1.21.1 源码需要 `has_precipitation`、`temperature`、`downfall`、`effects`、`carvers`、`features`、`spawners`、`spawn_costs`；`temperature_modifier` 默认 `none`，`creature_spawn_probability` 可省略、默认 0.1。`Biome` 的位置温度方法私有，缓存以方块坐标为键且每群系实例共享。用原始 biome 求高度修正与温度修饰时应单独携带世界/生成上下文，避免在共享 `shoal` 实例中缓存多个世界的结果。 [Biome 1.21.1 映射](https://mappings.dev/1.21.1/net/minecraft/world/level/biome/Biome.html)
- Patchouli 93 的 FIDA 参考取自 FIDA 发布 JAR 的 `data/.../patchouli_books/guide/book.json` 与 `assets/.../patchouli_books/guide/{zh_cn,en_us}`。每语种 6 类 34 条，条目均为 `patchouli:text`，分类使用名称、图标和排序；未设置自定义正文字体/背景，沿用 Patchouli 原 UI，卷轴用独立图标模型。FIDA 源码 `GuideBookItem` 调用服务端 `openBookGUI`，Patchouli 93 实物 `PatchouliDataComponents.BOOK` 类型为 `ResourceLocation` 组件。Mari 参考布局和语气，新增文本与蓝色书图标自行制作；书籍包依 FIDA 元数据 All Rights Reserved 处理。 [Patchouli 书籍定义](https://vazkiimods.github.io/Patchouli/docs/reference/book-json/) · [1.20+ 资源迁移](https://vazkiimods.github.io/Patchouli/docs/upgrading/upgrade-guide-120/)
- Trailblazer 本地 `TerminalBookShelf` 已经按 `ModList` 守卫，`TerminalPatchouliBooks.scan()` 遍历 `BookRegistry.INSTANCE.books`，以 API 取封面并直接打开同一 `book.id`，发布 JAR 含相应类。正常注册 `flavor_immersed_daily_mari:coastal_guide` 可沿用该路径，当前无须修改 Trailblazer。它使用内部 `BookRegistry`，组合验收须检查可见性与真正打开；本地项目根无 `AGENTS.md`。

## 全量现有物种底表

行值来自当前 `coastal_species/*.json`，以实际实体命名空间和语言为准。`Mari` 展开为 `flavor_immersed_daily_mari`，`FIDA` 展开为 `flavor_immersed_daily_argo`。原料无前缀为 Mari。地区为备选，仍须通过每条 `substrates` 和 `biome_filter`。本表记录当前行为，新路径按实施计划落地。

- 8 个现有铲具项与设计埋沙名单双向一致，竹蛏与菲律宾花蛤分别用 FIDA `raw_razor_clam`、`raw_clam`，实体均为 Mari。威海扇贝与乳山生蚝同样是 Mari 实体复用 FIDA 物品。
- 14 个钳项由 4 只全球限定龙虾和 10 种蟹构成。蟹为 Mari 的 `blue_swimming_crab`、`coconut_crab`、`fiddler_crab`、`hermit_crab`、`snow_crab`，FIDA 的 `brown_crab`、`hairy_crab`、`king_crab`、`mud_crab`、`swimming_crab`。受惊逻辑由物种定义明确分类，寄居蟹算入；日本/雀尾螳螂虾仍用网，礁穴候选也沿用各自工具。FIDA `AnimalSpawning` 的实际字节码调用 `allowsNaturalSpawn`、`addFreshEntity`，使用 `NATURAL`；现有 `onNaturalJoin` 是可接管的共同入口。

| 实体路径 | 命名空间 | 当前中文名 | 原料 | 工具 | 现有地区 | 水深 |
| --- | --- | --- | --- | --- | --- | --- |
| `acorn_barnacle` | Mari | 藤壶 | `specimen_acorn_barnacle` | hand | rocky_shore/cold_ocean/warm_ocean | 1–8 |
| `arctic_surf_clam` | Mari | 北极贝（北极绵蛤） | `raw_arctic_surf_clam` | shovel | cold_ocean/sandy_shore | 1–5 |
| `asiatic_hard_clam` | Mari | 文蛤 | `raw_asiatic_hard_clam` | shovel | sandy_shore/mangrove_mudflat | 1–5 |
| `bamboo_razor_clam` | Mari | 竹蛏 | `FIDA:raw_razor_clam` | shovel | sandy_shore/mangrove_mudflat | 1–5 |
| `bay_scallop` | Mari | 海湾扇贝 | `raw_bay_scallop` | hand | sandy_shore/warm_ocean | 1–8 |
| `beadlet_anemone` | Mari | 红海葵 | `specimen_beadlet_anemone` | hand | rocky_shore/cold_ocean | 1–8 |
| `blood_cockle` | Mari | 血蚶 | `raw_blood_cockle` | shovel | mangrove_mudflat/warm_ocean | 1–5 |
| `blue_mussel` | Mari | 紫贻贝 | `raw_blue_mussel` | hand | rocky_shore/cold_ocean | 1–8 |
| `blue_swimming_crab` | Mari | 远海梭子蟹（花蟹） | `raw_blue_swimming_crab` | tongs | sandy_shore/warm_ocean | 1–6 |
| `brown_crab` | FIDA | 面包蟹 | `FIDA:raw_brown_crab` | tongs | rocky_shore/cold_ocean | 1–10 |
| `chinese_razor_clam` | Mari | 缢蛏 | `raw_chinese_razor_clam` | shovel | sandy_shore/mangrove_mudflat | 1–5 |
| `coconut_crab` | Mari | 椰子蟹 | `specimen_coconut_crab` | tongs | sandy_shore/warm_ocean | 0–0 |
| `common_starfish` | Mari | 海星 | `specimen_common_starfish` | hand | sandy_shore/rocky_shore/cold_ocean | 1–8 |
| `fida_oyster` | Mari | 乳山生蚝 | `FIDA:raw_oyster` | hand | rocky_shore/mangrove_mudflat | 1–6 |
| `fida_scallop` | Mari | 威海扇贝 | `FIDA:raw_scallop` | hand | sandy_shore/cold_ocean | 1–8 |
| `fiddler_crab` | Mari | 招潮蟹 | `specimen_fiddler_crab` | tongs | sandy_shore/mangrove_mudflat | 0–1 |
| `geoduck` | Mari | 象拔蚌 | `raw_geoduck` | shovel | sandy_shore/cold_ocean | 1–5 |
| `giant_green_anemone` | Mari | 绿海葵 | `specimen_giant_green_anemone` | hand | rocky_shore/cold_ocean | 1–8 |
| `giant_tiger_prawn` | Mari | 斑节对虾 | `raw_giant_tiger_prawn` | net | warm_ocean/mangrove_mudflat | 1–6 |
| `glass_sea_squirt` | Mari | 玻璃海鞘 | `specimen_glass_sea_squirt` | hand | rocky_shore/warm_ocean | 1–8 |
| `hairy_crab` | FIDA | 中华绒螯蟹 | `FIDA:raw_hairy_crab` | tongs | estuary | 1–6 |
| `hermit_crab` | Mari | 寄居蟹 | `specimen_hermit_crab` | tongs | sandy_shore/rocky_shore/warm_ocean | 0–1 |
| `horse_dung_urchin` | Mari | 马粪海胆 | `FIDA:raw_sea_urchin` | hand | rocky_shore/cold_ocean | 1–8 |
| `japanese_mantis_shrimp` | Mari | 口虾蛄 | `FIDA:raw_mantis_shrimp` | net | sandy_shore/mangrove_mudflat | 1–6 |
| `japanese_sea_cucumber` | Mari | 刺参 | `FIDA:raw_sea_cucumber` | hand | rocky_shore/cold_ocean | 1–8 |
| `japanese_spiny_lobster` | Mari | 日本龙虾 | `raw_japanese_spiny_lobster` | tongs | rocky_shore/warm_ocean | 1–6 |
| `king_crab` | FIDA | 帝王蟹 | `FIDA:raw_king_crab` | tongs | cold_ocean | 1–64 |
| `kuruma_prawn` | Mari | 日本囊对虾 | `raw_kuruma_prawn` | net | sandy_shore/warm_ocean | 1–6 |
| `lobster` | FIDA | 龙虾 | `FIDA:raw_lobster` | tongs | rocky_shore/cold_ocean/warm_ocean | 1–12 |
| `long_spined_urchin` | Mari | 长棘海胆 | `specimen_long_spined_urchin` | hand | rocky_shore/warm_ocean | 1–8 |
| `manila_clam` | Mari | 菲律宾花蛤 | `FIDA:raw_clam` | shovel | sandy_shore/mangrove_mudflat | 1–5 |
| `mud_crab` | FIDA | 锯缘青蟹 | `FIDA:raw_mud_crab` | tongs | mangrove_mudflat/warm_ocean | 1–6 |
| `northern_shrimp` | Mari | 北极虾 | `raw_northern_shrimp` | net | cold_ocean | 1–9 |
| `ornate_spiny_lobster` | Mari | 锦绣龙虾 | `raw_ornate_spiny_lobster` | tongs | rocky_shore/warm_ocean | 1–6 |
| `pacific_abalone` | Mari | 皱纹盘鲍 | `FIDA:raw_abalone` | hand | rocky_shore/cold_ocean | 1–8 |
| `pacific_oyster` | Mari | 太平洋牡蛎（生蚝） | `raw_pacific_oyster` | hand | rocky_shore/mangrove_mudflat | 1–8 |
| `peacock_mantis_shrimp` | Mari | 雀尾螳螂虾 | `specimen_peacock_mantis_shrimp` | net | warm_ocean/rocky_shore | 1–6 |
| `plumose_anemone` | Mari | 羽毛海葵 | `specimen_plumose_anemone` | hand | rocky_shore/cold_ocean | 1–8 |
| `prawn` | FIDA | 中国明对虾 | `FIDA:raw_prawn` | net | sandy_shore/mangrove_mudflat | 1–8 |
| `purple_sea_urchin` | Mari | 紫海胆 | `raw_purple_sea_urchin` | hand | rocky_shore/cold_ocean | 1–8 |
| `red_sea_squirt` | Mari | 红海鞘 | `specimen_red_sea_squirt` | hand | rocky_shore/warm_ocean | 1–8 |
| `red_sea_urchin` | Mari | 赤海胆 | `raw_red_sea_urchin` | hand | rocky_shore/cold_ocean | 1–8 |
| `sea_pineapple` | Mari | 海菠萝（真海鞘） | `raw_sea_pineapple` | hand | rocky_shore/cold_ocean | 1–8 |
| `sea_whelk` | Mari | 海螺 | `raw_sea_whelk` | hand | sandy_shore/rocky_shore | 1–8 |
| `slate_pencil_urchin` | Mari | 石笔海胆 | `specimen_slate_pencil_urchin` | hand | rocky_shore/warm_ocean | 1–8 |
| `slipper_lobster` | Mari | 琵琶虾 | `raw_slipper_lobster` | tongs | rocky_shore/warm_ocean | 1–6 |
| `snakelocks_anemone` | Mari | 蛇发海葵 | `specimen_snakelocks_anemone` | hand | rocky_shore/warm_ocean | 1–8 |
| `snow_crab` | Mari | 雪蟹 | `raw_snow_crab` | tongs | cold_ocean | 1–9 |
| `stalked_sea_squirt` | Mari | 柄海鞘 | `specimen_stalked_sea_squirt` | hand | rocky_shore | 1–8 |
| `strawberry_anemone` | Mari | 草莓海葵 | `specimen_strawberry_anemone` | hand | rocky_shore | 1–8 |
| `swimming_crab` | FIDA | 三疣梭子蟹 | `FIDA:raw_swimming_crab` | tongs | sandy_shore/mangrove_mudflat | 1–8 |
| `variegated_abalone` | Mari | 杂色鲍 | `raw_variegated_abalone` | hand | rocky_shore/warm_ocean | 1–8 |
| `white_hard_clam` | Mari | 白蛤（白色硬壳蛤） | `raw_white_hard_clam` | shovel | sandy_shore | 1–5 |
| `whiteleg_shrimp` | Mari | 南美白对虾 | `raw_whiteleg_shrimp` | net | warm_ocean/mangrove_mudflat | 1–6 |
| `yesso_scallop` | Mari | 虾夷扇贝 | `raw_yesso_scallop` | hand | sandy_shore/cold_ocean | 1–8 |
