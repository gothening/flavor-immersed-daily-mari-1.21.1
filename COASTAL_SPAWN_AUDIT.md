# 20261214v5 滨海生态审计

## 实机包证据

读取开拓者日志 As We Trailblaze 0.0.7 中装有 Mari 20261214v4 的实例。Spawn 4.0.8 的 SpawnEntityType 注册 0.4 × 0.2 的 WATER_DECORATION 蛤蜊。spawn-server.toml 没有 clam 专项。所有已装 JAR 的 biome_modifier 中只有 data/spawn/neoforge/biome_modifier/add_clam.json 直接引用该实体。neoforge:add_spawns 权重 50，每群 4–12。clam_spawns 标签含原版海洋、沙滩及 Spawn 石岸、热带岛、火山岛和沙岛。Clam.checkSurfaceWaterAnimalSpawnRules 检查海平面以下范围。已证实有原版 NaturalSpawner 路径，未能排除额外脚本或其他间接来源。

Spawn 使用独立类别。Mari atLocalCap 只计物种注册表内活体、相关礁穴和埋沙记录。普通鱼类与蛤蜊不直接进入此局部统计。活动海产还受原生类别容量限制。拥挤可能影响空间和安全上限，缺少实机失败计数，无法据此认定直接冲突。新过滤器仅在主世界 NATURAL / CHUNK_GENERATION 且非存档重载的 spawn:clam 入场时生效，岸滩和近海表层保留 25%，其余不动。没有链接 Spawn 类。实际保有量还受补刷影响。

FID 2026.11.26 未发现同名独立 Spawning 类，FIDA 2026.11.15 带 AnimalSpawning、AquaticSpawningHandler。沿用既有七种上游桥接与自然入场约束，四种龙虾只走授权洞穴，四种原版鱼保留原自然入场 1/4 逻辑。实际生成原因、其他模组事件次序及数量需实机验证。

## 低密度原因与修订

旧版每玩家每 200 ticks 仅 1 次，站在浅滩才翻倍。边长 57 格的采样方形还需剔除半径 8 以内、28 以外、不可用列、冷却、空签、碰撞和上限。inspect 原本按连续水体计深，允许一格水，未发现统一要求完全浸没。物种缺省 min_depth 为 1，裸地本来就只适合少量蟹类及专用埋沙路径。稀疏沙地替换也压缩了钻沙选址。

保留玩家分组和每维度每 tick 默认 8 列上限。按采样列在额外抽样轮次中分数放行，一格水 3、裸浅滩 2、两格水 1.5、普通岸 1.25、其余 1 倍。基准为旧尝试量，上限及候选失败会减少最终产量。默认 32 格局部静态 18、活动 12，收获冷却 200 ticks，另有近处 128 Mob 保护。海藻土地面对应泥底匹配，保留区域筛选。对海平面露天浅水使用浅滩群系或通往海洋的连续水源近似，无法识别所有玩家仿造的海岸。水深测量和候选筛选没有依赖沙块自身流体。

[55 种详细条件与预算](COASTAL_SPECIES_BUDGET.json) · [料理用途](ALGAE_RECIPE_AUDIT.md) · [地表](COASTAL_WORLDGEN_REPORT.md) · [海浪](WAVE_WASH_AUDIT.md)
