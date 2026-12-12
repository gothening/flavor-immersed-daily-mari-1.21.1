# Phase 0 验收报告

验收日期 2026-12-05（北京时间）。Java 21.0.11、Gradle 9.2.1、ModDevGradle 2.0.148、Minecraft 1.21.1、NeoForge 21.1.259。测试用 FID 1.21.1-neoforge-2026.11.26、FIDA 2026.11.15。图鉴用 Biology Dictionary 1.4.0 / Architectury 13.0.11 / Cloth Config 15.0.140。

## 实测结果

| 检查 | 结果与证据 |
|---|---|
| Gradle build | 通过，产出 `build/libs/fid_coastal_life-0.1.0.jar`（28,723 字节）。jar 类字节与 Gradle 编译输出完全一致，未打包测试类或上游 jar。 |
| DataGen | `runData` 成功，写出两个方块标签和一个面包蟹群系标签。 |
| 服务端，有图鉴 | `runGameTestServer` 两项通过。服务端原生图鉴 API 验证两项实体均可登记和实例化，采集后各自的记录仍可按 EntityType 查询。服务端关闭时写出 Biology Dictionary 发现存档。 |
| 服务端，最小依赖 | 仅提供 FID、FIDA 发布 jar，`runGameTestServer` 两项通过。FID 自带其内嵌厨具和 Registrate。 |
| 活动物种 | 冷海浅水砾底调用实际自然生成入口，roll 40 拒绝，roll 0 生成 FIDA 面包蟹。网忽略鳕鱼和花蛤。正确捕捞给一份 `flavor_immersed_daily_argo:raw_brown_crab` 并扣主手耐久，副手重复交互无额外发放。 |
| 静态物种 | 冷海近岸沙底 roll 99 生成独立 `fid_coastal_life:manila_clam`。实体可瞄准、无 AI、不受推挤，测试运行五 tick 位置保持。铁铲获得一份 `flavor_immersed_daily_argo:raw_clam`，并移除实体。 |
| 料理兼容 | 游戏中加载原 ID `flavor_immersed_daily_argo:stir_fried_clams` 与 `fidworkblock:cooking`。生花蛤和生文蛤分别与 FID 红辣椒直接匹配，两次 `assemble` 都得到原炒花蛤。 |
| 客户端渲染和图鉴 | `runClient` 在隔离世界成功加载。实景中可看到两个独立实体。图鉴分别搜索 Manila Clam 和 Brown Crab，两个详情模型均正常显示。见 [花蛤](evidence/manila-clam-dictionary.png) 和 [面包蟹](evidence/brown-crab-dictionary.png)。 |
| 审计保全 | 对两个上游源码目录与两份原始 Registry 的 9,414 个文件做修改前后 SHA-256 比对，完全相同。v1.1 保有原 53 项的顺序及设计字段，第 54 项是 FIDA 中华绒螯蟹。JSON 与 Markdown 中 54 项顺序和双语名核对一致。 |

产物 SHA-256 `9118141646d08c2e3556088a753e25f464a55449fffd7b30c218434a5bf25d5e`。

面包蟹测试用了服务器中有区块预算的无网络测试玩家。FIDA 发布 jar 要求该预算，和参考源码中的条件存在版本差异。花蛤和面包蟹的测试位置由夹具布置，调用的是发布代码的浅水校验和 NATURAL 入场路径。真实存档长时间补充率、密度和两名独立真实玩家的同帧竞争仍未做长跑。主副手重复请求已实测，服务端串行结算及移除状态还覆盖同一实体的后续请求。炒锅配方已在游戏 RecipeManager 中验证匹配及产出，未单独记录炒锅 UI 手动操作。

独立运行时，FID/FIDA 上游日志有 75 条既有配方解析错误，涉及未安装的参考模组或上游缺失注册项。附属测试配方加载并完成匹配，两个独立环境均通过测试。构建机访问 NeoForge Maven 主仓时超时，验收通过 `-PneoMavenMirror=https://maven.creeperhost.net` 仅替换 releases 镜像，保持原始 NeoForge 坐标及版本。

