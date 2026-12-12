# 碧海听潮生代码架构

0.2.0 已有共享静态 Mob、渲染注册和一次性发放。生成参数集中于 Java 的逐种规则，网具映射和贝类原料分别来自配置与注册类。0.3.0 保留已注册类型和服务端移除后发放流程，将物种级参数收敛到资源重载索引。FIDA 发布版的移动、桶、击杀掉落和 NATURAL 入场条件仍由其原实现管理。

| 入口 | 实际职责 |
|---|---|
| `Mari` | 注册捕捞网、原料和标本、附属海产 EntityType、属性、创造栏、服务端配置 |
| `CoastalSpecies` | NeoForge 资源重载时用 Codec 校验并发布 EntityType 索引及生成定义 |
| `CoastalEcology`、`CoastalSpawning` | 群系及方块标签、连续水深、有界周期抽样、入场和冷却 |
| `CoastalSettings`、`CollectionEvents` | 服务端倍率及区域配置、旧配置迁移、统一分级采集 |
| `CoastalShellfish`、`CoastalMobileSeafood` | 静止可交互 Mob 和活动物种的共享导航移动基类 |
| `CoastalClient` | 烘焙实体网格、注册渲染器和驱动运动动画 |
| `CoastalCuisine`、`CoastalDishes` | 登记普通可食用物品及配料；本附属暂不提供料理摆放 |
| `CoastalData` | 输出生态、方块与兼容标签 |

具体实现见 [物种数据](SPECIES_RUNTIME_SCHEMA.md)、[采集](HARVEST_SYSTEM.md)、[生态](COASTAL_ECOLOGY.md) 和 [生成补充](SPAWN_AND_REGENERATION.md)。

海产用原版水下呼吸实体标签获得水下生存能力。DataGen 将新增生态标签输出到附属工程。生文蛤可从实体采集。兼容配方沿用 FIDA 原 ID，仅替换同类材料的输入。服务器其他数据包仍可按资源优先级覆盖这些配方。公开的数据覆盖点及约定见 [物种定义](SPECIES_RUNTIME_SCHEMA.md) 和 [资源清单](../asset_manifest.json)。
