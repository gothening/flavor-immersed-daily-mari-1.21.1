---
name: mari-content-expansion
description: Extend Flavor Immersed Daily mari with ingredients, foods, dishes, specimens, species or tools using the existing build-time content manifest, FID cooking devices, native pixel derivatives and real NeoForge food components. Read this skill first when adding Mari items from an ID and Chinese name, expanding recipes, adding eggs or placeable displays, or auditing generated content.
---

# Mari 内容扩展

正式名称：烟火南山：碧海听潮生 / Flavor Immersed Daily: mari。命名空间仅使用 `flavor_immersed_daily_mari`。基线为 Minecraft 1.21.1、NeoForge 21.1.219、Java 21；不使用后续版本的 CONSUMABLE API。

## 入口与已有系统

1. 读取工程 `AGENTS.md`、`content/mari_content.json`、`content/baseline_ids.json`。先检索 Mari、CoastalCuisine、CoastalDishes、StaticSeafood、MobileSeafood、CoastalSpecies 和实际资源，避免重复注册。
2. 六类物品模板及四类世界内容模板位于本 Skill 的 `templates/`。以 `content/mari_content.json` 为构建期定义来源；`tools/content/generate.py` 生成 Java、配方、模型、标签、翻译和图鉴提示元数据。Minecraft 注册表冻结后不能靠普通数据包注册新物品。
3. 用户只给 ID 和中文名时，由 agent 查找实际最接近的模板，补全英文、设备、配方、食品属性、容器、标签、美术和 Tooltip；不把补全工作退回给用户。实质性新玩法缺少依据时写入 `pending`，不得把待定设计当作已确认。生成器拒绝未解决的 pending。

## 可执行流程

在工程根运行（工具解释器独立于 ComfyUI）：

```powershell
$py = '.agents/tools/.venv/Scripts/python.exe'
& $py tools/content/draft.py new_item_id '新物品中文名' --template sea_anemone_soup --en-us 'New Item Name'
```

这只写 `content/drafts/new_item_id.json`。审查并修改草稿，确认后删除 `pending`，将该记录加入 `content/mari_content.json` 的 `extra_content`。旧 ID 不改名。模板为 `ingredient`、`food`、`dish`、`specimen`、`species`、`tool`；已有料理也可以直接作为模板 ID。

1. 查当前 FID/FIDA 注册及 JSON，而非凭物品名猜输入。FID 料理类型为 `fidworkblock:cooking`；设备和输入格式见 [运行约定](references/runtime.md)。FIDA 技术标识始终为 `flavor_immersed_daily_argo`。
2. 以相近已注册料理的营养值、饱和度、时间和容器为基准。无生存获取方式的普通物品不得直接发布；刷怪蛋明确为创造模式专用。
3. 在 `content/art/<id>.png` 准备原生图标。先读取项目 `native-pixel-art/SKILL.md`；用 `tools/content/art.py` 中网格保存/重新打开验证流程。源贴图来自 FID/FIDA 或已批准 Mari 资产；保留容器、描边和像素簇，定向改核心食材。不能完全逐像素共用不同用途的图标。保留来源、网格、色板、原生及 8 倍预览。禁止平滑缩放、无意义量化、随机噪点和新 LoRA 训练。
4. 可摆放料理须有独立 UV、`content/models/<id>.json`、`content/model_textures/<id>.png`。先读取 `mc-blockbench-art-cn/SKILL.md`；所有三维操作通过 Blockbench MCP。`tools/content/model_plans.py` 发出容器与食材建模参数，不能把二维图标当模型 UV。未合格三维资产不得冒充通过验收。
5. 标本填写真实 entity ID；统一标本方块复用原实体渲染器，仅在客户端创建不入世界的静止预览，没有 AI 或释放活体。新品种必须有独立 EntityType、物种数据、真实模型/纹理及测试；不得复制其他物种完整模型凑数。
6. 本地实体自动注册 `<species_id>_spawn_egg`。需要 `content/art/eggs/` 的完整彩色 16×16 PNG，父模型为 `minecraft:item/generated`，没有 tint index。只加本地实体，保留 FIDA 现有蛋。新增蛋在标签页末尾、无生存配方，必须实际使用生成实体。
7. 运行生成与检查：

```powershell
& $py tools/content/generate.py --dry-run
& $py tools/content/generate.py --apply
& $py tools/content/generate.py --check
```

第二次 apply 应为 0 修改。每次事务的旧内容在 `content/.history/<transaction>.json`；独立撤销：`--rollback <transaction>`。先核对不存在后来修改，再回滚。不能用全工程 reset 撤销单项内容。

## 食品与毒性

使用 `MariFoods.food` / `MariFoods.material` 生成 `DataComponents.FOOD`，真实 `FoodProperties` 为唯一依据。有毒输入和料理：poison、nausea、blindness 各概率 1、amplifier 1、300 ticks。保留营养、饱和度、食用时长和容器；严禁仅写 Tooltip 或食用事件制造假效果。分类依据是物种食品定义，不是 specimen 前缀。

普通和有毒食材标签分离。固定有毒料理输出有毒组件；普通配方及递归标签不得接收有毒 Mari 输入。动态组件继承需先验证 FID 与 JEI，不能假设支持。游戏设计不构成现实食用建议。

## Tooltip、创造栏与翻译

