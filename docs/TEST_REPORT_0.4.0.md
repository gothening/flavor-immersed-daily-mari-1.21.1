# 0.4.0 测试报告

Java 21.0.11、Gradle 9.2.1、Minecraft 1.21.1、NeoForge 21.1.259。FID 2026.11.26、FIDA 2026.11.15。图鉴组合增加 Biology Dictionary 1.4.0、Architectury 13.0.11、Cloth Config 15.0.140 及 Patchouli 93。

| 检查 | 结果 |
|---|---|
| 0.3.0 复跑 | Gradle 构建、DataGen、7/7 GameTest。原 JAR SHA-256 与 0.3.0 报告一致。 |
| 0.4.0 最小依赖组 | Gradle 构建、DataGen、8/8 GameTest，加载 41 个运行时物种定义。 |
| 0.4.0 图鉴依赖组 | 8/8 GameTest，加载 41 个物种定义。逐个检查 34 个静态 EntityType 的图鉴登记、实例创建与采集发现记录。 |
| 逐种采集 | 34 个静态实体均由基类创建，可交互、无 AI、水下呼吸、无推挤。错工具不结算，正确交互只结算一次，徒手和铲具行为以及耐久符合定义。 |
| 模型与打包 | 29 个新模型各有独立 UV 贴图。逐面检查 UV 范围与不透明区域，28 个本地图标和物品模型全部齐全，图标均为独立 16×16 PNG。JAR 内无上游 jar、临时缓存及 GameTest 结构。 |
| 上游回归 | 原五种贝类、七种活动实体、炒花蛤、重载、补充逻辑和上游 NATURAL 入场回归均通过。保留旧项抽样顺序，扩展项按 Registry 编号排在旧项之后。 |
| 客户端验证 | 核对上游原图与 [静态图标图集](evidence/static-seafood-study.png)。图集为离线美术检查图。真实客户端水下渲染、图鉴模型页、命中框、半埋高度列为集中目视验收。 |

## 数量与命名

Registry v1.1 的 32 个静态条目均有实现。另保留威海扇贝及乳山生蚝两项既有商品名实体，静态实际注册共 34 个。虾夷扇贝、太平洋牡蛎使用独立 ID 和独立原料，上游两个商品名的学名仍未核定。文蛤沿用已注册原料，马粪海胆与刺参使用核实的 FIDA 原料。

模型参考 FIDA 的原版 ModelPart 网格、UV 布局和像素密度，物种按各自口盘、棘刺、壳肋等构造制作。玻璃海鞘以浅色反光像素表现透明感，使用现有静态实体渲染通道。静态实体沿用已有采集和浅水补充机制。本阶段水深和单物种上限取自栖息类型及 Registry 稀有程度，跨物种总体密度留待 0.6.0。

## 证据

最小组运行 `gradlew.bat --offline runData build runGameTestServer -PneoMavenMirror=https://maven.creeperhost.net -PupstreamMods=<仅 FID/FIDA 的目录>`。图鉴组在隔离依赖目录单独运行 `runGameTestServer`。完整日志归档于 `release_archive/test-logs-0.4.0.zip`。

发布 JAR SHA-256 `6655f3f1c4c46bdd9eaa7e6a10a0e6c5358c217fc5c99c7e396a17454e39940e`。文件的增删改行号见 [逐文件清单](FILE_CHANGES_0.4.0.md)。
