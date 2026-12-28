# 浅滩生态统一交接

## 阶段状态

M 5 已在 Minecraft 1.21.1、NeoForge 21.1.219、Java 21 完成离线正式构建。设计以外层 [定稿](../SHOAL_ECOLOGY_DESIGN.md)为准。最新验收和实机待测范围见文末。

## 源码和接口

| 系统 | 实际入口 / M 0 确定的接口 |
| --- | --- |
| 注册与资源 | `Mari`、`StaticSeafood`、`MobileSeafood`、`GeneratedContent`、`MariSpawnEggs`、`MariDisplays`、`CoastalClient`。55 项定义对应 48 个本地实体、7 个 FIDA 实体；详见 [物种底表](SHOAL_PRE_IMPLEMENTATION_AUDIT.md#全量现有物种底表)。 |
| 采样与气候 | `CoastalEcology.inspect` 和 `Site` 为现有入口。M 1 接入 `ShoalWorldgen.classify` 与 `ShoreClimate.at`，返回原岸与原海、位置修正温度、底质及已启用/适用状态。水生取原海，岸生取原岸。粒子仅客户端读取时间及局部可见地貌。 |
| 生态与占用 | `CoastalSpecies.Definition/Spawn/Habitat`、`CoastalSpawning`，M 2 扩展为裸露/埋沙/礁穴及全局限定。`BurrowOccupancy`/`ReefOccupancy` 约定事务与已加载局部计数，`CollectionEvents` 与 `CoastalTongsItem` 复用工具/产物/冷却。当前接口方案见 [实施架构](SHOAL_IMPLEMENTATION_PLAN.md#公共接口和持久化不变量)。 |
| 获取方式与兼容 | `CoastalCuisine`/`CoastalDishes`、FID `fidworkblock:cooking`、`CoastalGuide`/`CoastalGuideSync`、Biology Dictionary 数据、FIDA `AnimalSpawning`/`NaturalAnimalSpawnLimits`，Trailblazer `TerminalBookShelf`/`TerminalPatchouliBooks.scan()`。 |
| 非实机检查 | `tools/content/test_shoal_baseline.py` 校验当前身份与资源，`tools/content/generate.py --check` 校验生成产物和实际依赖输入。模板与构建期注册由既有项目 Skill 管理。 |

## M 0 验证记录

| 验证 | 结果 |
| --- | --- |
| `PASS_STATIC` | 核对 55 份物种定义、对应产物、生态、工具、源/生成资源、原始 FID/FIDA 哈希。`src/main` 直接导入的 21 个 NeoForge 源文件在 219 和 259 源包内容一致。 |
| `PASS_UNIT_TEST` | `python -B tools/content/test_shoal_baseline.py -v`，4 项通过。覆盖运行数据与 manifest 身份一致、图鉴和本地蛋、8+4 限定物种的注册/产物身份、网钳配方/模型。 |
| `PASS_GENERATOR` | `tools/content/generate.py --check --upstream-mods <依赖目录>`，0 个变化、0 个缺失输入；Pillow 报 `Image.getdata` 既有弃用警告。 |
| `PASS_BUILD` | Java 21.0.11、Gradle 9.2.1、ModDevGradle 2.0.148。259 工作树增量编译通过，219 隔离副本 `createMinecraftArtifacts` 与 `compileJava` 通过。两边各有 8 个既有待删除 API 警告。 |
| `PENDING_USER_TEST` | Minecraft 客户端、服务端、GameTest、世界生成与组合运行均待用户验证。历史实机报告保留其原版本范围。 |

复现构建使用既有 `-PupstreamMods` 目录，Java 21 安装为 `C:/Program Files/Eclipse Adoptium/jdk-21.0.11.10-hotspot`，Gradle 缓存 `D:/04_Programmes_of_coding/GradleUserHome`。219 探针复制到本机临时目录，构建时用 `-Pneo_version=21.1.219`，用 init 脚本让 QLU 镜像按坐标独占提供 `net.neoforged:neoforge:21.1.219`，其他 NeoForge 依赖使用 CreeperHost；正式工程版本配置保留 259。

## 未完成项目、风险与 M 1 入口

- M 1 从新世界启用与落盘、原始岸海群系采样、`ShoreClimate`、表层地形注入、海藻沙与水膜起步。重点验证旧世界缺标记时禁用、不同世界同坐标气候隔离、粗粒度群系采样的宽度误差、狭窄水域与相邻区块连续高度，219 上的中间世界生成高度图重载。既有加载区块与生成预算逻辑可复用。
- M 2–4 尚未实现 8 种埋沙、四龙虾洞穴限定、礁石成员与占用事务、受击行为、全量生态、四鱼降频、植物/料理/中文英文手册。三组关键风险为持久化与实体卸载对账、实际礁石洞口碰撞/射线、FIDA 独立 NATURAL 和桶交互。上游上限及手册入口有 JAR 和源码证据，运行时验收待用户。
- 219 主源码编译成立，依赖声明和目标 API 已审。219 缺少 231 的高度图持久化、245 的别名环和 246 的条件注册环境修复。现有两版 JEI 文件均需至少 21.1.238，已确认 JEI 19.27.0.336 满足 219 与 FID 的元数据条件；JEI/JEED、Patchouli 93、Biology Dictionary 及 Trailblazer/Curios 的组合运行验收仍独立记录。上游版本范围、具体 API 与证物见 [兼容审计](SHOAL_PRE_IMPLEMENTATION_AUDIT.md#neoforge-211219-与可选依赖)。
- 参数、阶段边界及生成器所有权见 [实施架构](SHOAL_IMPLEMENTATION_PLAN.md)。每一阶段只更新本交接的结果、文件和已知问题；没有相关变更的 M 0 证据可复用。

## M 0 交付文件账本

以下路径相对 Mari 根，所有文件均为新增。Gradle 派生输出写入既有 `build/` 或系统临时目录，交付范围为四个源文件。

| 文件 | 行范围 | 内容 |
| --- | --- | --- |
| `SHOAL_PRE_IMPLEMENTATION_AUDIT.md` | 1–109 | 项目、制品、目标 API、依赖与 55 项物种表。 |
| `SHOAL_IMPLEMENTATION_PLAN.md` | 1–46 | M 0–M 5 模块所有权、公共接口、默认值、验收与生成器。 |
| `SHOAL_HANDOFF.md` | 1–45 | 完成状态、入口、风险、验证与文件账本。 |
| `tools/content/test_shoal_baseline.py` | 1–95 | 可独立运行的 4 项离线回归测试。 |

## M 1 · 2026-12-13

按本轮范围完成第 2 章世界生成代码。详见 [世界生成设计](SHOAL_WORLDGEN_DESIGN.md)。以下记录优先于上文 M 0 的待办和接口草案。下一阶段可从 ShoalWorldgen.forEachColumn 与 ShoreClimate.at 接入真实地表及生态内容。海藻沙、潮汐、植物、礁石和动物行为均未在此阶段实施。

PASS_BUILD · Java 21 在 259 工作树和隔离 219 副本均通过 compileJava、processResources。PASS_UNIT_TEST · ShorelineTest 和 4 项基线测试通过。PASS_GENERATOR · 0 差异、0 缺失。PASS_STATIC · 已检查群系资源、翻译及采样调用链。PENDING_USER_TEST · 混入应用、跨区块真实地形、群系定位、温度、自然刷新与新世界重启。第三方共享源、海侧陡坎及无位置温度查询限制见设计。

### M 1 文件账本

Java 路径相对 src/main/java/com/flavor_immersed_daily_mari，资源相对 src/main/resources。本阶段无删除或移动。

- 新增 Shoreline.java 1–42、ShoreClimate.java 1–32、ShoalWorldgen.java 1–151，负责岸线、气候、启用、生成与自然刷怪。
- 新增 mixin/BiomeTemperature.java 1–11、BiomesMixin.java 1–21、SourceMixin.java 1–17、SurfaceMixin.java 1–21。新增 mari.shoal.mixins.json 1–7，META-INF/neoforge.mods.toml 插入 5–7。
- Mari.java 插入 103–107 事件注册，CoastalEcology.java 插入 72–76 气候选择。
- data/flavor_immersed_daily_mari 下新增 worldgen/biome/shoal.json 1–118、tags/worldgen/biome/shoal_coasts.json 1–6。assets/flavor_immersed_daily_mari/lang 下 zh_cn.json、en_us.json 各插入第 2 行。
- 新增 tools/shoreline/ShorelineTest.java 1–37，SHOAL_WORLDGEN_DESIGN.md 1–23。本文件修改第 5 行，追加第 46–61 行。

## M 2 海藻沙与埋沙生态

完成代码与非实机验证，停在 M 2。前文 M 1 的待办以本节为准。

- Mari 注册 SeaweedSand 两种方块及物品。ShoalWorldgen.shape 在浅滩沙面按 70%，其他适用海岸和海洋沙面按 6% 布置。沿用新世界边界和 ShoreClimate。自然海藻沙仅做一次 5% 判定，命中后用 initial 将生态筛选推迟到首次服务端方块刻，先清标记再按权重选种。关闭自然生成、达到上限、冷却中或无合法候选时不补抽。
- 物种入口为 CoastalSpecies 和 8 份 burrow_waters，具体水域、原料及实体 ID 见 [映射](BURROW_SPECIES_MAPPING.json)。CoastalSpawning 同时统计活体、隐藏、待释放，水平各 32 格、垂直 16 格，沿用同种和类别上限。创造放置单独选种，无候选保留深色孔眼但无气泡。生存放置、扩散及骨粉不生成隐藏生物。
- SeaweedSand 复用原版沙属性，阻止活塞搬移。扩散只替换普通沙，水平半径 2、垂直 1，骨粉 24 次，实心覆盖随机刻 1/4 退化。坠落前释放占用。film 为不可取水的视觉含水层，模型使用原版像素纹理和 1 像素水膜。occupied 且含水时，有连续水源用 UPWARD 和 BubbleColumnBlock，空气上方仅 BUBBLE_POP。海浪留给 M 4 B。
- CoastalShellfish 处理野生活体寻找与下沉，找不到目标保留活体并重试。CollectionEvents 处理徒手采集。破坏前记录铲子，避免最后一点耐久误判。铲挖后 200 ticks 可徒手采集，其他工具释放后 10 ticks 即可重新寻找，初始半径 4。两种方块掉落表均只给普通海藻沙，精准采集不携带占用。
- 实际存储采用每维度 Burrows SavedData（mari_burrows），替代早期方块实体设想。按区块和位置索引，UUID 排重。reserve 后写方块，成功才 discard 原活体。onRemove 先移除唯一占用再进入可持久化的 pending。LevelTickEvent.Post 每刻最多处理 16 个可用位置，加入失败保留重试，区块加载时核对锚点。正常保存覆盖两种状态，世界数据、实体与区块文件跨文件断电原子性无保证。
- tools/content/sand.py 生成模型、标签、战利品及配方。18 份原版配方使用普通沙标签避免扩大 TNT 和混凝土粉原料，其他模组覆盖同名配方需实机核对。生成器历史 a44b6262307f4265、b2b8969cc6ad4354 为本地忽略的事务记录。未移动文件、未替换已验收图片。
- PASS_BUILD / PASS_UNIT_TEST：Java 21，主工程 21.1.259 和隔离工程 21.1.219 均通过增量 burrowTest processResources。真实 NBT 往返覆盖 UUID、生命值、占用和待释放，另测重复预留和释放、跨区块上限、放置、概率与窗口边界。PASS_GENERATOR / PASS_STATIC：5 项 Python 测试通过，生成器复查无差异，本次 JSON 解析通过。未启动游戏或 GameTest，未切换正式依赖。
- PENDING_USER_TEST：新世界对照寒暖水域，验证薄膜步行、柱体推力及拆除还水、落沙排水、海草、配方和掉落。双人同挖同孔应仅见一个原 UUID，分别在埋藏、释放等待和重新钻沙时卸载并保存重进，核对计数。检查末耐久铲、精准采集、空手误挖无沙可钻及创造空孔。上述事件顺序和客户端表现未经实机验证。下一阶段 M 3 尚未开始。

### M 2 文件变更明细

相对本阶段开始的工作区，新增以当前行号计，替换列出原行和新行。构建缓存及隔离编译副本不列入源文件。

| 文件 | 行号与操作 |
| --- | --- |
| `src/main/java/com/flavor_immersed_daily_mari/BurrowRules.java` | 新增 1–19 |
| `src/main/java/com/flavor_immersed_daily_mari/Burrows.java` | 新增 1–223 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalCreativeTab.java` | 新增 21–22 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalGuide.java` | 原 192 → 192–193，新增 221–226 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalShellfish.java` | 新增 15–84 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalSpawning.java` | 新增 114–115，原 115–116 → 117–118，原 152 → 154–155，新增 157，新增 161，原 219 → 224，原 230 → 235，原 233 → 238，原 244 → 249 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalSpecies.java` | 原 70 → 70–71，原 78 → 79–82，新增 125 |
| `src/main/java/com/flavor_immersed_daily_mari/CollectionEvents.java` | 原 69 → 69–71，原 93 → 95–100，删除原 95 |
| `src/main/java/com/flavor_immersed_daily_mari/Mari.java` | 新增 97–100 |
| `src/main/java/com/flavor_immersed_daily_mari/SeaweedSand.java` | 新增 1–172 |
| `src/main/java/com/flavor_immersed_daily_mari/ShoalWorldgen.java` | 新增 134–141，新增 157，新增 160–169 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/en_us.json` | 新增 2–3，原 6 → 8，原 8 → 10，原 83 → 85，原 86 → 88，原 89 → 91，原 92 → 94，原 95 → 97，原 98 → 100，原 224 → 226–229 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/zh_cn.json` | 新增 2–3，原 6 → 8，原 8 → 10，原 83 → 85，原 86 → 88，原 89 → 91，原 92 → 94，原 95 → 97，原 98 → 100，原 224 → 226–229 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.arctic_surf_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.asiatic_hard_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.bamboo_razor_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.blood_cockle.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.chinese_razor_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.geoduck.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.manila_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.white_hard_clam.json` | 新增 4 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/arctic_surf_clam.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/asiatic_hard_clam.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/bamboo_razor_clam.json` | 新增 7 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/blood_cockle.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/chinese_razor_clam.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/geoduck.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/manila_clam.json` | 新增 7 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/white_hard_clam.json` | 新增 6 |
| `src/generated/resources/data/minecraft/tags/block/sand.json` | 新增 1–6 |
| `src/generated/resources/data/minecraft/tags/block/mineable/shovel.json` | 新增 1–6 |
| `src/generated/resources/data/minecraft/tags/item/sand.json` | 新增 1–6 |
| `src/generated/resources/data/minecraft/tags/item/smelts_to_glass.json` | 新增 1–6 |
| `src/generated/resources/data/c/tags/block/sands.json` | 新增 1–6 |
| `src/generated/resources/data/c/tags/item/sands.json` | 新增 1–6 |
| `src/generated/resources/data/c/tags/block/sands/colorless.json` | 新增 1–6 |
| `src/generated/resources/data/c/tags/item/sands/colorless.json` | 新增 1–6 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/item/plain_sand.json` | 新增 1–7 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_sandstone.json` | 新增 1–17 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_tnt.json` | 新增 1–26 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_white_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_orange_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_magenta_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_light_blue_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_yellow_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_lime_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_pink_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_gray_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_light_gray_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_cyan_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_purple_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_blue_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_brown_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_green_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_red_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_sand_black_concrete_powder.json` | 新增 1–38 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/seaweed_sand.json` | 新增 1–17 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/seaweed_sand.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/seaweed_sand.json` | 新增 1–79 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/seaweed_sand.json` | 新增 1–19 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/seaweed_sand_with_air_hole.json` | 新增 1–17 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/seaweed_sand_with_air_hole.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/seaweed_sand_with_air_hole.json` | 新增 1–133 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/seaweed_sand_with_air_hole.json` | 新增 1–19 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/sand_film.json` | 新增 1–26 |
| `content/generated_files.json` | 新增 13–14，新增 41–43，新增 112–113，新增 200–203，新增 214–215，新增 245–262，新增 268，原 238 → 270–274 |
| `BURROW_SPECIES_MAPPING.json` | 新增 1–74 |
| `tools/content/sand.py` | 新增 1–62 |
| `tools/shoreline/BurrowTest.java` | 新增 1–70 |
| `build.gradle` | 新增 80–94 |
| `tools/content/rules.py` | 新增 31–33 |
| `tools/content/generate.py` | 新增 13、251–265 |
| `tools/content/test_shoal_baseline.py` | 新增 85–103 |
| `SHOAL_HANDOFF.md` | 修改 5，新增 62–155 |

## M 3 天然礁石与动物行为

按本轮分期完成 M 3 代码与离线检查，未进入 M 4 A。本节取代前文关于礁石和动物的待办。生产配置仍为 21.1.259。

### 入口与实际决定

- [结构清单](REEF_STRUCTURE_MANIFEST.json) 记录 reef 的 12 种布局、39 个成员、10 个穴位与逐体素箱坐标。[离线预览](art/reef/preview.html) 内嵌原版材质，包含 FIDA 两个未摆姿势的侧视投影。art/reef 下 12 份独立 bbmodel 取现有鲍鱼工程元数据，改用 Java 方块格式。侧视取 Mari-Art/reference/model_previews 的龙虾和面包蟹审计模型。统一朝南，岩体几何由 tools/content/reef.py 同步导出 Java 碰撞与 JSON 模型。生成依赖本地 Mari-Art 和 Gradle 已解析的原版资源，不打包参考实体模型。
- ShoalWorldgen.shape 在 M 1 已启用的新世界调用 ReefBlock.seed。海平面下 6 至上 1 格，适合表面按坐标哈希浅滩约 1/97、其他海岸海洋约 1/509 设置锚点。首个方块刻等相邻区块可用后检查支撑、占位和南侧出口再展开，不足则保留孤礁。成员的 part 0 为独立装饰，1–39 按布局与偏移反推唯一原点，40 为初始锚点。编号不可重排。破坏事务按原点防重入，逐坐标核对类型和编号，按实际成员各弹出一件，保留水，装饰走单块掉落。自然组拆除可同步访问相邻成员区块。玩家物品放置重置编号，禁活塞搬运。未支持命令复制天然组。
- [物种矩阵](SHOAL_SPECIES_MATRIX.json) 共 55 项，[捕捉映射](REEF_CAPTURE_MAPPING.json) 共 23 项。CoastalSpecies.reefRole 来自物种 JSON，4 种龙虾仅天然洞穴、10 种蟹及 9 种其他候选保留开放路径。CoastalEcology 同读原岸、原海。原红树林岸约 35% 泥底，石岸约 40% 石底，其他约 10% 石底，其余沿用海藻沙判定。玩家在浅滩时尝试预算翻倍，服从原每刻上限。四种原版鱼在 NATURAL 或 CHUNK_GENERATION 新入场保留 25% 机会，未修改桶、蛋、钓鱼或存量。
- FIDA 2026.11.15 发布 JAR 的 AnimalSpawning 调用 Mob.finalizeSpawn(NATURAL)，经 NaturalAnimalSpawnLimits 到实体入场。CoastalSpawning 排除普通候选，onNaturalJoin 在配置与持久性过滤之前拦截未授权天然龙虾，磁盘、蛋、命令排除。Reefs.join 的授权仅在本线程加入指定实体期间有效。既有 CollectionEvents 拦截桶交互，CoastalTongsItem 10 ticks 内逐刻校验距离、实际实体箱交点、OUTLINE 岩体及更近实体。其他工具沿用原对应关系，洞内也校验射线。方块无捕捉奖励。
- Reefs 使用每维度 mari_reefs SavedData，按洞位保存 UUID、物种和已处理最高日，重建区块索引。正常藏身为原始实体，脚点在局部 (0.5, 1/16, 0.74)，保持实际碰撞与原模型，暂时停止 AI。有效非致死伤害后龙虾保存完整 NBT 再 discard。隐藏仍占位。日界取 floorDiv(dayTime,24000)，常规方块刻最长间隔 40 ticks 并对齐日界，睡眠跳时或重载在下一次刻处理。每洞先恢复后判断空置，恢复失败写 blocked 并重试，不补掷历史日。初始按合法候选权重与容量选择，之后每日 80%，受游戏规则、冷却、玩家距离和上限约束。捕捉、死亡和逃离标记当日，卸载保留。破坏时解除可见实体绑定，隐藏或受阻者进入持久队列，每 20 ticks 在已加载区域重试。
- 洞外龙虾受击在水平 5、垂直 2 格内寻路，入口近距离核对扫过体积后入洞，失败则逃跑。蟹受击释放占用，以同一瞬态速度修饰增加 100% 基础值，刷新至最近受击后 100 ticks，重新加载按剩余时间恢复或清理。逃跑候选优先远离来源且符合栖息地。

### 验证与待验收

- PASS_BUILD / PASS_UNIT_TEST。Java 21 主工程 21.1.259 和隔离 21.1.219 增量 burrowTest processResources 均通过。BurrowTest 包含 M 2 回归、12 组跨边界偏移与成员数、10 洞 × 4 原尺寸箱、射线遮挡与距离、日界与回拨、80/100、逃跑截止时间、NBT 往返及两次拆除仅一条待释放记录。
- PASS_GENERATOR / PASS_STATIC。6 项 Python 检查通过，generate.py --check 为 0 差异。核对清单、成员模型、BB 工程、物种与原料引用。生成日志 acfdaf9a1f9a4149、825256b3db484516 在忽略的 content/.history。未更改上游、旧美术或存档。保留既有 Windows 行尾，Git 以 cr-at-eol 检查无空白错误。
- PENDING_USER_TEST。未启动客户端、服务端或 GameTest。需在新世界验证实际分布、跨区块双人/爆炸拆除、还水和附着物更新、模型遮挡和动画、视线及钳捕、FIDA 自然补充开启及桶交互、蟹连续受击寻路和速度、跨日睡眠/时间回拨/正常重启。几何测试覆盖实体箱，不能证明每帧模型都不穿岩。当前保存不保证突然断电时区块、实体与 SavedData 三者原子提交，缺失可见实体时保守保留占用。缺乏第三方模组中途改写区块的实机结果。下一阶段 M 4 A 尚未实施。

### M 3 文件变更明细

相对 M 2 结束的工作区。原行号对应修改前，新行号对应本阶段交付。未删除或移动原有文件。临时兼容副本、编译缓存和忽略的事务日志不计入源码表。

| 文件 | 行号与操作 |
| --- | --- |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalCreativeTab.java` | 新增 21–22 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalEcology.java` | 原 51 → 51，原 54 → 54，原 70 → 70，新增 72，新增 75，原 80 → 82，原 83 → 85 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalGuide.java` | 原 192 → 192 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalSpawning.java` | 原 40 → 40，原 70 → 70–72，新增 116，原 178 → 181，新增 200–204，原 205 → 213，新增 257，原 254–255 → 263，新增 265–277 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalSpecies.java` | 原 70 → 70，原 82 → 82–83 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalTongsItem.java` | 原 59 → 59 |
| `src/main/java/com/flavor_immersed_daily_mari/CollectionEvents.java` | 新增 75 |
| `src/main/java/com/flavor_immersed_daily_mari/Mari.java` | 新增 98–102 |
| `src/main/java/com/flavor_immersed_daily_mari/ReefBlock.java` | 新增 1–174 |
| `src/main/java/com/flavor_immersed_daily_mari/ReefLayout.java` | 新增 1–47 |
| `src/main/java/com/flavor_immersed_daily_mari/Reefs.java` | 新增 1–393 |
| `src/main/java/com/flavor_immersed_daily_mari/ShoalWorldgen.java` | 原 157 → 157–164，新增 166 |
| `src/main/resources/assets/flavor_immersed_daily_mari/blockstates/reef_cave.json` | 新增 1–127 |
| `src/main/resources/assets/flavor_immersed_daily_mari/blockstates/reef_rock.json` | 新增 1–127 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/en_us.json` | 新增 2–4 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/zh_cn.json` | 新增 2–4 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_000c.json` | 新增 1–693 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_001.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_101.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_000.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_010c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_011.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_100.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_110c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_111.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_000.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_001.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_010c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_100.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_110.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_111.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_000c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_001.json` | 新增 1–149 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_100c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_101.json` | 新增 1–149 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/flat_000.json` | 新增 1–149 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/flat_100.json` | 新增 1–149 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/honeycomb_000c.json` | 新增 1–897 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/isolated_000.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_000.json` | 新增 1–353 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_001.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_100.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_000.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_010.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_100.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_110c.json` | 新增 1–693 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_000.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_100.json` | 新增 1–149 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_101.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_000.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_010c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_100.json` | 新增 1–217 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_110c.json` | 新增 1–625 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/twin_peak_000.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/twin_peak_100.json` | 新增 1–285 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/item/reef_cave.json` | 新增 1–3 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/item/reef_rock.json` | 新增 1–3 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/blue_swimming_crab.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/brown_crab.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/coconut_crab.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/fiddler_crab.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/hairy_crab.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/hermit_crab.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/horse_dung_urchin.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/japanese_mantis_shrimp.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/japanese_spiny_lobster.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/king_crab.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/lobster.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/long_spined_urchin.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/mud_crab.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/ornate_spiny_lobster.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/pacific_abalone.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/peacock_mantis_shrimp.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/purple_sea_urchin.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/red_sea_urchin.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/slate_pencil_urchin.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/slipper_lobster.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/snow_crab.json` | 新增 5 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/swimming_crab.json` | 新增 6 |
| `src/main/resources/data/flavor_immersed_daily_mari/coastal_species/variegated_abalone.json` | 新增 5 |
| `src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json` | 新增 1–7 |
| `tools/content/generate.py` | 新增 14，新增 253 |
| `tools/content/reef.py` | 新增 1–133 |
| `tools/content/test_shoal_baseline.py` | 新增 85–114 |
| `art/reef/arch.bbmodel` | 新增 1–1218 |
| `art/reef/cavern.bbmodel` | 新增 1–2514 |
| `art/reef/cluster.bbmodel` | 新增 1–2154 |
| `art/reef/fissure.bbmodel` | 新增 1–1650 |
| `art/reef/flat.bbmodel` | 新增 1–354 |
| `art/reef/honeycomb.bbmodel` | 新增 1–1002 |
| `art/reef/isolated.bbmodel` | 新增 1–354 |
| `art/reef/layered.bbmodel` | 新增 1–858 |
| `art/reef/preview.html` | 新增 1–66 |
| `art/reef/ring.bbmodel` | 新增 1–1434 |
| `art/reef/sloped.bbmodel` | 新增 1–786 |
| `art/reef/tidal_pool.bbmodel` | 新增 1–1794 |
| `art/reef/twin_peak.bbmodel` | 新增 1–642 |
| `REEF_STRUCTURE_MANIFEST.json` | 新增 1–2047 |
| `REEF_CAPTURE_MAPPING.json` | 新增 1–228 |
| `SHOAL_SPECIES_MATRIX.json` | 新增 1–1770 |
| `tools/shoreline/BurrowTest.java` | 新增 20–79，新增 81 |
| `SHOAL_HANDOFF.md` | 修改 5，新增 156–283 |

### M 3 礁石贴图调整

依据参考图的六种暖灰褐色生成三组原生 16×16 石纹及对应苔藓变体。苔藓每张 19 像素，仅分配给部分向上表面。侧壁、底面及穴底保留石纹。取代上文的原版材料方案。[离线预览](art/reef/preview.html) 与 12 份工程同步。事务 dc7623efeaef4d39。对照调整前的 39 个模型与 12 份工程，剔除贴图索引后所有元素完全一致。6 项测试、生成器零差异和 processResources 通过。未启动游戏，无文件移动或删除。

| 文件 | 行号与操作 |
| --- | --- |
| `tools/content/reef.py` | 原 3 → 3，删除原 12，原 14–15 → 13–41，原 74 → 100，原 76 → 102–105，原 84 → 113，原 86 → 115，删除原 133 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_stone_0.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_stone_1.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_stone_2.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_moss_0.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_moss_1.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/block/reef_moss_2.png` | 新增 16×16 PNG，二进制无行号 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/isolated_000.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 203 → 203，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `art/reef/isolated.bbmodel` | 原 61 → 61，原 132 → 132，原 203 → 203，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 306 → 306，原 308–309 → 308–309，原 314 → 314，原 316–317 → 316–317，原 322 → 322，原 324–325 → 324–325，原 330 → 330，原 332–333 → 332–333，原 338 → 338，原 340–341 → 340–341，原 346 → 346，原 348–349 → 348–349 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/flat_000.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/flat_100.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144 |
| `art/reef/flat.bbmodel` | 原 61 → 61，原 132 → 132，原 203 → 203，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 306 → 306，原 308–309 → 308–309，原 314 → 314，原 316–317 → 316–317，原 322 → 322，原 324–325 → 324–325，原 330 → 330，原 332–333 → 332–333，原 338 → 338，原 340–341 → 340–341，原 346 → 346，原 348–349 → 348–349 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/twin_peak_000.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/twin_peak_100.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 271 → 271 |
| `art/reef/twin_peak.bbmodel` | 原 61 → 61，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 141 → 141，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 309 → 309，原 318 → 318，原 327 → 327，原 336 → 336，原 354 → 354，原 380 → 380，原 389 → 389，原 398 → 398，原 407 → 407，原 425 → 425，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 558 → 558，原 594 → 594，原 596–597 → 596–597，原 602 → 602，原 604–605 → 604–605，原 610 → 610，原 612–613 → 612–613，原 618 → 618，原 620–621 → 620–621，原 626 → 626，原 628–629 → 628–629，原 634 → 634，原 636–637 → 636–637 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_000.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 271 → 271，原 339 → 339 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_100.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/layered_001.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212 |
| `art/reef/layered.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 61 → 61，原 70 → 70，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 141 → 141，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 274 → 274，原 345 → 345，原 380 → 380，原 389 → 389，原 398 → 398，原 407 → 407，原 416 → 416，原 425 → 425，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 558 → 558，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620，原 629 → 629，原 638 → 638，原 664 → 664，原 673 → 673，原 682 → 682，原 691 → 691，原 709 → 709，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 780 → 780，原 810 → 810，原 812–813 → 812–813，原 818 → 818，原 820–821 → 820–821，原 826 → 826，原 828–829 → 828–829，原 834 → 834，原 836–837 → 836–837，原 842 → 842，原 844–845 → 844–845，原 850 → 850，原 852–853 → 852–853 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_000.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 203 → 203，原 271 → 271 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_100.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_101.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135，原 203 → 203，原 271 → 271 |
| `art/reef/sloped.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 70 → 70，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 141 → 141，原 203 → 203，原 274 → 274，原 309 → 309，原 318 → 318，原 327 → 327，原 336 → 336，原 354 → 354，原 416 → 416，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 558 → 558，原 629 → 629，原 700 → 700，原 738 → 738，原 740–741 → 740–741，原 746 → 746，原 748–749 → 748–749，原 754 → 754，原 756–757 → 756–757，原 762 → 762，原 764–765 → 764–765，原 770 → 770，原 772–773 → 772–773，原 778 → 778，原 780–781 → 780–781 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_000c.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135，原 271 → 271，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 371 → 371，原 380 → 380，原 389 → 389，原 398 → 398，原 416 → 416，原 439 → 439，原 448 → 448，原 457 → 457，原 466 → 466，原 484 → 484，原 543 → 543，原 611 → 611 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_001.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/arch_101.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 203 → 203 |
| `art/reef/arch.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 70 → 70，原 132 → 132，原 274 → 274，原 309 → 309，原 318 → 318，原 327 → 327，原 336 → 336，原 354 → 354，原 380 → 380，原 389 → 389，原 398 → 398，原 407 → 407，原 425 → 425，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 558 → 558，原 629 → 629，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 780 → 780，原 842 → 842，原 913 → 913，原 984 → 984，原 1055 → 1055，原 1126 → 1126，原 1170 → 1170，原 1172–1173 → 1172–1173，原 1178 → 1178，原 1180–1181 → 1180–1181，原 1186 → 1186，原 1188–1189 → 1188–1189，原 1194 → 1194，原 1196–1197 → 1196–1197，原 1202 → 1202，原 1204–1205 → 1204–1205，原 1210 → 1210，原 1212–1213 → 1212–1213 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_000.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 203 → 203，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_100.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_010c.json` | 原 3–9 → 3–9，原 67 → 67，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 407 → 407，原 475 → 475，原 543 → 543，原 575 → 575，原 584 → 584，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_110c.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 135 → 135，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 339 → 339，原 407 → 407，原 475 → 475，原 507 → 507，原 516 → 516，原 525 → 525，原 534 → 534，原 552 → 552，原 575 → 575，原 584 → 584，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_011.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cavern_111.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `art/reef/cavern.bbmodel` | 原 61 → 61，原 132 → 132，原 203 → 203，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 345 → 345，原 416 → 416，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 522 → 522，原 531 → 531，原 540 → 540，原 549 → 549，原 567 → 567，原 629 → 629，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 780 → 780，原 806 → 806，原 815 → 815，原 824 → 824，原 833 → 833，原 851 → 851，原 877 → 877，原 886 → 886，原 895 → 895，原 904 → 904，原 922 → 922，原 984 → 984，原 1055 → 1055，原 1126 → 1126，原 1161 → 1161，原 1170 → 1170，原 1179 → 1179，原 1188 → 1188，原 1197 → 1197，原 1206 → 1206，原 1268 → 1268，原 1303 → 1303，原 1312 → 1312，原 1321 → 1321，原 1330 → 1330，原 1339 → 1339，原 1348 → 1348，原 1374 → 1374，原 1383 → 1383，原 1392 → 1392，原 1401 → 1401，原 1419 → 1419，原 1445 → 1445，原 1454 → 1454，原 1463 → 1463，原 1472 → 1472，原 1490 → 1490，原 1552 → 1552，原 1623 → 1623，原 1694 → 1694，原 1729 → 1729，原 1738 → 1738，原 1747 → 1747，原 1756 → 1756，原 1774 → 1774，原 1800 → 1800，原 1809 → 1809，原 1818 → 1818，原 1827 → 1827，原 1836 → 1836，原 1845 → 1845，原 1907 → 1907，原 1978 → 1978，原 2013 → 2013，原 2022 → 2022，原 2031 → 2031，原 2040 → 2040，原 2058 → 2058，原 2084 → 2084，原 2093 → 2093，原 2102 → 2102，原 2111 → 2111，原 2129 → 2129，原 2191 → 2191，原 2226 → 2226，原 2235 → 2235，原 2244 → 2244，原 2253 → 2253，原 2271 → 2271，原 2297 → 2297，原 2306 → 2306，原 2315 → 2315，原 2324 → 2324，原 2342 → 2342，原 2368 → 2368，原 2377 → 2377，原 2386 → 2386，原 2395 → 2395，原 2413 → 2413，原 2466 → 2466，原 2468–2469 → 2468–2469，原 2474 → 2474，原 2476–2477 → 2476–2477，原 2482 → 2482，原 2484–2485 → 2484–2485，原 2490 → 2490，原 2492–2493 → 2492–2493，原 2498 → 2498，原 2500–2501 → 2500–2501，原 2506 → 2506，原 2508–2509 → 2508–2509 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/honeycomb_000c.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 475 → 475，原 543 → 543，原 575 → 575，原 584 → 584，原 593 → 593，原 602 → 602，原 620 → 620，原 643 → 643，原 652 → 652，原 661 → 661，原 670 → 670，原 688 → 688，原 711 → 711，原 720 → 720，原 729 → 729，原 738 → 738，原 756 → 756，原 815 → 815 |
| `art/reef/honeycomb.bbmodel` | 原 61 → 61，原 132 → 132，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 309 → 309，原 318 → 318，原 327 → 327，原 336 → 336，原 354 → 354，原 487 → 487，原 558 → 558，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620，原 638 → 638，原 664 → 664，原 673 → 673，原 682 → 682，原 691 → 691，原 709 → 709，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 780 → 780，原 842 → 842，原 954 → 954，原 956–957 → 956–957，原 962 → 962，原 964–965 → 964–965，原 970 → 970，原 972–973 → 972–973，原 978 → 978，原 980–981 → 980–981，原 986 → 986，原 988–989 → 988–989，原 994 → 994，原 996–997 → 996–997 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_000c.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 135 → 135，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 339 → 339，原 407 → 407，原 475 → 475，原 507 → 507，原 516 → 516，原 525 → 525，原 534 → 534，原 552 → 552，原 575 → 575，原 584 → 584，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_100c.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 135 → 135，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 271 → 271，原 339 → 339，原 407 → 407，原 439 → 439，原 448 → 448，原 457 → 457，原 466 → 466，原 484 → 484，原 507 → 507，原 516 → 516，原 525 → 525，原 534 → 534，原 552 → 552，原 575 → 575，原 584 → 584，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_001.json` | 原 3–9 → 3–9，原 67 → 67，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/fissure_101.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144 |
| `art/reef/fissure.bbmodel` | 原 61 → 61，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 132 → 132，原 141 → 141，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 283 → 283，原 345 → 345，原 416 → 416，原 487 → 487，原 522 → 522，原 531 → 531，原 540 → 540，原 549 → 549，原 567 → 567，原 593 → 593，原 602 → 602，原 611 → 611，原 620 → 620，原 629 → 629，原 638 → 638，原 664 → 664，原 673 → 673，原 682 → 682，原 691 → 691，原 709 → 709，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 771 → 771，原 780 → 780，原 806 → 806，原 815 → 815，原 824 → 824，原 833 → 833，原 851 → 851，原 913 → 913，原 984 → 984，原 1055 → 1055，原 1090 → 1090，原 1099 → 1099，原 1108 → 1108，原 1117 → 1117，原 1135 → 1135，原 1161 → 1161，原 1170 → 1170，原 1179 → 1179，原 1188 → 1188，原 1206 → 1206，原 1232 → 1232，原 1241 → 1241，原 1250 → 1250，原 1259 → 1259，原 1268 → 1268，原 1277 → 1277，原 1339 → 1339，原 1374 → 1374，原 1383 → 1383，原 1392 → 1392，原 1401 → 1401，原 1419 → 1419，原 1445 → 1445，原 1454 → 1454，原 1463 → 1463，原 1472 → 1472，原 1490 → 1490，原 1516 → 1516，原 1525 → 1525，原 1534 → 1534，原 1543 → 1543，原 1561 → 1561，原 1602 → 1602，原 1604–1605 → 1604–1605，原 1610 → 1610，原 1612–1613 → 1612–1613，原 1618 → 1618，原 1620–1621 → 1620–1621，原 1626 → 1626，原 1628–1629 → 1628–1629，原 1634 → 1634，原 1636–1637 → 1636–1637，原 1642 → 1642，原 1644–1645 → 1644–1645 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_000.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_100.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_010.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/ring_110c.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 271 → 271，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 371 → 371，原 380 → 380，原 389 → 389，原 398 → 398，原 416 → 416，原 439 → 439，原 448 → 448，原 457 → 457，原 466 → 466，原 484 → 484，原 543 → 543，原 611 → 611 |
| `art/reef/ring.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 61 → 61，原 70 → 70，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 141 → 141，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 274 → 274，原 283 → 283，原 309 → 309，原 318 → 318，原 327 → 327，原 336 → 336，原 354 → 354，原 416 → 416，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 487 → 487，原 496 → 496，原 522 → 522，原 531 → 531，原 540 → 540，原 549 → 549，原 567 → 567，原 629 → 629，原 664 → 664，原 673 → 673，原 682 → 682，原 691 → 691，原 700 → 700，原 709 → 709，原 913 → 913，原 948 → 948，原 957 → 957，原 966 → 966，原 975 → 975，原 993 → 993，原 1019 → 1019，原 1028 → 1028，原 1037 → 1037，原 1046 → 1046，原 1064 → 1064，原 1090 → 1090，原 1099 → 1099，原 1108 → 1108，原 1117 → 1117，原 1135 → 1135，原 1197 → 1197，原 1268 → 1268，原 1386 → 1386，原 1388–1389 → 1388–1389，原 1394 → 1394，原 1396–1397 → 1396–1397，原 1402 → 1402，原 1404–1405 → 1404–1405，原 1410 → 1410，原 1412–1413 → 1412–1413，原 1418 → 1418，原 1420–1421 → 1420–1421，原 1426 → 1426，原 1428–1429 → 1428–1429 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_000.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 99 → 99，原 108 → 108，原 117 → 117，原 126 → 126，原 144 → 144，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_100.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 67 → 67，原 76 → 76，原 135 → 135，原 203 → 203 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_010c.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 203 → 203，原 271 → 271，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 371 → 371，原 380 → 380，原 389 → 389，原 398 → 398，原 416 → 416，原 439 → 439，原 448 → 448，原 457 → 457，原 466 → 466，原 484 → 484，原 543 → 543 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/tidal_pool_110c.json` | 原 3–9 → 3–9，原 67 → 67，原 203 → 203，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 371 → 371，原 380 → 380，原 389 → 389，原 398 → 398，原 416 → 416，原 475 → 475，原 543 → 543 |
| `art/reef/tidal_pool.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 61 → 61，原 70 → 70，原 96 → 96，原 105 → 105，原 114 → 114，原 123 → 123，原 141 → 141，原 203 → 203，原 238 → 238，原 247 → 247，原 256 → 256，原 265 → 265，原 274 → 274，原 283 → 283，原 345 → 345，原 416 → 416，原 451 → 451，原 460 → 460，原 469 → 469，原 478 → 478，原 496 → 496，原 629 → 629，原 700 → 700，原 735 → 735，原 744 → 744，原 753 → 753，原 762 → 762，原 780 → 780，原 806 → 806，原 815 → 815，原 824 → 824，原 833 → 833，原 851 → 851，原 877 → 877，原 886 → 886，原 895 → 895，原 904 → 904，原 922 → 922，原 984 → 984，原 1126 → 1126，原 1268 → 1268，原 1303 → 1303，原 1312 → 1312，原 1321 → 1321，原 1330 → 1330，原 1348 → 1348，原 1374 → 1374，原 1383 → 1383，原 1392 → 1392，原 1401 → 1401，原 1419 → 1419，原 1445 → 1445，原 1454 → 1454，原 1463 → 1463，原 1472 → 1472，原 1490 → 1490，原 1552 → 1552，原 1623 → 1623，原 1746 → 1746，原 1748–1749 → 1748–1749，原 1754 → 1754，原 1756–1757 → 1756–1757，原 1762 → 1762，原 1764–1765 → 1764–1765，原 1770 → 1770，原 1772–1773 → 1772–1773，原 1778 → 1778，原 1780–1781 → 1780–1781，原 1786 → 1786，原 1788–1789 → 1788–1789 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_000.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135，原 203 → 203，原 271 → 271 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_100.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 203 → 203，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_010c.json` | 原 3–9 → 3–9，原 67 → 67，原 203 → 203，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280，原 303 → 303，原 312 → 312，原 321 → 321，原 330 → 330，原 348 → 348，原 371 → 371，原 380 → 380，原 389 → 389，原 398 → 398，原 416 → 416，原 475 → 475，原 543 → 543 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_110.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_001.json` | 原 3–9 → 3–9，原 31 → 31，原 40 → 40，原 49 → 49，原 58 → 58，原 76 → 76，原 135 → 135，原 203 → 203，原 271 → 271 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/cluster_111.json` | 原 3–9 → 3–9，原 67 → 67，原 135 → 135，原 167 → 167，原 176 → 176，原 185 → 185，原 194 → 194，原 212 → 212，原 235 → 235，原 244 → 244，原 253 → 253，原 262 → 262，原 280 → 280 |
| `art/reef/cluster.bbmodel` | 原 25 → 25，原 34 → 34，原 43 → 43，原 52 → 52，原 70 → 70，原 132 → 132，原 203 → 203，原 274 → 274，原 345 → 345，原 416 → 416，原 487 → 487，原 522 → 522，原 531 → 531，原 540 → 540，原 549 → 549，原 567 → 567，原 629 → 629，原 771 → 771，原 806 → 806，原 815 → 815，原 824 → 824，原 833 → 833，原 851 → 851，原 877 → 877，原 886 → 886，原 895 → 895，原 904 → 904，原 922 → 922，原 948 → 948，原 957 → 957，原 966 → 966，原 975 → 975，原 993 → 993，原 1055 → 1055，原 1126 → 1126，原 1268 → 1268，原 1339 → 1339，原 1374 → 1374，原 1383 → 1383，原 1392 → 1392，原 1401 → 1401，原 1419 → 1419，原 1445 → 1445，原 1454 → 1454，原 1463 → 1463，原 1472 → 1472，原 1490 → 1490，原 1516 → 1516，原 1525 → 1525，原 1534 → 1534，原 1543 → 1543，原 1561 → 1561，原 1623 → 1623，原 1694 → 1694，原 1765 → 1765，原 1836 → 1836，原 1907 → 1907，原 1942 → 1942，原 1951 → 1951，原 1960 → 1960，原 1969 → 1969，原 1987 → 1987，原 2013 → 2013，原 2022 → 2022，原 2031 → 2031，原 2040 → 2040，原 2058 → 2058，原 2106 → 2106，原 2108–2109 → 2108–2109，原 2114 → 2114，原 2116–2117 → 2116–2117，原 2122 → 2122，原 2124–2125 → 2124–2125，原 2130 → 2130，原 2132–2133 → 2132–2133，原 2138 → 2138，原 2140–2141 → 2140–2141，原 2146 → 2146，原 2148–2149 → 2148–2149 |
| `art/reef/preview.html` | 原 2–14 → 2–14 |
| `SHOAL_HANDOFF.md` | 新增 284–350 |

### M 3 斜坡礁修形

仅 sloped_reef 改为偏左圆峰、陡左缓右的逐像素轮廓，前后收边，保留三成员与原贴图。西侧基块向上延伸至 32 像素，增加生成净空检查。上半部跨格选中、碰撞及后续相邻放置待实机检查。预览增加南立面。21.1.259 增量编译、burrowTest、processResources、6 项 Python 测试及生成器复查通过。事务 c0711995c9564c78。无移动或删除文件。

| 文件 | 变更行段 |
| --- | --- |
| `tools/content/reef.py` | 原 72–73 → 72–96，原 99 → 122，新增 125–134，新增 146–150，新增 159–166 |
| `src/main/java/com/flavor_immersed_daily_mari/ReefBlock.java` | 原 127 → 127–130 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_000.json` | 重生成原 16–278 → 新 16–4834 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_100.json` | 重生成原 16–144 → 新 16–4428 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/block/reef/sloped_101.json` | 重生成原 16–280 → 新 16–1164 |
| `art/reef/sloped.bbmodel` | 重生成原 21–734 → 新 21–11030 |
| `art/reef/preview.html` | 重生成原 7–14 → 新 7–15 |
| `REEF_STRUCTURE_MANIFEST.json` | 重生成原 344–441 → 新 344–1585 |
| `src/main/java/com/flavor_immersed_daily_mari/ReefLayout.java` | 重生成原 15–17 → 新 15–17 |
| `SHOAL_HANDOFF.md` | 新增 351–367 |

## M 4 A 滨海内容

- content/mari_content.json、plants.py、GeneratedPlants 和 ShorePlants 接入 21 个植物方块。采样入口为 ShoalWorldgen.shape 中的 ShorePlants.populate。沙、岩、泥等浅滩地表按 1/10 尝试，其他适宜岸海按 1/55，海平面下最多 5 格。卤蕨、尖叶卤蕨偏暖，宽叶细齿藓限定红树林岸。苔藓只替换白名单裸露地表，跳过方块实体、海藻沙和礁石。自然材料搭建的露天建筑仍需用户验证。蕨和多面藻剪刀单掉落，藻类不发光。
- 9 种单向加工食材不附 FOOD。专用紫菜标签配 c:eggs、净水，pot 150 ticks 和碗。两种原版蕨加卤蕨进入游戏蕨菜标签。凉拌用无序合成，炒菜用 wok 100 ticks。实查 FID CookingRecipe、PotBlockEntity、tomatosaladmaking 及 FIDA garlic_mince、steamed_lobster_pot、braised_prawns。新增四菜均不摆放。注册清单见 content/shore_registry.json。Skill 和开发指南同步，字典添加适生浅滩；其他世界内容模板提供草稿，运行时仍需专门接入。
- 主工程 259 和隔离 219 增量编译、Java 回归通过。生成事务 154385ee5a0c4ed4、003de06db6f340d2、d7519c106a5f4108。实机分布、剪刀、骨粉、设备容器和 JEI 待验收。

## M 4 A-1 美术精修

本轮仅替换 26 张美术资源及对应源网格和预览。无 Java、模型、配方、数值或生态调整。tools/content/shore_v2.py 使用原生网格，保留 art/shore_v2/v1 下全部首版。目录更名后旧 pixel-art 启动器路径失效，直接加载项目内 pixel_skill 库完成编译和验证。未训练模型。首版脚本不用于覆盖第二版。

| reality_reference 实看图片 | 映射与画面依据 |
| --- | --- |
| green_tide_algae.jpg | 浒苔及原料。细丝长而疏松，根部缠绕，低饱和橄榄绿。 |
| sea_lettuce.jpg | 石莼及原料。薄片扇形展开，边缘明亮翻卷，暗绿折痕。 |
| laver.jpg | 紫菜及原料。叶基近黑，紫红半透明膜边分叉，重叠加深。 |
| seaweed_egg_drop_soup.jpg | 左侧浅金蛋花，右侧深紫菜片，中心葱绿。复用 FIDA fish_maw_tofu_soup 碗。 |
| stir_fried_fern_with_pork.jpg | 横向绿茎穿插焦褐肉片。炒肉及蒜蓉菜沿用 FIDA stir_fried_clams 盘。 |

- [成品](content/art/shore_contact.png)、[首版对照及附着模拟](art/shore_v2/comparison.html)、[苔藓平铺](art/shore_v2/moss.png)、[FID/FIDA 来源](art/shore_v2/references.png)。三种苔藓无明显断缝，5×5 可见原版周期，不改宽叶细齿藓。三张地毯复用对应纹理。海滨铁角蕨与凉拌蕨菜未变。藻类复用原版地衣 12 条面条件，蕨用 cross。CSS 投影不代表实机水色、接缝或遮挡。
- 事务 65b6dc9169c449f9，仅 26 PNG。31 张 16×16 源图与发布资源一致，九种生鲜食材透明轮廓各异。8 项测试及 processResources 通过，生成器复查零差异。未启动游戏、未进入 M 4 B。

### M 4 A 和 M 4 A-1 合并文件明细

相对 M 3 结束时的工作区，列出最终行段。第二轮修改范围为 shore_v2.py、art/shore_v2、贴图源与对应 editable、来源记录、联系表和同名生成 PNG。首轮新增内容列在同一表。没有移动或删除原文件。忽略的构建缓存和事务备份除外。

| 文件 | 行段或二进制操作 |
| --- | --- |
| `.agents/skills/mari-content-expansion/SKILL.md` | 原 13 → 13，新增 61–67 |
| `.agents/skills/mari-content-expansion/templates/biome.json` | 新增 1–11 |
| `.agents/skills/mari-content-expansion/templates/multiblock.json` | 新增 1–27 |
| `.agents/skills/mari-content-expansion/templates/plant.json` | 新增 1–7 |
| `.agents/skills/mari-content-expansion/templates/species.json` | 新增 4 |
| `.agents/skills/mari-content-expansion/templates/terrain.json` | 新增 1–8 |
| `AGENTS.md` | 新增 19–22 |
| `art/shore_v2/comparison.html` | 新增 1–247 |
| `art/shore_v2/moss.png` | 新增 PNG |
| `art/shore_v2/references.png` | 新增 PNG |
| `art/shore_v2/v1/agar_seaweed.png` | 新增 PNG |
| `art/shore_v2/v1/brown_bubble_algae.png` | 新增 PNG |
| `art/shore_v2/v1/chondrus.png` | 新增 PNG |
| `art/shore_v2/v1/cold_fern_salad.png` | 新增 PNG |
| `art/shore_v2/v1/coralline_algae.png` | 新增 PNG |
| `art/shore_v2/v1/dune_moss_block.png` | 新增 PNG |
| `art/shore_v2/v1/feather_algae.png` | 新增 PNG |
| `art/shore_v2/v1/funori.png` | 新增 PNG |
| `art/shore_v2/v1/garlic_fern.png` | 新增 PNG |
| `art/shore_v2/v1/golden_leather_fern.png` | 新增 PNG |
| `art/shore_v2/v1/green_laver.png` | 新增 PNG |
| `art/shore_v2/v1/green_tide_algae.png` | 新增 PNG |
| `art/shore_v2/v1/laver.png` | 新增 PNG |
| `art/shore_v2/v1/mangrove_fern.png` | 新增 PNG |
| `art/shore_v2/v1/maritime_moss_block.png` | 新增 PNG |
| `art/shore_v2/v1/petalonia.png` | 新增 PNG |
| `art/shore_v2/v1/raw_agar_seaweed.png` | 新增 PNG |
| `art/shore_v2/v1/raw_chondrus.png` | 新增 PNG |
| `art/shore_v2/v1/raw_funori.png` | 新增 PNG |
| `art/shore_v2/v1/raw_green_laver.png` | 新增 PNG |
| `art/shore_v2/v1/raw_green_tide_algae.png` | 新增 PNG |
| `art/shore_v2/v1/raw_laver.png` | 新增 PNG |
| `art/shore_v2/v1/raw_petalonia.png` | 新增 PNG |
| `art/shore_v2/v1/raw_sea_lettuce.png` | 新增 PNG |
| `art/shore_v2/v1/raw_thunberg_sargassum.png` | 新增 PNG |
| `art/shore_v2/v1/salt_marsh_moss_block.png` | 新增 PNG |
| `art/shore_v2/v1/sea_lettuce.png` | 新增 PNG |
| `art/shore_v2/v1/sea_spleenwort.png` | 新增 PNG |
| `art/shore_v2/v1/seaweed_egg_drop_soup.png` | 新增 PNG |
| `art/shore_v2/v1/sources.json` | 新增 1–1446 |
| `art/shore_v2/v1/stir_fried_fern_with_pork.png` | 新增 PNG |
| `art/shore_v2/v1/thunberg_sargassum.png` | 新增 PNG |
| `content/art/agar_seaweed.png` | 新增 PNG |
| `content/art/brown_bubble_algae.png` | 新增 PNG |
| `content/art/chondrus.png` | 新增 PNG |
| `content/art/cold_fern_salad.png` | 新增 PNG |
| `content/art/coralline_algae.png` | 新增 PNG |
| `content/art/dune_moss_block.png` | 新增 PNG |
| `content/art/editable/agar_seaweed/grid.json` | 新增 1–309 |
| `content/art/editable/agar_seaweed/palette.png` | 新增 PNG |
| `content/art/editable/agar_seaweed/preview_8x.png` | 新增 PNG |
| `content/art/editable/agar_seaweed/request.json` | 新增 1–95 |
| `content/art/editable/agar_seaweed/validation.json` | 新增 1–30 |
| `content/art/editable/brown_bubble_algae/grid.json` | 新增 1–309 |
| `content/art/editable/brown_bubble_algae/palette.png` | 新增 PNG |
| `content/art/editable/brown_bubble_algae/preview_8x.png` | 新增 PNG |
| `content/art/editable/brown_bubble_algae/request.json` | 新增 1–95 |
| `content/art/editable/brown_bubble_algae/validation.json` | 新增 1–30 |
| `content/art/editable/chondrus/grid.json` | 新增 1–308 |
| `content/art/editable/chondrus/palette.png` | 新增 PNG |
| `content/art/editable/chondrus/preview_8x.png` | 新增 PNG |
| `content/art/editable/chondrus/request.json` | 新增 1–94 |
| `content/art/editable/chondrus/validation.json` | 新增 1–29 |
| `content/art/editable/cold_fern_salad/grid.json` | 新增 1–333 |
| `content/art/editable/cold_fern_salad/palette.png` | 新增 PNG |
| `content/art/editable/cold_fern_salad/preview_8x.png` | 新增 PNG |
| `content/art/editable/cold_fern_salad/request.json` | 新增 1–119 |
| `content/art/editable/cold_fern_salad/validation.json` | 新增 1–54 |
| `content/art/editable/coralline_algae/grid.json` | 新增 1–308 |
| `content/art/editable/coralline_algae/palette.png` | 新增 PNG |
| `content/art/editable/coralline_algae/preview_8x.png` | 新增 PNG |
| `content/art/editable/coralline_algae/request.json` | 新增 1–94 |
| `content/art/editable/coralline_algae/validation.json` | 新增 1–29 |
| `content/art/editable/dune_moss_block/grid.json` | 新增 1–311 |
| `content/art/editable/dune_moss_block/palette.png` | 新增 PNG |
| `content/art/editable/dune_moss_block/preview_8x.png` | 新增 PNG |
| `content/art/editable/dune_moss_block/request.json` | 新增 1–97 |
| `content/art/editable/dune_moss_block/validation.json` | 新增 1–35 |
| `content/art/editable/feather_algae/grid.json` | 新增 1–309 |
| `content/art/editable/feather_algae/palette.png` | 新增 PNG |
| `content/art/editable/feather_algae/preview_8x.png` | 新增 PNG |
| `content/art/editable/feather_algae/request.json` | 新增 1–95 |
| `content/art/editable/feather_algae/validation.json` | 新增 1–30 |
| `content/art/editable/funori/grid.json` | 新增 1–308 |
| `content/art/editable/funori/palette.png` | 新增 PNG |
| `content/art/editable/funori/preview_8x.png` | 新增 PNG |
| `content/art/editable/funori/request.json` | 新增 1–94 |
| `content/art/editable/funori/validation.json` | 新增 1–29 |
| `content/art/editable/garlic_fern/grid.json` | 新增 1–326 |
| `content/art/editable/garlic_fern/palette.png` | 新增 PNG |
| `content/art/editable/garlic_fern/preview_8x.png` | 新增 PNG |
| `content/art/editable/garlic_fern/request.json` | 新增 1–112 |
| `content/art/editable/garlic_fern/validation.json` | 新增 1–47 |
| `content/art/editable/golden_leather_fern/grid.json` | 新增 1–309 |
| `content/art/editable/golden_leather_fern/palette.png` | 新增 PNG |
| `content/art/editable/golden_leather_fern/preview_8x.png` | 新增 PNG |
| `content/art/editable/golden_leather_fern/request.json` | 新增 1–95 |
| `content/art/editable/golden_leather_fern/validation.json` | 新增 1–30 |
| `content/art/editable/green_laver/grid.json` | 新增 1–309 |
| `content/art/editable/green_laver/palette.png` | 新增 PNG |
| `content/art/editable/green_laver/preview_8x.png` | 新增 PNG |
| `content/art/editable/green_laver/request.json` | 新增 1–95 |
| `content/art/editable/green_laver/validation.json` | 新增 1–30 |
| `content/art/editable/green_tide_algae/grid.json` | 新增 1–308 |
| `content/art/editable/green_tide_algae/palette.png` | 新增 PNG |
| `content/art/editable/green_tide_algae/preview_8x.png` | 新增 PNG |
| `content/art/editable/green_tide_algae/request.json` | 新增 1–94 |
| `content/art/editable/green_tide_algae/validation.json` | 新增 1–29 |
| `content/art/editable/laver/grid.json` | 新增 1–309 |
| `content/art/editable/laver/palette.png` | 新增 PNG |
| `content/art/editable/laver/preview_8x.png` | 新增 PNG |
| `content/art/editable/laver/request.json` | 新增 1–95 |
| `content/art/editable/laver/validation.json` | 新增 1–30 |
| `content/art/editable/mangrove_fern/grid.json` | 新增 1–311 |
| `content/art/editable/mangrove_fern/palette.png` | 新增 PNG |
| `content/art/editable/mangrove_fern/preview_8x.png` | 新增 PNG |
| `content/art/editable/mangrove_fern/request.json` | 新增 1–97 |
| `content/art/editable/mangrove_fern/validation.json` | 新增 1–32 |
| `content/art/editable/maritime_moss_block/grid.json` | 新增 1–311 |
| `content/art/editable/maritime_moss_block/palette.png` | 新增 PNG |
| `content/art/editable/maritime_moss_block/preview_8x.png` | 新增 PNG |
| `content/art/editable/maritime_moss_block/request.json` | 新增 1–97 |
| `content/art/editable/maritime_moss_block/validation.json` | 新增 1–35 |
| `content/art/editable/petalonia/grid.json` | 新增 1–308 |
| `content/art/editable/petalonia/palette.png` | 新增 PNG |
| `content/art/editable/petalonia/preview_8x.png` | 新增 PNG |
| `content/art/editable/petalonia/request.json` | 新增 1–94 |
| `content/art/editable/petalonia/validation.json` | 新增 1–29 |
| `content/art/editable/raw_agar_seaweed/grid.json` | 新增 1–309 |
| `content/art/editable/raw_agar_seaweed/palette.png` | 新增 PNG |
| `content/art/editable/raw_agar_seaweed/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_agar_seaweed/request.json` | 新增 1–95 |
| `content/art/editable/raw_agar_seaweed/validation.json` | 新增 1–30 |
| `content/art/editable/raw_chondrus/grid.json` | 新增 1–308 |
| `content/art/editable/raw_chondrus/palette.png` | 新增 PNG |
| `content/art/editable/raw_chondrus/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_chondrus/request.json` | 新增 1–94 |
| `content/art/editable/raw_chondrus/validation.json` | 新增 1–29 |
| `content/art/editable/raw_funori/grid.json` | 新增 1–308 |
| `content/art/editable/raw_funori/palette.png` | 新增 PNG |
| `content/art/editable/raw_funori/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_funori/request.json` | 新增 1–94 |
| `content/art/editable/raw_funori/validation.json` | 新增 1–29 |
| `content/art/editable/raw_green_laver/grid.json` | 新增 1–309 |
| `content/art/editable/raw_green_laver/palette.png` | 新增 PNG |
| `content/art/editable/raw_green_laver/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_green_laver/request.json` | 新增 1–95 |
| `content/art/editable/raw_green_laver/validation.json` | 新增 1–26 |
| `content/art/editable/raw_green_tide_algae/grid.json` | 新增 1–308 |
| `content/art/editable/raw_green_tide_algae/palette.png` | 新增 PNG |
| `content/art/editable/raw_green_tide_algae/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_green_tide_algae/request.json` | 新增 1–94 |
| `content/art/editable/raw_green_tide_algae/validation.json` | 新增 1–25 |
| `content/art/editable/raw_laver/grid.json` | 新增 1–309 |
| `content/art/editable/raw_laver/palette.png` | 新增 PNG |
| `content/art/editable/raw_laver/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_laver/request.json` | 新增 1–95 |
| `content/art/editable/raw_laver/validation.json` | 新增 1–26 |
| `content/art/editable/raw_petalonia/grid.json` | 新增 1–308 |
| `content/art/editable/raw_petalonia/palette.png` | 新增 PNG |
| `content/art/editable/raw_petalonia/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_petalonia/request.json` | 新增 1–94 |
| `content/art/editable/raw_petalonia/validation.json` | 新增 1–29 |
| `content/art/editable/raw_sea_lettuce/grid.json` | 新增 1–309 |
| `content/art/editable/raw_sea_lettuce/palette.png` | 新增 PNG |
| `content/art/editable/raw_sea_lettuce/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_sea_lettuce/request.json` | 新增 1–95 |
| `content/art/editable/raw_sea_lettuce/validation.json` | 新增 1–26 |
| `content/art/editable/raw_thunberg_sargassum/grid.json` | 新增 1–309 |
| `content/art/editable/raw_thunberg_sargassum/palette.png` | 新增 PNG |
| `content/art/editable/raw_thunberg_sargassum/preview_8x.png` | 新增 PNG |
| `content/art/editable/raw_thunberg_sargassum/request.json` | 新增 1–95 |
| `content/art/editable/raw_thunberg_sargassum/validation.json` | 新增 1–30 |
| `content/art/editable/salt_marsh_moss_block/grid.json` | 新增 1–311 |
| `content/art/editable/salt_marsh_moss_block/palette.png` | 新增 PNG |
| `content/art/editable/salt_marsh_moss_block/preview_8x.png` | 新增 PNG |
| `content/art/editable/salt_marsh_moss_block/request.json` | 新增 1–97 |
| `content/art/editable/salt_marsh_moss_block/validation.json` | 新增 1–35 |
| `content/art/editable/sea_lettuce/grid.json` | 新增 1–309 |
| `content/art/editable/sea_lettuce/palette.png` | 新增 PNG |
| `content/art/editable/sea_lettuce/preview_8x.png` | 新增 PNG |
| `content/art/editable/sea_lettuce/request.json` | 新增 1–95 |
| `content/art/editable/sea_lettuce/validation.json` | 新增 1–30 |
| `content/art/editable/sea_spleenwort/grid.json` | 新增 1–311 |
| `content/art/editable/sea_spleenwort/palette.png` | 新增 PNG |
| `content/art/editable/sea_spleenwort/preview_8x.png` | 新增 PNG |
| `content/art/editable/sea_spleenwort/request.json` | 新增 1–97 |
| `content/art/editable/sea_spleenwort/validation.json` | 新增 1–32 |
| `content/art/editable/seaweed_egg_drop_soup/grid.json` | 新增 1–320 |
| `content/art/editable/seaweed_egg_drop_soup/palette.png` | 新增 PNG |
| `content/art/editable/seaweed_egg_drop_soup/preview_8x.png` | 新增 PNG |
| `content/art/editable/seaweed_egg_drop_soup/request.json` | 新增 1–106 |
| `content/art/editable/seaweed_egg_drop_soup/validation.json` | 新增 1–37 |
| `content/art/editable/stir_fried_fern_with_pork/grid.json` | 新增 1–329 |
| `content/art/editable/stir_fried_fern_with_pork/palette.png` | 新增 PNG |
| `content/art/editable/stir_fried_fern_with_pork/preview_8x.png` | 新增 PNG |
| `content/art/editable/stir_fried_fern_with_pork/request.json` | 新增 1–115 |
| `content/art/editable/stir_fried_fern_with_pork/validation.json` | 新增 1–50 |
| `content/art/editable/thunberg_sargassum/grid.json` | 新增 1–309 |
| `content/art/editable/thunberg_sargassum/palette.png` | 新增 PNG |
| `content/art/editable/thunberg_sargassum/preview_8x.png` | 新增 PNG |
| `content/art/editable/thunberg_sargassum/request.json` | 新增 1–95 |
| `content/art/editable/thunberg_sargassum/validation.json` | 新增 1–30 |
| `content/art/feather_algae.png` | 新增 PNG |
| `content/art/funori.png` | 新增 PNG |
| `content/art/garlic_fern.png` | 新增 PNG |
| `content/art/golden_leather_fern.png` | 新增 PNG |
| `content/art/green_laver.png` | 新增 PNG |
| `content/art/green_tide_algae.png` | 新增 PNG |
| `content/art/laver.png` | 新增 PNG |
| `content/art/mangrove_fern.png` | 新增 PNG |
| `content/art/maritime_moss_block.png` | 新增 PNG |
| `content/art/petalonia.png` | 新增 PNG |
| `content/art/raw_agar_seaweed.png` | 新增 PNG |
| `content/art/raw_chondrus.png` | 新增 PNG |
| `content/art/raw_funori.png` | 新增 PNG |
| `content/art/raw_green_laver.png` | 新增 PNG |
| `content/art/raw_green_tide_algae.png` | 新增 PNG |
| `content/art/raw_laver.png` | 新增 PNG |
| `content/art/raw_petalonia.png` | 新增 PNG |
| `content/art/raw_sea_lettuce.png` | 新增 PNG |
| `content/art/raw_thunberg_sargassum.png` | 新增 PNG |
| `content/art/salt_marsh_moss_block.png` | 新增 PNG |
| `content/art/sea_lettuce.png` | 新增 PNG |
| `content/art/sea_spleenwort.png` | 新增 PNG |
| `content/art/seaweed_egg_drop_soup.png` | 新增 PNG |
| `content/art/shore_contact.png` | 新增 PNG |
| `content/art/shore_sources.json` | 新增 1–1428 |
| `content/art/stir_fried_fern_with_pork.png` | 新增 PNG |
| `content/art/thunberg_sargassum.png` | 新增 PNG |
| `content/generated_files.json` | 新增 3–4，新增 7，新增 9，新增 11，新增 13–19，新增 21–22，新增 24–28，新增 31–32，新增 52–59，新增 70–80，新增 82–83，新增 102，新增 104，新增 115，新增 117，新增 122，新增 124，新增 126–128，新增 132–133，新增 138–140，新增 148，新增 150，新增 153–154，新增 160，新增 163–171，新增 174–175，新增 179，新增 181，新增 186，新增 195，新增 198，新增 203–208，新增 219–230，新增 247，新增 253，新增 275–283，新增 294，新增 301，新增 312，新增 315，新增 317，新增 319，新增 321–327，新增 329–330，新增 332–336，新增 339–340，新增 360，新增 365，新增 367–368，新增 371–381，新增 388，新增 408，新增 410–413，新增 418，新增 421 |
| `content/mari_content.json` | 新增 1379–1679，新增 1700–1718，原 1413 → 1733–1883 |
| `content/shore_registry.json` | 新增 1–79 |
| `CONTENT_EXTENSION_GUIDE.md` | 新增 23–29 |
| `src/generated/java/com/flavor_immersed_daily_mari/GeneratedContent.java` | 新增 16，新增 18，新增 51，新增 69，原 100 → 104–108，原 102 → 110 |
| `src/generated/java/com/flavor_immersed_daily_mari/GeneratedPlants.java` | 新增 1–27 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/agar_seaweed.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/brown_bubble_algae.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/chondrus.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/coralline_algae.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/dune_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/dune_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/feather_algae.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/funori.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/golden_leather_fern.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/green_laver.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/green_tide_algae.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/laver.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/mangrove_fern.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/maritime_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/maritime_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/petalonia.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/salt_marsh_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/salt_marsh_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/sea_lettuce.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/sea_spleenwort.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/blockstates/thunberg_sargassum.json` | 新增 1–150 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/agar_seaweed.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/brown_bubble_algae.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/chondrus.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/coralline_algae.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/dune_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/dune_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/feather_algae.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/funori.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/golden_leather_fern.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/green_laver.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/green_tide_algae.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/laver.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/mangrove_fern.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/maritime_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/maritime_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/petalonia.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/salt_marsh_moss_block.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/salt_marsh_moss_carpet.json` | 新增 1–7 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/sea_lettuce.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/sea_spleenwort.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/block/thunberg_sargassum.json` | 新增 1–8 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/agar_seaweed.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/brown_bubble_algae.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/chondrus.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/cold_fern_salad.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/coralline_algae.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/dune_moss_block.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/dune_moss_carpet.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/feather_algae.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/funori.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/garlic_fern.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/golden_leather_fern.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/green_laver.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/green_tide_algae.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/laver.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/mangrove_fern.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/maritime_moss_block.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/maritime_moss_carpet.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/petalonia.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_agar_seaweed.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_chondrus.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_funori.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_green_laver.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_green_tide_algae.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_laver.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_petalonia.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_sea_lettuce.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/raw_thunberg_sargassum.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/salt_marsh_moss_block.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/salt_marsh_moss_carpet.json` | 新增 1–3 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/sea_lettuce.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/sea_spleenwort.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/seaweed_egg_drop_soup.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/stir_fried_fern_with_pork.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/models/item/thunberg_sargassum.json` | 新增 1–6 |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/agar_seaweed.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/brown_bubble_algae.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/chondrus.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/coralline_algae.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/dune_moss_block.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/feather_algae.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/funori.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/golden_leather_fern.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/green_laver.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/green_tide_algae.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/laver.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/mangrove_fern.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/maritime_moss_block.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/petalonia.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/salt_marsh_moss_block.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/sea_lettuce.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/sea_spleenwort.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/block/thunberg_sargassum.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/cold_fern_salad.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/garlic_fern.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_agar_seaweed.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_chondrus.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_funori.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_green_laver.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_green_tide_algae.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_laver.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_petalonia.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_sea_lettuce.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/raw_thunberg_sargassum.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/seaweed_egg_drop_soup.png` | 新增 PNG |
| `src/generated/resources/assets/flavor_immersed_daily_mari/textures/item/stir_fried_fern_with_pork.png` | 新增 PNG |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/agar_seaweed.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/brown_bubble_algae.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/chondrus.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/coralline_algae.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/dune_moss_block.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/dune_moss_carpet.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/feather_algae.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/funori.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/golden_leather_fern.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/green_laver.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/green_tide_algae.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/laver.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/mangrove_fern.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/maritime_moss_block.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/maritime_moss_carpet.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/petalonia.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/salt_marsh_moss_block.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/salt_marsh_moss_carpet.json` | 新增 1–19 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/sea_lettuce.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/sea_spleenwort.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/loot_table/blocks/thunberg_sargassum.json` | 新增 1–25 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/cold_fern_salad.json` | 新增 1–18 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/dune_moss_carpet.json` | 新增 1–15 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/garlic_fern.json` | 新增 1–20 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/maritime_moss_carpet.json` | 新增 1–15 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_agar_seaweed.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_chondrus.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_funori.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_green_laver.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_green_tide_algae.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_laver.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_petalonia.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_sea_lettuce.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/raw_thunberg_sargassum.json` | 新增 1–12 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/salt_marsh_moss_carpet.json` | 新增 1–15 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/seaweed_egg_drop_soup.json` | 新增 1–24 |
| `src/generated/resources/data/flavor_immersed_daily_mari/recipe/stir_fried_fern_with_pork.json` | 新增 1–20 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/block/shore_moss_replaceable.json` | 新增 1–11 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/item/foods/edible_seaweed.json` | 新增 1–14 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/item/foods/ferns.json` | 新增 1–8 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/item/foods/laver.json` | 新增 1–6 |
| `src/generated/resources/data/flavor_immersed_daily_mari/tags/item/shore_shears.json` | 新增 1–13 |
| `src/generated/resources/data/minecraft/tags/block/mineable/hoe.json` | 新增 1–10 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalGuide.java` | 新增 104，新增 195，新增 216 |
| `src/main/java/com/flavor_immersed_daily_mari/Mari.java` | 新增 99 |
| `src/main/java/com/flavor_immersed_daily_mari/ShoalWorldgen.java` | 新增 167 |
| `src/main/java/com/flavor_immersed_daily_mari/ShorePlants.java` | 新增 1–187 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/en_us.json` | 原 4 → 4，原 384–385 → 384–427 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/zh_cn.json` | 原 4 → 4，原 384–385 → 384–427 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.brown_crab.json` | 原 4 → 4–5 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.hairy_crab.json` | 原 5 → 5–6 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.king_crab.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.lobster.json` | 原 11 → 11–12 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.mud_crab.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.prawn.json` | 原 6 → 6–7 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_argo.swimming_crab.json` | 原 6 → 6–7 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.acorn_barnacle.json` | 原 11 → 11–12 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.bay_scallop.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.beadlet_anemone.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.blue_mussel.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.blue_swimming_crab.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.coconut_crab.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.common_starfish.json` | 原 10 → 10–11 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.fida_oyster.json` | 原 5 → 5–6 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.fida_scallop.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.fiddler_crab.json` | 原 6 → 6–7 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.giant_green_anemone.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.giant_tiger_prawn.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.glass_sea_squirt.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.hermit_crab.json` | 原 9 → 9–10 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.horse_dung_urchin.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.japanese_mantis_shrimp.json` | 原 6 → 6–7 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.japanese_sea_cucumber.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.japanese_spiny_lobster.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.kuruma_prawn.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.long_spined_urchin.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.northern_shrimp.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.ornate_spiny_lobster.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.pacific_abalone.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.pacific_oyster.json` | 原 5 → 5–6 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.peacock_mantis_shrimp.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.plumose_anemone.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.purple_sea_urchin.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.red_sea_squirt.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.red_sea_urchin.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.sea_pineapple.json` | 原 8 → 8–9 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.sea_whelk.json` | 原 6 → 6–7 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.slate_pencil_urchin.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.slipper_lobster.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.snakelocks_anemone.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.snow_crab.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.stalked_sea_squirt.json` | 原 4 → 4–5 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.strawberry_anemone.json` | 原 4 → 4–5 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.variegated_abalone.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.whiteleg_shrimp.json` | 原 7 → 7–8 |
| `src/main/resources/data/flavor_immersed_daily_mari/biologydictionary/entity_spawn/flavor_immersed_daily_mari.yesso_scallop.json` | 原 9 → 9–10 |
| `src/main/resources/data/flavor_immersed_daily_mari/item_guide/main.json` | 新增 3129–3567 |
| `tools/content/draft.py` | 新增 13，新增 57–60，原 138 → 143 |
| `tools/content/generate.py` | 新增 15，新增 39–43，新增 74–78，新增 144–153，原 148 → 169，新增 175–183，新增 253–254，原 236 → 268，原 238 → 270 |
| `tools/content/plants.py` | 新增 1–49 |
| `tools/content/rules.py` | 新增 31–36 |
| `tools/content/shore_art.py` | 新增 1–113 |
| `tools/content/shore_v2.py` | 新增 1–245 |
| `tools/content/test_shoal_baseline.py` | 新增 84–140 |
| `SHOAL_HANDOFF.md` | 修改 5，新增 368–843 |

## M 4 B 潮汐、手册、智库

- [潮汐设计](TIDE_SYSTEM_DESIGN.md) 记录纯客户端波列、礁石飞溅、共享粒子预算、相位计算、客户端配置和既有一像素水膜。未修改真实水位或生态规则。
- 未发现单独的 COASTAL_GUIDE_CONTENT.md，采用本轮用户所贴全文。content/guide_bilingual.txt 逐段存放双语正文，tools/content/guide.py 生成资源和[完整预览](art/coastal_guide.html)。实际 FIDA 2026.11.15 的 guide 采用默认 UI、6 类、34 条、普通文字页，data 定义和 assets 本地化，配合 custom_book_item。Mari 用独立蓝色物品，6 类 13 条，默认全部可读。为保留全文、示意图与展示页，中文 28 页、英文 34 页，不含扉页和分类，超过约 20 页的目标。离线实体页以海星标本图代示，游戏页使用真实 common_starfish。Patchouli 实际字体溢出、跨页留白和实体视角待实机核对。
- ForagingBook 在 Patchouli 存在时监听首次登录，玩家持久子标签记录领取状态，满包每 100 ticks 重试。书与 raw_laver 无序合成一本。缺依赖保留注册身份，隐藏标签页和配方，不发放、不调用阅读 API。构建使用本地 Patchouli 93 compileOnly，运行时为可选依赖，专用服务端由 Reader 调用 openBookGUI(ServerPlayer, ResourceLocation)。
- Trailblazer 实查 TerminalBookShelf.scan 的 ModList 守卫及 TerminalPatchouliBooks.scan 的 BookRegistry.INSTANCE.books、getBookStack 和 openBookGUI(book.id)。直接读取同一 ID，无独立正文。未改智库，无额外构建要求。无 Mari 时无此书定义，无 Patchouli 时跳过扫描。

### 正文与实现差异

- 中文正文“捕捞网”对应正式物品“赶海捕捞网”，“白蛤”“北极贝”为带括注正式名称的简称。正文保留原稿。三种本地龙虾和五种本地蟹的旧描述误写网捕，已同步为赶海钳。实际捕捉需保持瞄准至夹取完成。
- “次日清晨”以游戏日界和区块可用为准，洞口阻塞可延后。自然补充有概率和容量条件。正文“部分滨海蕨类”当前为卤蕨。未改动物行为、采集窗口、成就或解锁条件。

### 交付和测试

Java 21，版本 20261214v1，主工程 21.1.259 执行 burrowTest build -x test，无 clean。普通 test 含游戏测试，未运行。隔离 21.1.219 增量编译、资源处理和纯逻辑回归通过。tools/content/audit_guide.py 对最终 JAR 验证 JSON、类版本、两语全文、分类、物品、实体、图像、配方条件和可选依赖隔离。内容生成器 --check 零差异。阶段包 build/libs/flavor_immersed_daily_mari-1.21.1-20261214v1.jar，SHA-256 d15e6036a627169972e804bd956c86864df4db0bf355e3501137c6d247fcbfe7。

未启动客户端、服务端或 GameTest。用户待验收有无 Patchouli 和智库的组合、首次赠书、满包、死亡与跨维度、合成、阅读、语言切换、潮汐及性能。未进入 M 5，正式版本切换尚未执行。

### M 4 B 变更明细

相对 M 4 A-1。没有删除或移动文件。构建缓存和阶段包另计。

| 路径 | 行段或二进制操作 |
| --- | --- |
| `build.gradle` | 原 19 → 19 |
| `gradle.properties` | 原 4 → 4 |
| `tools/shoreline/BurrowTest.java` | 新增 81–88 |
| `.agents/skills/mari-content-expansion/SKILL.md` | 新增 68–71 |
| `src/main/resources/META-INF/neoforge.mods.toml` | 新增 46–52 |
| `src/main/java/com/flavor_immersed_daily_mari/Mari.java` | 新增 100–101 |
| `src/main/java/com/flavor_immersed_daily_mari/SeaweedSand.java` | 原 169 → 169 |
| `src/main/java/com/flavor_immersed_daily_mari/CoastalCreativeTab.java` | 新增 21 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/en_us.json` | 修改 123、126、129、132、135、138、141、144、427，新增 428–429 |
| `src/main/resources/assets/flavor_immersed_daily_mari/lang/zh_cn.json` | 修改 123、126、129、132、135、138、141、144、427，新增 428–429 |
| `tools/content/guide.py` | 新增 1–190 |
| `tools/content/audit_guide.py` | 新增 1–64 |
| `content/guide_bilingual.txt` | 新增 1–86 |
| `art/coastal_guide.html` | 新增 1–134 |
| `TIDE_SYSTEM_DESIGN.md` | 新增 1–29 |
| `src/main/java/com/flavor_immersed_daily_mari/TidePhase.java` | 新增 1–15 |
| `src/main/java/com/flavor_immersed_daily_mari/SurfClient.java` | 新增 1–102 |
| `src/main/java/com/flavor_immersed_daily_mari/SurfOptions.java` | 新增 1–16 |
| `src/main/java/com/flavor_immersed_daily_mari/ForagingBook.java` | 新增 1–68 |
| `src/main/resources/assets/flavor_immersed_daily_mari/models/item/coastal_guide.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/item/coastal_guide.png` | 新增 PNG |
| `src/main/resources/data/flavor_immersed_daily_mari/recipe/coastal_guide.json` | 新增 1–21 |
| `src/main/resources/data/flavor_immersed_daily_mari/patchouli_books/coastal_guide/book.json` | 新增 1–10 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_1.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_2.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_3.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_4.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_5.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/categories/chapter_6.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_01.json` | 新增 1–23 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_02.json` | 新增 1–16 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_03.json` | 新增 1–21 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_04.json` | 新增 1–23 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_05.json` | 新增 1–23 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_06.json` | 新增 1–24 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_07.json` | 新增 1–16 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_08.json` | 新增 1–21 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_09.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_10.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_11.json` | 新增 1–20 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_12.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/en_us/entries/lesson_13.json` | 新增 1–20 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_1.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_2.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_3.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_4.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_5.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/categories/chapter_6.json` | 新增 1–6 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_01.json` | 新增 1–20 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_02.json` | 新增 1–12 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_03.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_04.json` | 新增 1–24 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_05.json` | 新增 1–24 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_06.json` | 新增 1–20 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_07.json` | 新增 1–16 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_08.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_09.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_10.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_11.json` | 新增 1–16 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_12.json` | 新增 1–17 |
| `src/main/resources/assets/flavor_immersed_daily_mari/patchouli_books/coastal_guide/zh_cn/entries/lesson_13.json` | 新增 1–20 |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/guide/buried.png` | 新增 PNG |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/guide/retreat.png` | 新增 PNG |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/guide/shore.png` | 新增 PNG |
| `src/main/resources/assets/flavor_immersed_daily_mari/textures/guide/target.png` | 新增 PNG |
| `SHOAL_HANDOFF.md` | 修改 5，新增 844–934 |

## M4B 修订 · 20261214v2
- 本节替代 v1 对示意图、页数和离线展示的描述。海藻沙两种模型保留原坐标、气孔与底面。侧面按草方块覆盖层 Alpha 截到前三行，顶面依苔藓亮度映射翠绿。[对比图](art/sand_comparison.png) 上旧下新，右下各为侧面和底面。
- 双语各 6 类 13 条，中文 31 页、英文 38 页。4 张旧图和绘制逻辑已删除。海岸用注册地表物品，礁石按 arch_reef 部件 12、13、14，实体使用原生页。未另造地形结构。离线实体只列名称与 ID，设备等方块显示源纹理。首发、智库、配方及玩法代码无变化。
- 在工程虚拟环境运行 tools/content/guide.py 和 tools/content/audit_guide.py 时均传入上游 mods 目录作为首个位置参数。模板两种语言保持同名，Patchouli 从 en_us 枚举。对照 [页表](art/guide_inventory.md)、[校样](art/coastal_guide.html) 和 [改动行号](M4B_REVISION.md)。
- Java 21 / NeoForge 21.1.259 离线 clean build 成功，有既存弃用警告。generate.py --check 零差异。JAR 双语正文、模板、71 个物品 ID、96 个模型及父模型、结构和可选依赖隔离静态检查通过。SHA-256 `0fde5a690b638cfe8e8a519da50f77878ecc04db66a9000cf014dedec6572cb6`。未启动游戏或 GameTest。用户实机复核字体、翻页、实体视角、礁石与水膜叠加，21.1.219 切换仍属 M5。

## M4B 图文排版 · 20261214v3
- 取代 v2 顶部图标模板。content/guide_bilingual.txt 保存逐行双语文案，tools/content/guide.py 生成两套同名模板和按组件坐标排版的 [离线预览](art/coastal_guide.html)。图文行 x=0 放物品，x=21 放名称和说明。条目导航沿用实际物品，四时海岸改用雪蟹。手册内无时钟。条斑紫菜、蒜蓉蕨菜等采用教程指定短名，不改物品注册及全局译名。
- 每种语言 6 类 13 条 51 图文行，中文 31 页、英文 38 页。第 3 章使用原生实体页和 arch_reef，预览只标注实体名及限制。书籍补做保留原生合成页。无 Java、上游或游戏贴图改动。
- Java 21 build 成功，audit_guide.py 按 JAR 核对文本、行序、结构、模型、模板与可选依赖。Edge 离线检测 69 个条目页面无越界或重叠。实机字体、实体和结构渲染仍需用户验证，未启动游戏或 GameTest。三份历史 JAR 逐字节一致。
- [页表](art/guide_inventory.md) · [行号清单](M4B_LAYOUT_CHANGES.md) · SHA-256 4c3dc409118bfe1342ca7c205e3ca546e1411b9d451f86f7cd4b90d9fed5213b

## M5 正式交付 · 20261214v4

- [最终静态验收](docs/M5_STATIC_ACCEPTANCE.md) · [构建日志](docs/M5_BUILD.log) · [改动行号](docs/M5_FILE_CHANGES.md) · [实机验收](USER_GAME_TEST_CHECKLIST.md)。
- PASS_BUILD：实际 219 userdev/universal/sources，Java 21 clean build。PASS_UNIT_TEST：ShorelineTest、burrowTest、8 项 Python 基线测试。PASS_GENERATOR：主树零差异，6 项扩展探针、8 项反例、56 份文件回滚。
- 正式包位于 build/libs，SHA-256 `4cdca86a9ae9d656b0aa8667249ccc9069fe43ad597e8e9a7de46ea8ba122506`。FID、FIDA 源 JAR 哈希与 M0 相同，历史产物保留。JEI 19.51.0.417 与 219 的组合存在真实版本冲突。用户可单独验证可选依赖组合。
- PENDING_USER_TEST：真实新旧存档门控、混入应用、生成与保存时序、视觉、多人交互、设备配方、智库和可选依赖组合。

## 20261214v5 实机反馈修订（覆盖早期冲突项）

海藻沙及气孔沙取消自身含水。自然和骨粉蔓延要求上方原版静止水源、同高度水平四邻至少一个水源及目标沙上方水源，裸露或缺水保留现状。世界生成和海藻土类草蔓延独立。海藻土接入泥底及滨海刷新。覆盖率、生态倍率、Spawn 蛤蜊保留率、立体浪与退潮冲岸参数见 CoastalSettings 的 shore 节。潮汐不改变水位，允许显式白名单自然实体退潮上岸。新增食材按真实配方或标签反查用途，手册逐行对应实物。每轮核查生成器幂等性、水源邻域、照明和碰撞，实机由用户验收。
