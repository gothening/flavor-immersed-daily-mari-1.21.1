# 0.6.0 生态与生成测试报告

DataGen 单独运行后构建，确认新珊瑚基底标签进入 0.6.0 JAR。FID/FIDA 组合和含 Biology Dictionary 1.4.0 组合各通过 13/13 项 GameTest。

55 个可用实体在人工构造的适宜群系和基底上均通过生产 NATURAL 入场。逐种测试按 tick 分开，使用该 tick 的原版活动类别限额。另测已加载区块补充、采集冷却、最近玩家距离、邻近玩家共用预算及静态和活动的独立上限。

## 五类栖息地定点测试

GameTest 布置 7×7 已加载水底，固定随机种子。每个倍率重复使用初始空场和同一随机种子，各做 24 次生产函数抽样。新增海产保存到本轮结束，统计其数量、构成与耗时。默认和高倍率可因同位置、类别及局部数量限制遇到拒绝。

| 场景 | 抽样次数／倍率 | 0.25 倍成功 | 1 倍成功 | 2 倍成功 | 1 倍每列实体数 | 1 倍耗时 ms |
|---|---:|---:|---:|---:|---:|---:|
| 沙质海岸 | 24 | 3 | 18 | 19 | 0.367 | 6.844 |
| 岩石海岸 | 24 | 8 | 18 | 21 | 0.367 | 3.991 |
| 温暖珊瑚礁 | 24 | 7 | 15 | 13 | 0.306 | 3.053 |
| 寒冷海洋 | 24 | 2 | 17 | 20 | 0.347 | 2.278 |
| 红树林泥滩 | 24 | 4 | 15 | 18 | 0.306 | 2.914 |

### 默认倍率的物种构成

- 沙质海岸 · asiatic_hard_clam=3, chinese_razor_clam=2, common_starfish=1, fida_scallop=1, fiddler_crab=2, hermit_crab=2, manila_clam=2, sea_whelk=1, swimming_crab=2, yesso_scallop=2。
- 岩石海岸 · acorn_barnacle=2, beadlet_anemone=3, blue_mussel=1, brown_crab=1, common_starfish=1, fida_oyster=1, giant_green_anemone=2, lobster=1, pacific_oyster=1, sea_pineapple=1, sea_whelk=2, stalked_sea_squirt=1, strawberry_anemone=1。
- 温暖珊瑚礁 · acorn_barnacle=2, glass_sea_squirt=1, lobster=2, red_sea_squirt=1, slate_pencil_urchin=2, slipper_lobster=2, snakelocks_anemone=2, variegated_abalone=3。
- 寒冷海洋 · acorn_barnacle=2, blue_mussel=2, common_starfish=2, giant_green_anemone=3, horse_dung_urchin=1, japanese_sea_cucumber=1, pacific_abalone=1, purple_sea_urchin=1, red_sea_urchin=1, sea_pineapple=1, yesso_scallop=2。
- 红树林泥滩 · bamboo_razor_clam=1, chinese_razor_clam=2, fida_oyster=2, fiddler_crab=2, japanese_mantis_shrimp=1, manila_clam=1, mud_crab=1, pacific_oyster=2, prawn=1, swimming_crab=1, whiteleg_shrimp=1。

最小组独立调度夹具进行了 32 次列抽样，共 19.074 ms，当时加载 1802 个区块。数字包含抽签、基底、邻近玩家与存量检查。回归测试确认远程样本保持未加载。

检测范围为 GameTest 人工地形和已生成区块中的补充入口。未建立长期自然世界样本、连续真实多人测量或客户端帧率基线。

发布 JAR SHA-256 f1bf84026613cee681166728d930423b20db121150ad710f0b2f6a4ef9b291fb。原始日志见 release_archive/test-logs-0.6.0.zip，变更行号见 [逐文件清单](FILE_CHANGES_0.6.0.md)。
