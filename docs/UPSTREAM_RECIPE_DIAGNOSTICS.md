# 上游配方诊断

重新对照 0.1.0、0.2.0 和 0.3.0 独立运行日志。基准为 FID 2026.11.26、FIDA 2026.11.15 和 NeoForge 21.1.259。按 RecipeManager 输出的配方 ID 与直接异常原因比对。

| 原因 | 配方数 | 示例 |
|---|---:|---|
| 上游元数据声明可选，本环境未安装 | 4 | FID 发布 jar 的 `META-INF/neoforge.mods.toml` 将 `botanypots` 声明为 optional |
| 本环境未安装，未列在两份上游发行版的依赖元数据中 | 24 | `kaleidoscope_cookery` 10、`farmersdelight` 6、`expandeddelight` 2、`bakeries` 2、`casualnessdelight` 2、`adorablehamsterpets` 2 |
| 已加载上游模组自身的注册表缺少引用物 | 46 | `flavor_immersed_daily:yunyimaking` 引用 `flavor_immersed_daily:yunyiselfsdelight` |
| 上游 JSON 使用无效资源 ID | 1 | `flavor_immersed_daily:crop_conversion/hami_melon` 含有两个冒号的 `pamhc2crops:fruitsdelight:hamimelon` |
| 附属配方覆盖或其他 | 0 | 捕捞网配方与 FIDA 炒花蛤覆盖无解析错误 |

配方引用这些外部材料，但其存在不影响本附属所需的注册项。安装各外部模组后的配方可用性仍需按具体组合检验。内部缺引用项在当前发布组合中无法制作。其余配方可正常载入。附属回归覆盖炒花蛤的匹配与产物，以及五种原料对既有配方的匹配。

复核入口为各版本 `coastal-neo259-minimal.log`、`coastal02-minimal.log`、`coastal03-minimal.log` 和 `coastal03-dictionary.log`，均位于本机临时目录。查找 `Parsing error loading recipe` 并取下一行异常。源配方及发布 jar 作为只读证据。保留上游日志和失败配方原样。
