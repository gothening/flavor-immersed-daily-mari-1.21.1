# 已核实的运行约定

- `content/mari_content.json` 中 extra_content 为新内容；food_profiles 为现有原料明确分类；specimens 为物品 ID → EntityType；placeable_existing_dishes 为已有料理的摆放名单。现有成熟注册代码保留，生成定义通过 GeneratedContent 接入。
- FID 设备：wok 炒锅、pot 汤锅、steambox 蒸箱、dryer 变温烤箱。dryer 的烤制配方必须写 `mode: oven`；省略会进入干燥模式，不能通过烤箱模式实际制作。
- 汤锅容器使用 recipe.container，实际放入设备容器槽；其他配方需要碗时按当前设备真实实现添加 bowl ingredient。完成实际设备测试才能声称可制作。
- 生物图鉴文件名解析 `<namespace>.<entity_path>.json`，随后将点转成冒号。48 个本地条目使用新命名空间，7 个 FIDA 条目保留上游 ID。
- JEED 2.3.5 的 EffectInfo 直接枚举 FoodProperties.effects()。无需假 Tooltip 兼容；是否在实际 JEI 界面显示仍需客户端检查。
- 物品图标全彩 PNG 使用 generated 父级，没有 tint index；白色蛋色值仅作为身份变换的备用值。
- M1 RC 的可摆放料理名单为 10 项。六项取消摆放的料理保留普通食品、二维图标、配方和真实毒性组件；不可重新勾选 placeable 或恢复其方块资源，除非用户另行授权。
- 生成器通过 content/generated_files.json 记录所有权并清理过期生成资源，删除也纳入事务回滚；不清理未知源文件。新增物种水深 Codec 范围 0–64，通常保持相近物种的浅水范围，仅有设计依据时扩展。确定性内部调用不能代替 LevelTickEvent.Post 的真实生成证据。

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
$env:GRADLE_USER_HOME='D:\04_Programmes_of_coding\GradleUserHome'
.\gradlew.bat --offline clean build '-PupstreamMods=<实际依赖目录>' '-PneoMavenMirror=https://maven.creeperhost.net'
.\gradlew.bat --offline runGameTestServer '-PupstreamMods=<实际依赖目录>' '-PneoMavenMirror=https://maven.creeperhost.net'
```

只读取上游源码及 JAR；测试依赖复制到独立实例。不能把正式整合包目录当输出目录。
