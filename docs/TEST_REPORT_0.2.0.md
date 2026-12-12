# 0.2.0 验收报告

Java 21、Minecraft 1.21.1、NeoForge 21.1.259。使用 FID 2026.11.26、FIDA 2026.11.15，与 0.1.0 验收相同。可选图鉴为 Biology Dictionary 1.4.0。

## 测试结果

| 检查 | 结果 |
|---|---|
| 独立构建 | `build` 成功，产物 `build/libs/fid_coastal_life-0.2.0.jar`，44,069 字节。 |
| DataGen | `runData` 成功，栖息地标签供应器完成。 |
| 仅安装 FID/FIDA | 3 项 GameTest 全部通过。 |
| 加装 Biology Dictionary | 3 项 GameTest 全部通过，五种贝类均可按独立 EntityType 查询。验证七种活动目标及五种贝类在采集移除后的发现记录。 |
| 自然生成 | 冷海岩砾底、沙滩、红树林泥底、河流泥底和暖洋岩底的夹具验证了 12 种目标的 NATURAL 生成。测试了权重边界和干燥列拒绝。 |
| 采集 | 七种活动目标可用网获取一份上游原料并扣一耐久。花蛤、竹蛏用铲，皱纹盘鲍、威海扇贝、乳山生蚝用空手。错误工具不结算，重复交互不增加原料。 |
| 烹饪 | RecipeManager 验证五种原料被原炒花蛤、蛏子炒蛋、烧鲍鱼、烤扇贝和蚝油配方接受。炒花蛤的两类原料还验证了匹配与实际装配结果。 |
| 客户端 | 客户端进入隔离世界并初始化图鉴，随后原生 `glfw.dll` 触发 `EXCEPTION_ACCESS_VIOLATION`。用户中止了窗口自动化。四种新增贝类的目视验收未完成。 |
| 基线与产物 | 两套上游源码及 v1.0 Registry 共 9,414 个文件，SHA-256 与 Phase 0 开工前一致。包内包含五张实体纹理、十二份图鉴生成描述，各编译类与 Gradle 输出一致。 |

产物 SHA-256 `30df3d8f7f6db60a4c401cfa5997cd52b33adb7c648463c8f0679597746a21bc`。

阶段决策保留上游商品名。威海扇贝及乳山生蚝有独立兼容实体，虾夷扇贝及太平洋牡蛎的确切对应仍待核定。龙虾沿用 FIDA 原实体及产物。生成测试直接调用自然生成入口。真实旧存档的长时间补充率和多客户端同时捕捉未做长跑。

## 文件级变更

相对于 0.1.0。下表的行号以对应版本的文件为准。二进制资源列出新增大小。

