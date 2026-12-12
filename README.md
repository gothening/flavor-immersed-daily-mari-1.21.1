# 烟火南山：碧海听潮生

Flavor Immersed Daily: mari 0.9.0 · Minecraft 1.21.1 · NeoForge 21.1.259 · Java 21

[English README](README.en.md)

在沙岸、岩岸、暖洋礁区、寒洋和红树林泥滩寻找海产。0.9.0 候选版登记了 55 个实际运行的海产实体，包含 7 个 FIDA 实体，另有 39 种生鲜原料、16 种标本及六类 44 道料理。

## 构建与运行

1. 在 NeoForge 21.1.259 实例的 `mods/` 放入附属 JAR、FID 2026.11.26 和 FIDA 2026.11.15。图鉴为可选兼容，测试组合使用 Biology Dictionary 1.4.0、Architectury 13.0.11 和 Cloth Config 15.0.140。
2. 从源码构建时安装 Java 21 并设置 `JAVA_HOME`。将发布版 FID 和 FIDA JAR 放入附属工程的 `libs/`，或用 `-PupstreamMods=<路径>` 指定目录，再执行 `./gradlew.bat build`。使用同一依赖目录执行 `runGameTestServer` 和 `runData`。

若 NeoForge 主仓库在当前网络不可达，可在命令中指定可达的 Maven 镜像，例如 `-PneoMavenMirror=https://maven.creeperhost.net`。

## 采集与料理

用木棍和线合成捕捞网。持网捕捉活动海产，持铲采集花蛤、竹蛏等埋栖贝类，空手拾取海葵、海胆等静态海产。用原料标签在 FID/FIDA 原有厨具中制作料理，汤锅中的碗装菜使用专用容器槽。

已加载的合适区块可周期补充海产。服务器配置文件 `flavor_immersed_daily_mari-server.toml` 可调整倍率、尝试预算、生成间隔、局部上限、采集冷却和生态区域开关。数据包可覆盖 `data/<namespace>/coastal_species/` 物种定义及群系、方块、食材标签。

参见 [最终物种](docs/FINAL_SPECIES_REGISTRY.md)、[料理](docs/FINAL_FOOD_REGISTRY.md)、[运行时定义](docs/SPECIES_RUNTIME_SCHEMA.md)、[生成配置](docs/SPAWN_AND_REGENERATION.md) 和 [图鉴](docs/BIOLOGY_DICTIONARY_COMPAT.md)。

候选版的客户端美术资源用于功能验证，实际游戏验收范围见 [集中验收清单](docs/FINAL_ACCEPTANCE_CHECKLIST.md)。发布信息见 [变更记录](docs/CHANGELOG.md)、[已知事项](docs/FINAL_KNOWN_ISSUES.md) 和 [美术交接](asset_manifest.json)。

附属授权见 Mod 元数据。NeoForge MDK 模板与 Gradle wrapper 适用 [模板许可](TEMPLATE_LICENSE.txt)。原有 FID/FIDA 模型、动画和贴图由依赖模组在运行时提供，附属自有验证资源通过资源清单登记。

## 名称与当前状态

正式名称为“烟火南山：碧海听潮生” / Flavor Immersed Daily: mari。“烟火南山”遵循上游作者的命名要求；副标题化用唐代张若虚《春江花月夜》“海上明月共潮生”，保留海滨听潮的生活意象。

当前注册 81 个本地物品、48 个本地实体，另复用 7 个上游实体。独立创造模式标签页收录 96 个相关物品；36 项本地料理均为普通可食用物品，不支持摆放。新增图鉴提示按实际采集、掉落和配方数据生成。版本维持 0.9.0，本次更名不代表正式发布。

旧存档须先备份并在副本验证。物品及实体注册别名不等于完整存档迁移；外部配方标签、任务书、脚本和旧版本已放置料理方块需要单独处理。
