# 0.3.0 验收报告

验证日期 2026-12-05（北京时间）。Java 21.0.11、Gradle 9.2.1、Minecraft 1.21.1、NeoForge 21.1.259。上游使用 FID 2026.11.26 和 FIDA 2026.11.15。可选图鉴测试安装 Biology Dictionary 1.4.0、Architectury 13.0.11 和 Cloth Config 15.0.140。

## 构建与功能

| 检查 | 实际结果 |
|---|---|
| Gradle 与 DataGen | `build` 成功，产出 `build/libs/fid_coastal_life-0.3.0.jar`。`runData` 成功。jar 内有 12 份运行时定义和 DataGen 生态标签，包内没有构建缓存、GameTest 或上游 jar。 |
| 两套服务端环境 | 仅安装 FID/FIDA 时 7/7。在加装 Biology Dictionary 的环境也为 7/7，图鉴识别独立 EntityType 并保留采集发现记录。 |
| 采集与旧玩法 | 覆盖七种上游活动实体、五种静态贝类、错用工具、双手和重复交互、耐久与挖掘时保留方块。两名模拟玩家争抢时，仅获胜玩家扣一耐久，满背包只落下一份原料。 |
| 生态与再生 | 测试五类生态及重叠、保留河口泥底判定，12 种实体的权重区间与 NATURAL 入场、干柱拒绝、局部限额、同位置禁叠、手动收取后的冷却、下一合适周期与近玩家排除。未加载区块在检查前后均保持未加载。 |
| 既有世界 | GameTest 在已生成的加载区块中先布置海床，随后调用生产周期入口补回采掉的实体，补充过程中没有地形生成。未跨版本打开用户旧世界或长跑自然补充率。 |
| 运行时定义与配置 | 初次加载注册 12 项。用同一 Codec 测试未知 ID、重复实体、错配采集方式和越界生成参数，均保留有效项。测试 NeoForge 修正异常服务端配置。 |
| 料理 | 原炒花蛤的两种直接原料完成匹配及产物检查。五类贝料分别通过原配方输入检查。三版日志同一组 75 个上游配方错误均有分类，附属配方无解析错误。 |
| 模型与图鉴 | jar 资源完整性及服务端独立实例通过。新版本客户端目视、多人独立真实客户端和长期再生均保留人工验收项。旧崩溃栈分析见 [模型与动画接入](MODEL_AND_ANIMATION_GUIDELINES.md)。 |
| 基线保全 | 两套上游源码和原始 v1.0 Registry 共 9,414 个文件与 Phase 0 初始 SHA-256 一致。Registry v1.1 的 Markdown 和 JSON 与本轮开工前完全一致。 |

## 性能实测

GameTest 性能批次分别运行空场、24 只静态花蛤、24 只 FIDA 中国明对虾。读每阶段最后 24 个完成 tick 的服务端执行耗时，统计中位数和 P95。区块数指整个测试主世界的加载区块。时间含所有服务器工作，样本可受区块加载与 JVM 预热影响。海产数量指夹具目标，24 只均保持存活。

| 依赖环境 | 阶段 | 海产数 | 已加载区块 | 中位数 ms | P95 ms |
|---|---|---:|---:|---:|---:|
| FID/FIDA | 空场 | 0 | 1765 | 1.012 | 17.203 |
| FID/FIDA | 静态 | 24 | 1802 | 1.919 | 17.722 |
| FID/FIDA | 活动 | 24 | 1802 | 2.681 | 4.043 |
| 含图鉴 | 空场 | 0 | 1797 | 0.998 | 22.720 |
| 含图鉴 | 静态 | 24 | 1802 | 1.644 | 12.405 |
| 含图鉴 | 活动 | 24 | 1802 | 2.593 | 5.053 |

