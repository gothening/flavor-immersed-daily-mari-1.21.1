# M5 最终验收 · 20261214v4

## 构建及兼容性

- PASS_BUILD · Java 21.0.11、Gradle 9.2.1、Minecraft 1.21.1、NeoForge 21.1.219。clean build burrowTest 成功。制品清单含实际 219 userdev、universal 和 sources。Gradle 的普通 test 未发现可独立运行的游戏测试。编译保留 EventBusSubscriber.bus 等弃用警告。
- PASS_STATIC · 219 编译制品中查到 SurfaceMixin、SourceMixin、BiomesMixin、BiomeTemperature 对应的 buildSurface、getNoiseBiome、possibleBiomes、getHeightAdjustedTemperature 签名。所有 92 个发行类为 Java 21。对比 v3 全部 JAR 条目，唯一字节变化为 META-INF/neoforge.mods.toml 中的模组版本和 NeoForge 下限。四份历史产物与备份逐字节相同。
- PASS_STATIC · FID 2026.11.26、FIDA 2026.11.15 均声明最低 21.1.219，原始 JAR 哈希与 M0 一致。Patchouli 93 本地实物参与编译，Mari 声明可选，API 只出现在隔离 Reader。可选 Biology Dictionary 1.4.0、Architectury 13.0.11、Cloth Config 15.0.140 的 NeoForge 下限满足。Trailblazer 的智库入口有 ModList 守卫并扫描同一本书，无本轮源码改动。
- FAIL · 当前实例的可选 JEI 19.51.0.417 声明 NeoForge ≥21.1.238。该组合无法满足 219。FID 声明 JEI 可选且最低 19.27.0.336，M0 已静态核查后者为候选。组合验证须由用户确认可选版本。项目与上游文件保持原版本。
- NOT_APPLICABLE · Trailblazer 独立交付构建。本轮沿用已有智库扫描接口。

## 设计第 12 章逐项核对

| 范围 | PASS_STATIC 源码与打包证据 | PENDING_USER_TEST |
|---|---|---|
| 群系、世界生成 | ShoalWorldgen 用主世界持久化开关和原始参数表重查，Shoreline 在 quart 层筛岸海邻接，SurfaceMixin 塑形后调用 ReefBlock.seed / ShorePlants.populate，原生刷怪事件限制 NATURAL 敌对候选。JAR 包含唯一 shoal 群系。 | 区块连续性、斜岸及狭窄海峡宽度、旧世界关闭与 219 高度图保存、第三方生成器。 |
| 气候、生态 | ShoreClimate 保留原始岸和海 Holder。CoastalSpawning 读取实际站点，合并活体、隐藏及待释放的容量。JAR 55 个物种定义与 55 个图鉴条目。四种原版鱼的自然入场保留 1/4，玩家来源不受此路径限制。 | 气候分布、相对密度、跨区块数量及 FIDA 自然入场。 |
| 潮汐、海浪 | SurfClient 为 Dist.CLIENT，限制已载入区块、距离与粒子预算。TidePhase 使用日相位，粒子无流体或碰撞写入。 | 睡眠、时间跳跃、暂停、持续海浪和帧耗。 |
| 海藻沙与气孔 | SeaweedSand 使用 FallingBlock、含水、扩散/退化和骨粉路径，薄膜独立状态，水柱由 BubbleColumnBlock 创建。Burrows 通过计划 tick 检查 5% 初始候选、8 种物种、200 tick 窗口、占用、释放去重和创造放置条件。沙标签和兼容配方已打包。 | 气泡、海草、落沙、精准采集、正确/错误工具及多人存档时序。 |
| 植物、料理 | 21 个植物块均有打包方块状态及物品模型。ShorePlants 接入地表、附着面、剪刀、骨粉；生成器处理 9 种独立原料与 4 道料理、蕨类/紫菜标签。真实 FID 配方目录参与生成验证。 | 苔藓替换边界、采集、上游设备实际序列化、返回容器与 JEI。 |
| 礁石、动物 | 12 组结构，纯逻辑检查跨度、真实洞穴箱和 NBT；Reefs 跟踪占用与日界，80% 补充，重复拆除只有一次待释放。CoastalSpawning 以实际实体类型限制四种龙虾，包括 FIDA。螃蟹伤后速度加成持续 100 ticks，赶海钳服务端检查目标。 | FIDA 实际生成原因、实体射线、完全缩藏及次日恢复、多人捕捉、跨区块破坏。 |
| 手册、智库 | 两语各 6 类 13 条、51 个图文行。静态核对实际模板、模型、真实 arch_reef、首次赠书、配方条件及智库对同一书 ID 的扫描。 | 有/无 Patchouli、智库组合，字体、实体姿态、满包与重入。 |
| 既有内容 | 全 JAR 正文与类字节对比覆盖旧 ID、料理、工具、刷怪蛋和既有模型。额外验证 132 个配方 JSON、53 个标签 JSON、317 个模型 JSON、246 个纹理及全部 JSON 的可读性。 | 旧世界保存、设备、既有物品行为与第三方内容联动。 |

PASS_UNIT_TEST · 8 项 Python 基线；ShorelineTest 检查陆岸、水道、岛屿、非海洋、种子和负区块；burrowTest 检查日界、潮汐回拨、12 组布局、礁穴碰撞箱、释放、NBT、预算和工具时窗。

PASS_GENERATOR · 主工程 --check 零差异。临时副本的扩展测试通过 6 项探针、8 项拒绝用例、56 个文件回滚和重应用幂等。发现并修复 NeoForge 资源路径硬编码、物种草稿生态模式不同步、蟹类扩展被固定计数拒绝的问题。

## 复现和交付

构建命令为 Java 21 下的 gradlew.bat --offline clean build burrowTest，使用既有 upstreamMods 目录。此机缓存使用 -PneoMavenMirror=https://maven.creeperhost.net，并沿用 M0 init 脚本将 net.neoforged:neoforge:21.1.219 独占指向 https://mirrors.qlu.edu.cn/bmclapi。镜像不改变解析坐标，M0 已与官方制品摘要核对。构建前备份历史 build/libs，构建后按原名恢复并复核字节。

- [构建日志](M5_BUILD.log) · [SHA-256](M5_SHA256.txt) · [变更行号](M5_FILE_CHANGES.md) · [变更历史](CHANGELOG.md)
- [岸线](../SHOAL_WORLDGEN_DESIGN.md) · [视觉潮汐](../TIDE_SYSTEM_DESIGN.md) · [植物/食材注册](../content/shore_registry.json)
- [礁石结构](../REEF_STRUCTURE_MANIFEST.json) · [物种矩阵](../SHOAL_SPECIES_MATRIX.json) · [赶海钳映射](../REEF_CAPTURE_MAPPING.json) · [埋沙映射](../BURROW_SPECIES_MAPPING.json)
- [美术联系表](../content/art/shore_contact.png) · [素材来源](../content/art/shore_sources.json) · [Blockbench 结构预览](../art/reef/preview.html) · [海藻沙对比](../art/sand_comparison.png)
- [指南预览](../art/coastal_guide.html) · [图文资源清单](../art/guide_inventory.md) · [实机验收清单](../USER_GAME_TEST_CHECKLIST.md)

所有游戏内项目由用户实机验收。构建目录之外的正式实例、存档和上游 JAR 未写入。
