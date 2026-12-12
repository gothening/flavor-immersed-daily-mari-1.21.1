# 0.7.0 食材与配方兼容报告

构建、DataGen 及两套依赖下各 14/14 项 GameTest 均通过。实际加载的 55 条物种定义中，39 项产出食材，16 项产出收藏标本。GameTest 核对每个食材的细类和通用海鲜标签，以及收藏物品的排除情况。

使用 FID/FIDA 发布 JAR 的配方和原料核对。FID 的 fid:fish 是原版鱼类集合，海岸拾趣在自己的命名空间提供 15 个细类、2 个特定替代标签和 1 个通用海鲜标签。兼容 41 个 FIDA 配方，涉及 19 个已有产物。实际替换对象和用料见 [兼容清单](SEAFOOD_COMPATIBILITY_0.7.0.md)。

GameTest 从 RecipeManager 获取 41 个覆盖配方，用每个对应标签成员作为实际输入，检查 matches、assemble、产物数量和加工类型。离线比对原配方和覆盖配方，确认仅替换目标食材且原结果、设备、其他材料、时长、容器和调味设置相同。逐台设备的交互仍属集中人工验收范围。

0.3.0 基线和 0.7.0 两套环境分别出现同一组 75 个上游失败配方 ID，附属未新增解析错误。失败原因记录见 [上游配方诊断](UPSTREAM_RECIPE_DIAGNOSTICS.md)。原始日志见 release_archive/test-logs-0.7.0.zip。逐文件行号见 [变更清单](FILE_CHANGES_0.7.0.md)。

发布 JAR SHA-256 4382cba299c64c51f4c70b2722f81c2cd297dde50762b4da377d7f4d218af8f9.
