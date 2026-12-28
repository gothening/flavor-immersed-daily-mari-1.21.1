# 烟火南山：碧海听潮生

Flavor Immersed Daily: mari 20261213v1 · Minecraft 1.21.1 · NeoForge 21.1.259 · Java 21

[English README](README.en.md)

在沙岸、岩岸、暖洋礁区、寒洋和红树林泥滩寻找海产。20261213v1 登记 55 项物种，包含 48 种本地实体与 7 种 FIDA 实体；保留原有食材与已验收图标，增加 14 道料理、48 种创造模式刷怪蛋和 16 种标本的静态摆放展示。

## 构建与运行

1. 在 NeoForge 21.1.259 实例的 `mods/` 放入附属 JAR、FID 2026.11.26 和 FIDA 2026.11.15。图鉴为可选兼容，测试组合使用 Biology Dictionary 1.4.0、Architectury 13.0.11 和 Cloth Config 15.0.140。
2. 从源码构建时安装 Java 21 并设置 `JAVA_HOME`。将发布版 FID 和 FIDA JAR 放入附属工程的 `libs/`，或用 `-PupstreamMods=<路径>` 指定目录，再执行 `./gradlew.bat build`。实际客户端及服务端交互由用户按 [实机清单](USER_GAME_TEST_CHECKLIST.md) 验收。

若 NeoForge 主仓库在当前网络不可达，可在命令中指定可达的 Maven 镜像，例如 `-PneoMavenMirror=https://maven.creeperhost.net`。

## 采集与料理

用木棍和线合成捕捞网。持网捕捉虾和虾蛄，用铁锭和木棍合成赶海钳并右击活体蟹类或龙虾，持铲采集花蛤、竹蛏等埋栖贝类，空手拾取海葵、海胆等静态海产。用原料标签在 FID/FIDA 原有厨具中制作料理，汤锅中的碗装菜使用专用容器槽。

已加载的合适区块可周期补充海产。服务器配置文件 `flavor_immersed_daily_mari-server.toml` 可调整倍率、尝试预算、生成间隔、局部上限、采集冷却和生态区域开关。数据包可覆盖 `data/<namespace>/coastal_species/` 物种定义及群系、方块、食材标签。

参见 [最终物种](docs/FINAL_SPECIES_REGISTRY.md)、[料理](docs/FINAL_FOOD_REGISTRY.md)、[运行时定义](docs/SPECIES_RUNTIME_SCHEMA.md)、[生成配置](docs/SPAWN_AND_REGENERATION.md) 和 [图鉴](docs/BIOLOGY_DICTIONARY_COMPAT.md)。

候选版的客户端美术资源用于功能验证，实际游戏验收范围见 [集中验收清单](docs/FINAL_ACCEPTANCE_CHECKLIST.md)。发布信息见 [变更记录](docs/CHANGELOG.md)、[已知事项](docs/FINAL_KNOWN_ISSUES.md) 和 [美术交接](asset_manifest.json)。

附属授权见 Mod 元数据。NeoForge MDK 模板与 Gradle wrapper 适用 [模板许可](TEMPLATE_LICENSE.txt)。原有 FID/FIDA 模型、动画和贴图由依赖模组在运行时提供，附属自有验证资源通过资源清单登记。

## 名称与当前状态

正式名称为“烟火南山：碧海听潮生” / Flavor Immersed Daily: mari。“烟火南山”遵循上游作者的命名要求；副标题化用唐代张若虚《春江花月夜》“海上明月共潮生”，保留海滨听潮的生活意象。

当前注册 144 个本地物品、48 个本地实体，另复用 7 个上游实体。独立创造模式标签页收录 159 个相关物品，刷怪蛋位于末尾。50 道本地料理中 10 道支持摆放；凉拌海鞘、炒海葵、海葵天妇罗、海鞘刺身、清蒸藤壶和烤海胆仅为普通食品。16 种标本支持陆地及水下摆放，不释放活体。

食品分类来自明确的游戏设计，而不是物品名前缀。设定为有毒的两种海葵原料及炒海葵具有真实食品组件：中毒 II、反胃 II、失明 II，均为 300 ticks、100%。普通食材标签与有毒输入分离。这些均为虚构游戏机制，不是现实食用建议。

开发扩展入口见 [内容扩展指南](CONTENT_EXTENSION_GUIDE.md) 与项目 `.agents/skills/mari-content-expansion/SKILL.md`。生成诊断仅在开发 JVM 指定 `-Dmari.spawnDiagnostics=true` 时启用，正式默认关闭。

旧存档须先备份并在副本验证。物品及实体注册别名不等于完整存档迁移；外部配方标签、任务书、脚本和旧版本已放置料理方块需要单独处理。

## Minecraft 1.21.1 独立构建

Java 21，NeoForge。libs/ 放入 Argo 和 Patchouli，或用 -PupstreamMods 指向模组目录。检测到本机开拓者日志目录时自动部署，可用 -PtrailblazeModsDir 指定已有测试目录。
运行 `gradlew.bat build`（Linux 使用 `./gradlew build`），按上文追加参数。运行模组需要对应版本 FID。正式包见 releases/，保留该目录以延续当日序号。详见 AGENTS.md。
