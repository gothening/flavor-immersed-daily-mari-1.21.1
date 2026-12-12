# 0.9.0 候选版验收报告

| 项目 | 实测 |
|---|---|
| 构建 | Java 21.0.11、NeoForge 21.1.259。DataGen、Gradle 构建成功。 |
| GameTest | FID/FIDA 组合 16/16。加装 Biology Dictionary 1.4.0 组合 16/16。 |
| 实体与采集 | 55 个运行时定义可加载，逐种通过生产自然生成入口、采集或捕捞和图鉴登记。新增活动实体另测导航和击杀掉落。旧采集回归覆盖错误工具、满背包、耐久、主副手和竞争请求。 |
| 生成和存储 | 五类生态夹具、三档倍率、局部限额、已加载区块补充及邻近玩家共享预算通过。55 个实体 NBT 保存与重建保持类型、UUID 和位置。 |
| 食材及料理 | 39 个食材、16 个标本，41 个兼容配方，六类 44 道菜。36 道新增菜通过配方、食用和摆放，原装厨具及容器回收经过专项测试。 |
| 发布完整性 | 核对资源和安装依赖，正式 JAR 只含附属运行时代码与资源。上游源码和原始 JAR 哈希一致。 |

JAR SHA-256 `e04f7029d1226bb60cdf15c7e2749211ff18d5e2d96352bd7018b616c6414b54`。原始日志见 `release_archive/test-logs-0.9.0.zip`。阶段归档内还提供可恢复的源码快照。文件变动及具体行号见 [逐文件变更清单](FILE_CHANGES_0.9.0.md)。

- [最终物种](FINAL_SPECIES_REGISTRY.md)、[料理](FINAL_FOOD_REGISTRY.md)、[食材配方](FINAL_TAG_AND_RECIPE_MATRIX.md) 与 [生态分布](FINAL_ECOLOGY_DISTRIBUTION.md)
- [兼容性](FINAL_COMPATIBILITY_REPORT.md)、[性能](FINAL_PERFORMANCE_REPORT.md)、[资源核对](FINAL_VISUAL_RESOURCE_AUDIT.md)、[上游完整性](UPSTREAM_INTEGRITY_REPORT.md) 与 [已知事项](FINAL_KNOWN_ISSUES.md)
- [集中人工验收](FINAL_ACCEPTANCE_CHECKLIST.md) 与 [美术交接](../asset_manifest.json)