## 复现命令

```powershell
.\gradlew.bat build
.\gradlew.bat runData "-PupstreamMods=<FID 与 FIDA 发布 jar 目录>"
.\gradlew.bat runGameTestServer "-PupstreamMods=<测试 jar 目录>"
.\gradlew.bat runClient "-PupstreamMods=<测试 jar 目录>"
```

在有图鉴的测试目录同时放入 Biology Dictionary、Architectury、Cloth Config。没有图鉴的运行只需 FID 和 FIDA。查看 `runs/gametest/logs/latest.log`、`runs/data/logs/latest.log`。测试控制台的关键结果是 `All 2 required tests passed :)` 和 `BUILD SUCCESSFUL`。

## 文件级变更

以下路径均相对于新增附属工程。新增文本逐文件列出新增行范围，所有现有源码和 Markdown 均在上游及 v1.0 哈希比对中保持原样。Wrapper 从 FIDA 的 NeoForged MDK 模板复制；环境在 `build/` 和 `runs/` 内生成编译输出及日志。未删除或移动已有文件。两张 PNG 从隔离测试客户端的截图目录复制到 `docs/evidence/`。

| 新增文件 | 新增行或文件内容 |
|---|---|
| `.gitignore` | 1–6 行，忽略构建、运行、依赖和 DataGen 缓存 |
| `AGENTS.md` | 1–12 行，上游只读、注册、服务端结算、DataGen 和构建规范 |
| `build.gradle` | 1–69 行，Gradle、NeoForge、可选运行库、DataGen、GameTest 和镜像 |
| `gradle.properties` | 1–4 行，NeoForge、附属版本与构建 JVM |
| `gradlew` | 1–251 行，同名 FIDA Gradle Wrapper 脚本 |
| `gradlew.bat` | 1–94 行，同名 FIDA Windows Wrapper 脚本 |
| `README.md` | 1–19 行，项目用途、安装、运行和配方玩法 |
| `settings.gradle` | 1–7 行，独立工程名与插件仓库 |
| `TEMPLATE_LICENSE.txt` | 1–24 行，上游 NeoForged MDK 的 MIT 许可 |
| `docs/ARCHITECTURE.md` | 1–14 行，实际实现架构 |
| `docs/BIOLOGY_DICTIONARY_COMPAT.md` | 1–13 行，识别、发现、显示与兼容数据格式 |
| `docs/CHANGELOG.md` | 1–10 行，0.1.0 更新记录 |
| `docs/Coastal_Life_species_registry_v1.1.json` | 1–1937 行，54 项结构化审计参数 |
| `docs/Coastal_Life_species_registry_v1.1.md` | 1–578 行，54 项逐种核对 |
| `docs/evidence/brown-crab-dictionary.png` | 二进制（156,321 字节），图鉴面包蟹详情的原生游戏截图 |
| `docs/evidence/manila-clam-dictionary.png` | 二进制（158,559 字节），图鉴花蛤详情的原生游戏截图 |
| `docs/PROJECT_BASELINE.md` | 1–11 行，版本、中文名、约束与生态基线 |
| `docs/RESOURCE_REUSE_MATRIX.md` | 1–276 行，注册证据、模型、原料、标签与配方 |
| `docs/ROADMAP.md` | 1–14 行，后续阶段及 44 道料理范围 |
| `docs/UPSTREAM_AUDIT.md` | 1–32 行，构建、发布版差异、许可、实体、桶与厨房审计 |
| `gradle/wrapper/gradle-wrapper.jar` | 二进制（43,764 字节），原样复制 FIDA Wrapper 二进制 |
| `gradle/wrapper/gradle-wrapper.properties` | 1–7 行，同名 FIDA Gradle 9.2.1 分发指向 |
| `src/generated/resources/data/fid_coastal_life/tags/block/clam_substrate.json` | 1–7 行，沙、红沙与泥基底 |
| `src/generated/resources/data/fid_coastal_life/tags/block/crab_substrate.json` | 1–8 行，岩砾基底 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/cold_or_rocky_coast.json` | 1–9 行，冷海和岩岸标签 |
| `src/main/java/com/fid_coastal_life/CoastalClient.java` | 1–56 行，半埋花蛤网格、纹理和渲染器 |
| `src/main/java/com/fid_coastal_life/CoastalData.java` | 1–34 行，三个栖息地标签的数据生成 |
| `src/main/java/com/fid_coastal_life/CoastalLife.java` | 1–94 行，Mod 入口、实体与物品注册、配置及创造栏 |
| `src/main/java/com/fid_coastal_life/CoastalSpawning.java` | 1–72 行，两物种的周期触发、栖息地、权重与上限 |
| `src/main/java/com/fid_coastal_life/CollectionEvents.java` | 1–73 行，配置映射、铲具识别、服务端原料和耐久结算 |
| `src/main/java/com/fid_coastal_life/ManilaClam.java` | 1–21 行，静止、无 AI、无重力、无推挤和流体推动 |
| `src/main/resources/assets/fid_coastal_life/lang/en_us.json` | 1–6 行，英文物种、材料、工具与图鉴描述 |
| `src/main/resources/assets/fid_coastal_life/lang/zh_cn.json` | 1–6 行，中文物种、材料、工具与图鉴描述 |
| `src/main/resources/assets/fid_coastal_life/models/item/coastal_net.json` | 1–6 行，捕捞网物品模型或合成配方 |
| `src/main/resources/assets/fid_coastal_life/models/item/raw_asiatic_hard_clam.json` | 1–6 行，生文蛤物品模型 |
| `src/main/resources/assets/fid_coastal_life/textures/entity/manila_clam.png` | 二进制（154 字节），原创花蛤实体贴图 |
| `src/main/resources/assets/fid_coastal_life/textures/item/coastal_net.png` | 二进制（143 字节），原创网具贴图 |
| `src/main/resources/assets/fid_coastal_life/textures/item/raw_asiatic_hard_clam.png` | 二进制（156 字节），原创文蛤贴图 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/fid_coastal_life.manila_clam.json` | 1–9 行，图鉴花蛤生成描述 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.brown_crab.json` | 1–7 行，图鉴面包蟹生成描述 |
| `src/main/resources/data/fid_coastal_life/recipe/coastal_net.json` | 1–19 行，捕捞网物品模型或合成配方 |
| `src/main/resources/data/fid_coastal_life/tags/item/foods/raw_clams.json` | 1–7 行，生花蛤与生文蛤通用食材标签 |
| `src/main/resources/data/flavor_immersed_daily_argo/recipe/stir_fried_clams.json` | 1–17 行，保留 FIDA 原菜、炒锅、辣椒和时间，扩展贝类输入 |
| `src/main/resources/data/minecraft/tags/entity_type/can_breathe_under_water.json` | 1–4 行，原版水下呼吸类型标签追加花蛤 |
| `src/main/resources/META-INF/neoforge.mods.toml` | 1–42 行，版本、两个上游硬依赖、图鉴可选依赖 |
| `src/test/java/com/fid_coastal_life/CoastalGameTests.java` | 1–175 行，运行内实体、工具、料理、图鉴测试 |
| `src/test/resources/data/fid_coastal_life/structure/shore.nbt` | 二进制（110 字节），小型 GameTest 结构夹具 |
| `build/libs/fid_coastal_life-0.1.0.jar` | 二进制（28,723 字节），Gradle 生成的发布产物 |
| `docs/TEST_REPORT_0.1.0.md` | 1–90 行，验收结果、哈希与文件清单 |
