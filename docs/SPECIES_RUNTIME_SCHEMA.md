# 运行时物种定义

服务端在首次载入世界及资源重载时读取 `data/<namespace>/coastal_species/<path>.json`。数据包路径就是物种唯一 ID。当前发布数据为 55 项，关联 48 种本地实体与 7 种 FIDA 实体；历史开发 Registry 不代替实际运行数据。

| 字段 | 含义 |
|---|---|
| `entity`、`ingredient` | 分别解析为已注册 EntityType 和非空气物品 |
| `reuse_upstream` | 上游实体填 true，附属自己的实体填 false |
| `static`、`harvest` | 静态实体使用 hand 或 shovel，活动虾类或虾蛄使用 net，蟹类及龙虾使用 tongs |
| `food_category` | 食材分类 ID。扩展生成器按参考物品和适用标签扩展新原料 |
| `spawn.order` / `weight` | 同栏抽签的稳定顺序与权重，默认顺序 1000，权重 1–10000 |
| `spawn.group_size` / `max_depth` | 每次最多生成 1–4 只；水深上限 0–64 格，按物种设定，不将全部物种扩大到深海 |
| `spawn.min_depth` | 最浅连续水深，默认 1 格。0 允许在有可支撑基底的干岸尝试。需与 `max_depth` 同在 0–64 范围内，且不超过其值。 |
| `spawn.local_cap` / `renew` | 局部同种上限 0–64，renew 决定是否参加附属周期补充，默认 true |
| `spawn.habitats` | 1–12 个备选栖息地。每项需要 region、至少一个 substrates 方块标签，可另设 biome_filter 群系标签 |

参考 `manila_clam.json`（附属静态实体）和 `prawn.json`（上游活动实体）。省略 spawn 时只走采集。substrates 及 biome_filter 写标签 ID，省略 `#`。

NeoForge 通过服务端资源监听加载 JSON，DFU Codec 负责范围与结构校验。解析失败、未知 EntityType、未注册原料、重复 EntityType 会记录条目并跳过。同 EntityType 的冲突依物种 ID 字典序取首个有效项。高优先级数据包可按同资源路径覆盖定义。检查结束后一次性发布不可变索引。