调度另测 32 次实际列采样，固定合格测试位置并命中默认权重首项。FID/FIDA 用时 11.334 ms（每次平均约 0.354 ms），加装图鉴用时 13.171 ms（每次平均约 0.412 ms），两次均记录 1802 个加载区块。包括生态筛选、首只生成与后续同位置拒绝。耗时采样没有把各实体子系统独立剖析。静态实体的主要工作来自实体生命周期、流体和位置检查，活动实体另有 FIDA 的目标、导航与移动。结果用于本夹具回归比较。

## 证据与复现

- 命令为 `gradlew.bat build runData runGameTestServer "-PupstreamMods=<测试模组目录>"`。以仅有 FID/FIDA 的目录运行一次，再在含图鉴与其依赖的目录运行一次 `runGameTestServer`。
- 本机临时目录中的 `coastal03-minimal.log` 与 `coastal03-dictionary.log` 保留完整输出。检索 `All 7 required tests passed`、`Loaded 12 coastal species` 和 `COASTAL_PERF`。
- [配方诊断](UPSTREAM_RECIPE_DIAGNOSTICS.md)、[配置和生成规则](SPAWN_AND_REGENERATION.md)。

发布产物 SHA-256 `83566ac61cf6348d7af2db5f9f4b5746d697d9a4ab24c808ffcdc7181b2f601f`。实际测试的 FID 与 FIDA jar 同 0.2.0 校验副本逐字节一致。

## 文件级变更

与本轮开工前的 0.2.0 文件比对。未删除或移动工程文件。

