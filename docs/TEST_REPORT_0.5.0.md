# 0.5.0 测试报告

Java 21.0.11、NeoForge 21.1.259，FID 2026.11.26、FIDA 2026.11.15。可选组安装 Biology Dictionary 1.4.0、Architectury 13.0.11、Cloth Config 15.0.140、Patchouli 93。

| 检查 | 结果 |
|---|---|
| 构建与 DataGen | 两项均通过。JAR 声明版本 0.5.0，加载 55 个定义。 |
| GameTest | 最小组 11/11、图鉴组 11/11。两组均保留此前采集与生态回归。 |
| 新增 14 个活动实体 | 对每种在构造栖息地用生产生成函数执行 NATURAL 入场。测试水中或陆上导航与位移，空手拒绝，捕捞成功后只扣一次耐久，只产出一件物品，重复捕捞拒绝，玩家击杀产出配置物品。 |
| 图鉴 | 逐种测试独立实体登记、图鉴实例创建和捕捞后发现状态。 |
| 客户端资源 | JAR 中的 43 个新老分段网格均核对 UV；14 个活动网格包含步足、尾节或触角动画段。41 个本地图标全部为独立 16×16 像素资源。图标见 [活动海产图集](evidence/mobile-seafood-study.png)。 |

水陆切换动作、实际轮廓和图鉴展示列入集中客户端验收。泳动导航测试在水状态刷新后请求路径，验证位移及水陆条件。生产漫游可在测试期间换向。椰子蟹限干岸，招潮蟹和寄居蟹用两栖导航，海床生物在水中使用下沉量维持贴底。

保留 7 个 FIDA 活动实体。Registry #34 欧洲龙虾保持冻结，FIDA 泛称龙虾可能已覆盖其身份，缺少作者或学名证据。其余 14 个未实现活动条目全部接入。口虾蛄使用 FIDA 已注册原料，其余新注册 13 个食材和标本。

复现用 `gradlew.bat --offline runData build runGameTestServer -PneoMavenMirror=https://maven.creeperhost.net -PupstreamMods=<FID/FIDA 隔离目录>`，将模组目录换成图鉴依赖组后另跑 `runGameTestServer`。原始日志归档于 `release_archive/test-logs-0.5.0.zip`。

发布 JAR SHA-256 `dd8bae8b3f22436de3e4e5d7b823808124d5a05ae2e7fc74aff28ad08cb47a4d`。变更行号见 [逐文件清单](FILE_CHANGES_0.5.0.md)。
