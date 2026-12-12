# 碧海听潮生工作区规则

- 使用 Java 21、Minecraft 1.21.1、NeoForge 21.1.259，Mod ID 为 `flavor_immersed_daily_mari`。
- 两个上游源码目录、原始 jar 和 Registry v1.0 是只读基线。代码和资源只写入附属工程。
- 从 `docs/Coastal_Life_species_registry_v1.1.json` 核对每条的实际 ID、候选 ID、权重及证据。改动同时装订到同名 Markdown，保持顺序和口径。
- 使用 `data/<namespace>/coastal_species/` 定义已实现物种。开发清单用于核对，发布数据只能引用已注册实体和物品。
- 复用已注册实体、原料、料理设施及配方类型。新增实体保持独立 EntityType，遇到通用商品名或授权歧义先核对来源。
- 采集仅在服务端结算，同一实体通过移除状态保证幂等。用原版和通用工具标签支持铲具。
- 静态实体不执行 AI、主动移动或推挤。旧世界补充通过载入区块内有界采样，避免每 tick 扫描区块。
- 生成使用生态标签、连续水深、权重、局部数量与玩家距离检查。保留 FIDA 的 NATURAL 入场限制和采集点冷却。
- 保留图鉴的原生注册、发现和 UI。新增兼容前检查公开数据格式和 API，避免 Mixin。
- 禁止新增潮汐、强制预处理、平行料理系统和整合包硬依赖。分期验证物种，避免批量重复注册。
- 使用 `gradlew.bat build` 构建，`gradlew.bat runData -PupstreamMods=<本地模组目录>` 运行 DataGen，`gradlew.bat runGameTestServer -PupstreamMods=<本地模组目录>` 运行验收。
- 每轮记录实际测试与未覆盖项，文件变动需记录路径和具体行范围。
- 客户端目视测试按当前用户授权执行。本阶段沿用人工验收项。