| 路径 | 变更 |
|---|---|
| `AGENTS.md` | 新增 6，新增 10，新增 15 行，运行时定义、生成边界与验收规则。 |
| `README.md` | 旧 3 → 新 3，旧 17 → 新 17，旧 19 → 新 19 行，0.3.0、服务器配置及报告入口。 |
| `build.gradle` | 新增 54 行，排除生成缓存。 |
| `docs/ARCHITECTURE.md` | 新增 2–3，旧 6–8 → 新 8–11，旧 10 → 新 13，旧 12 → 新 15 行，阶段说明与证据。 |
| `docs/CHANGELOG.md` | 新增 2–8 行，阶段说明与证据。 |
| `docs/COASTAL_ECOLOGY.md` | 新增 1–15 行，阶段说明与证据。 |
| `docs/HARVEST_SYSTEM.md` | 新增 1–13 行，阶段说明与证据。 |
| `docs/MODEL_AND_ANIMATION_GUIDELINES.md` | 新增 1–9 行，阶段说明与证据。 |
| `docs/PROJECT_BASELINE.md` | 旧 3 → 新 3，旧 9 → 新 9 行，阶段说明与证据。 |
| `docs/ROADMAP.md` | 旧 7 → 新 7，旧 10 → 新 10 行，阶段说明与证据。 |
| `docs/SPAWN_AND_REGENERATION.md` | 新增 1–23 行，阶段说明与证据。 |
| `docs/SPECIES_RUNTIME_SCHEMA.md` | 新增 1–18 行，阶段说明与证据。 |
| `docs/UPSTREAM_RECIPE_DIAGNOSTICS.md` | 新增 1–15 行，阶段说明与证据。 |
| `gradle.properties` | 旧 4 → 新 4 行，版本号。 |
| `src/generated/resources/data/fid_coastal_life/tags/block/crab_substrate.json` | 旧 6 → 新 6–10 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/block/substrate/mud.json` | 新增 1–5 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/block/substrate/sand.json` | 新增 1–10 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/cold_ocean.json` | 新增 1–8 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/estuary.json` | 新增 1–6 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/mangrove_mudflat.json` | 新增 1–5 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/rocky_shore.json` | 新增 1–5 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/sandy_shore.json` | 新增 1–6 行，DataGen 生态或基底标签。 |
| `src/generated/resources/data/fid_coastal_life/tags/worldgen/biome/ecology/warm_ocean.json` | 新增 1–7 行，DataGen 生态或基底标签。 |
| `src/main/java/com/fid_coastal_life/CoastalData.java` | 旧 3 → 新 3–4，新增 8–9，旧 11 → 新 14–15，旧 22–23 → 新 26–31，旧 29 → 新 37–40，新增 42–46 行，DataGen 群系与基底标签。 |
| `src/main/java/com/fid_coastal_life/CoastalEcology.java` | 新增 1–80 行，生态标签与连续水深。 |
| `src/main/java/com/fid_coastal_life/CoastalLife.java` | 新增 10，删旧 14，新增 16，旧 34–38 → 新 35–39，旧 41 → 新 42，旧 43–44 → 新 44–45，旧 49–69 → 新 50，旧 72 → 新 53，旧 77 → 新 58–60，删旧 102–104 行，注册入口、重载和优先级，移除旧的分散物种参数。 |
| `src/main/java/com/fid_coastal_life/CoastalMobileSeafood.java` | 新增 1–45 行，活动实体的导航及移动公共基类。 |
| `src/main/java/com/fid_coastal_life/CoastalSettings.java` | 新增 1–74 行，配置、旧网具名单和两项旧上限兼容。 |
| `src/main/java/com/fid_coastal_life/CoastalShellfish.java` | 旧 9 → 新 9，旧 15 → 新 15–17 行，静态基类及通行约束。 |
| `src/main/java/com/fid_coastal_life/CoastalSpawning.java` | 删旧 4–5，旧 7–9 → 新 5，旧 11 → 新 7–8，旧 14–17 → 新 11–12，新增 15，旧 22–23 → 新 18–23，删旧 25–26，旧 29–30 → 新 27–35，旧 32–46 → 新 37–38，旧 52–63 → 新 44–71，新增 73，旧 68–73 → 新 77–78，旧 75–81 → 新 80–97，新增 99–105，旧 87–108 → 新 110–126，新增 128–129，旧 111–112 → 新 131–210，删旧 115–136 行，预算、按权抽样、入场限制与冷却。 |
| `src/main/java/com/fid_coastal_life/CoastalSpecies.java` | 新增 1–130 行，Codec、运行时定义、校验、资源重载索引。 |
| `src/main/java/com/fid_coastal_life/CollectionEvents.java` | 新增 4，新增 7–9，删旧 7–8，旧 10 → 新 12，旧 13–14 → 新 15–16，旧 18–19 → 新 20–22，旧 24–27 → 新 27–30，旧 29–40 → 新 32–38，旧 42 → 新 40–44，旧 45 → 新 47，旧 49–55 → 新 51–57，旧 58–63 → 新 60–68，旧 66–76 → 新 71 行，共享采集、兼容铲具能力、一次性结算。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/bamboo_razor_clam.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/brown_crab.json` | 新增 1–30 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/fida_oyster.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/fida_scallop.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/hairy_crab.json` | 新增 1–24 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/king_crab.json` | 新增 1–25 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/lobster.json` | 新增 1–36 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/manila_clam.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/mud_crab.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/pacific_abalone.json` | 新增 1–30 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/prawn.json` | 新增 1–31 行，运行时物种定义。 |
| `src/main/resources/data/fid_coastal_life/coastal_species/swimming_crab.json` | 新增 1–31 行，运行时物种定义。 |
| `src/test/java/com/fid_coastal_life/CoastalGameTests.java` | 旧 45–46 → 新 45–48，旧 70 → 新 72，旧 75 → 新 77，旧 78 → 新 80，旧 155 → 新 157，旧 180 → 新 182–184 行，旧回归切换到公共入口。 |
| `src/test/java/com/fid_coastal_life/PhaseTwoGameTests.java` | 新增 1–266 行，争抢、满背包、配置、生态与性能夹具。 |
| `build/libs/fid_coastal_life-0.3.0.jar` | 新增发布产物，79,581 字节。 |
| `docs/TEST_REPORT_0.3.0.md` | 新增 1–95 行，实测、验收边界和变更。 |