| 文件 | 变更 |
|---|---|
| `src/main/java/com/fid_coastal_life/ManilaClam.java` → `src/main/java/com/fid_coastal_life/CoastalShellfish.java` | 文件更名，类型和构造函数同步改名（旧 9–10 → 新 9–10 行），五种贝类共用静态实现。 |
| `README.md` | 旧 3 → 新 3，旧 5 → 新 5，旧 15 → 新 15，旧 17 → 新 17，旧 19 → 新 19 行。更新版本、采集说明及报告入口。 |
| `docs/ARCHITECTURE.md` | 旧 1 → 新 1，旧 5–9 → 新 5–9，旧 12 → 新 12，旧 14 → 新 14 行。更新 0.2.0 运行结构。 |
| `docs/BIOLOGY_DICTIONARY_COMPAT.md` | 旧 5 → 新 5，旧 8 → 新 8，新增 14–15 行。更新图鉴覆盖范围。 |
| `docs/CHANGELOG.md` | 新增 2–7 行。记录 0.2.0。 |
| `docs/Coastal_Life_species_registry_v1.1.json` | 旧 625 → 新 625–631，旧 865 → 新 871–877，旧 906 → 新 918–924，旧 946 → 新 964–970，旧 987 → 新 1011–1017，旧 1195 → 新 1225–1231，旧 1372 → 新 1408，旧 1374 → 新 1410，旧 1389 → 新 1425，旧 1400 → 新 1436–1442，旧 1434 → 新 1476–1488，旧 1502 → 新 1556–1568，旧 1637 → 新 1703–1709，旧 1677 → 新 1749，旧 1679 → 新 1751，旧 1694 → 新 1766，旧 1705 → 新 1777–1783，旧 1911 → 新 1989–1995 行。补记发布 ID、身份待核项、生成参数。 |
| `docs/Coastal_Life_species_registry_v1.1.md` | 新增 174，新增 247，新增 260，新增 273，新增 286，新增 348，新增 416，旧 412 → 新 419，旧 415 → 新 422，新增 427，新增 451，新增 495，新增 516，旧 508 → 新 519，旧 511 → 新 522，新增 581 行。同步物种边界与 0.2.0 落地状态。 |
| `docs/evidence/brown-crab-dictionary.png` | 新增原创贝类纹理，156,321 字节 |
| `docs/evidence/manila-clam-dictionary.png` | 新增原创贝类纹理，158,559 字节 |
| `gradle.properties` | 旧 4 → 新 4 行。版本升级至 0.2.0。 |
| `src/main/java/com/fid_coastal_life/CoastalClient.java` | 删除旧 21–23，旧 26–29 → 新 23–36，旧 31–33 → 新 38–51，旧 38–41 → 新 56–62，旧 44 → 新 65–69，旧 46 → 新 71，旧 49 → 新 74 行。添加四种贝壳形状、贴图与渲染注册。 |
| `src/main/java/com/fid_coastal_life/CoastalLife.java` | 旧 34–36 → 新 34–47，旧 71 → 新 82 行。注册五种贝类和共享属性。 |
| `src/main/java/com/fid_coastal_life/CoastalSpawning.java` | 新增 22–27，新增 33–46，旧 43 → 新 63，旧 47 → 新 67，旧 49–61 → 新 69–82，新增 87–129，旧 67–68 → 新 131–133 行。接入十二种海产的环境、权重与数量上限。 |
| `src/main/java/com/fid_coastal_life/CollectionEvents.java` | 旧 27–29 → 新 27，旧 31–34 → 新 29–39，旧 37 → 新 42 行。按物种判断铲具或徒手，沿用服务端原料结算。 |
| `src/main/resources/assets/fid_coastal_life/lang/en_us.json` | 旧 5 → 新 5–13 行。新增四种英文名称及图鉴描述。 |
| `src/main/resources/assets/fid_coastal_life/lang/zh_cn.json` | 旧 5 → 新 5–13 行。新增四种中文名称及图鉴描述。 |
| `src/main/resources/assets/fid_coastal_life/textures/entity/bamboo_razor_clam.png` | 新增原创贝类纹理，372 字节 |
| `src/main/resources/assets/fid_coastal_life/textures/entity/fida_oyster.png` | 新增原创贝类纹理，370 字节 |
| `src/main/resources/assets/fid_coastal_life/textures/entity/fida_scallop.png` | 新增原创贝类纹理，274 字节 |
| `src/main/resources/assets/fid_coastal_life/textures/entity/pacific_abalone.png` | 新增原创贝类纹理，366 字节 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/fid_coastal_life.bamboo_razor_clam.json` | 新增 1–9 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/fid_coastal_life.fida_oyster.json` | 新增 1–8 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/fid_coastal_life.fida_scallop.json` | 新增 1–11 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/fid_coastal_life.pacific_abalone.json` | 新增 1–11 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.hairy_crab.json` | 新增 1–8 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.king_crab.json` | 新增 1–10 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.lobster.json` | 新增 1–14 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.mud_crab.json` | 新增 1–10 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.prawn.json` | 新增 1–9 行，图鉴栖息地数据 |
| `src/main/resources/data/fid_coastal_life/biologydictionary/entity_spawn/flavor_immersed_daily_argo.swimming_crab.json` | 新增 1–9 行，图鉴栖息地数据 |
| `src/main/resources/data/minecraft/tags/entity_type/can_breathe_under_water.json` | 旧 3 → 新 3–9 行。将新增贝类纳入水下呼吸类型标签。 |
| `src/test/java/com/fid_coastal_life/CoastalGameTests.java` | 新增 15–18，旧 61–82 → 新 65–67，旧 94–96 → 新 79–80，旧 98 → 新 82，旧 110 → 新 94，旧 129 → 新 113，新增 117–237 行。覆盖十二种生成和采集、五种原料与图鉴。 |
| `build/libs/fid_coastal_life-0.2.0.jar` | 新增 Gradle 发布产物，44,069 字节。 |
| `docs/TEST_REPORT_0.2.0.md` | 新增 1–62 行，测试与文件变更。 |
