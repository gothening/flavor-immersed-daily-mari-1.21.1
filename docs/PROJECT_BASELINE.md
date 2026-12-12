# 项目基线

中文名 **烟火凡人心：海岸拾趣**，英文名 **Flavor Immersed Daily: Coastal Life**。独立附属 0.9.0 候选版。Minecraft 1.21.1、NeoForge 21.1.259、Java 21，Mod ID `fid_coastal_life`。

原作者的「附属模板」目录提供 PSD、背景和标志，上游 ModDevGradle 与所附 NeoForge MDK 提供代码工程结构。该美术模板没有设定 Mod ID，沿用用户给定命名。

物种依据 Registry v1.0 的 53 项与 Registry v1.1 的源码审计补项。三种采集方式为徒手 H、网具 N、铲具 D。每种独立收集物种对应独立 EntityType，食材优先复用真实注册 ID。纯收藏物种保持独立收藏价值。食材直接进入上游料理。

生态覆盖沙质海岸、岩石海岸、暖洋、寒洋和红树林泥滩。运行时加载 55 种海产，Registry v1.1 的 54 项中有 53 项实现，欧洲龙虾身份待核，另保留威海扇贝与乳山生蚝。六类 44 道菜使用上游料理系统。

图鉴使用 Biology Dictionary。潮汐、季节、平行灶台、强制预处理和整合包硬依赖均超出基线。