统一元数据进入 `data/<namespace>/item_guide/main.json`；CoastalGuide 在服务端读取实际配方、物种生成、掉落和捕捞资源，登录/重载同步客户端。复用实际栖息数据，不另建一套生成规则。所有生存物品显示真实获取途径；标本补充摆放用途；刷怪蛋说明创造获取及对应生物。所有键在 zh_cn 和 en_us 同时存在，不能用注册 ID 当玩家文案。

独立标签页 ID `flavor_immersed_daily_mari:main`，保持斑节对虾图标和玩法排序。上游物品原标签页不移除，本地物品不追加进原版分类。

## 必须验收

1. 注册 ID 无冲突；配方输入、结果、设备、容器及标签都存在；图标原生尺寸/Alpha/模型引用合法；新图无无效完全复用；食品组件符合声明；双语翻译齐全。
2. Java 21 设置见 [运行约定](references/runtime.md)，正式交付执行 `clean build burrowTest`，GameTest 由用户在实机阶段选择执行。回归原有捕捞、生态、配方、别名、图鉴；新增功能留真实游戏测试。测试新增内容时用独立副本，证明 dry-run、幂等、回滚和构建行为，不在正式内容中遗留 probe。
3. 启动独立客户端和 Dedicated Server。实际验证制作/食用/毒性/JEI/图鉴/摆放/回收/保存/刷怪蛋；真实 F2 截图。不能把 PNG 文件、编译或服务端测试当作客户端美术验收。
4. 交付注册/食品/来源/覆盖清单、版本 JAR 与 SHA-256、日志、截图和文件变更具体行号。保留旧 JAR、源资源与事务备份；不覆盖用户正式整合包或存档。

## 浅滩批量模板与验收

1. draft.py --template plant 在草案中提供 kind、climate 和 pending。kind 取 fern、moss、carpet 或 algae。确认双语、含水、掉落和繁殖后移除 pending，写入 plants。苔藓块与地毯使用同前缀的 _block 和 _carpet。terrain、multiblock、biome 生成结构化设计草案，分别核对 sand.py、reef.py、ShoalWorldgen 和实际数据包入口，需手工接入对应运行时代码，不放进 extra_content。
2. species 的 ecology_modes 由 species_data 决定。裸露为 open，burrow_waters 追加 burrow。reef_role 可用 guest、crab、lobster，后两者需 tongs；全球限定龙虾只用 reef。受击逻辑由 Reefs 处理。sync_shoal_dictionary 仅在已验证适生路径时使用，图鉴只写已有字段；手册更新与配方、Tooltip 同步核对。
3. tools/content/plants.py 批量导出模型、剪刀掉落、标签、配方和 GeneratedPlants。剪获植物单向加工为独立 ingredient，禁止叠加原料掉落。食品使用 dish，保留原版和上游标签证据。新图用 art.py 的 save 和 sheet。shore_art.py 是本批原生网格源脚本，默认拒绝覆盖，非例行生成命令。
4. 用项目虚拟环境执行 generate.py --dry-run、--apply、--check（均传 --upstream-mods），复核 content/shore_registry.json 和 content/art/shore_contact.png。运行 tools/content/test_shoal_baseline.py，再按任务要求做增量编译。正式交付使用 21.1.219 和 Java 21 执行 clean build，先备份历史 JAR。离线阶段实机验证交由用户。

## 赶海指南维护

只有引入新玩法、新工具或新的非显而易见机制时才更新教程。普通物种、食材、料理只同步图鉴、Tooltip 和配方。双语正文位于 content/guide_bilingual.txt，同一行以竖线分隔两种语言。按段落容量维护 tools/content/guide.py 的分页，生成后检查 art/coastal_guide.html、引用、配方条件和默认开放状态。智库直接发现同一本书，禁止重复维护正文。

## 赶海指南图文核对
具体物品按纵向单行介绍，左侧单个实际图标，右侧本地化名称和短说明，每页建议 3～5 行。禁止顶部图标墙、装饰性配图及正文注册 ID。同条目避免重复，抽象机制用纯文字。优先用游戏资源和 Patchouli 原生组件，禁止重画已有物品、方块、生物或结构，禁止制作偏离实机的教学动画。复杂机制用真实模型配简短说明，多方块按实际成员和状态展示。新玩法涉及手册时同步核对双语正文、图文对应、分页和资源链接，运行 guide.py 和打包后的 audit_guide.py。离线预览不能代替实机验收。

正文行用 中文|English，物品行用 id 中文名|English name|短说明|Short note，实体行以 !实体路径 加空格开头，结构行以 % 加空格开头，单独 / 用于区分小节。维护双语同序，模板在 en_us 和 zh_cn 同步。预览按组件坐标生成，核对图文一一对应、换行、无重叠、实体说明和多方块成员。修改布局后清理已无引用的旧生成模板。

发行前运行 test_shoal_baseline.py、test_extension.py、audit_guide.py 与 audit_release.py。扩展测试使用临时副本，显式传入原有 Blockbench 验证素材目录。

## 20261214v5 实机反馈修订（覆盖早期冲突项）

海藻沙及气孔沙取消自身含水。自然和骨粉蔓延要求上方原版静止水源、同高度水平四邻至少一个水源及目标沙上方水源，裸露或缺水保留现状。世界生成和海藻土类草蔓延独立。海藻土接入泥底及滨海刷新。覆盖率、生态倍率、Spawn 蛤蜊保留率、立体浪与退潮冲岸参数见 CoastalSettings 的 shore 节。潮汐不改变水位，允许显式白名单自然实体退潮上岸。新增食材按真实配方或标签反查用途，手册逐行对应实物。每轮核查生成器幂等性、水源邻域、照明和碰撞，实机由用户验收。
