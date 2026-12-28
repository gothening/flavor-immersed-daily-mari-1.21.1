# Mari 内容扩展指南

项目：烟火南山：碧海听潮生 / Flavor Immersed Daily: mari；Mod ID `flavor_immersed_daily_mari`；Minecraft 1.21.1、NeoForge 21.1.219、Java 21。

新增任务先读取 [.agents/skills/mari-content-expansion/SKILL.md](.agents/skills/mari-content-expansion/SKILL.md)。六种类型模板、实际工作流程和设备约定均随工程提供。成熟运行时保留，新增定义在构建期生成，不能在注册表冻结后通过数据包注册新物品。

1. 给出物品 ID 和中文名。Agent 从真实源码、依赖 JAR 和相近物品补全英文、营养、设备、配方、容器、标签、美术及提示；实质性未决玩法写 pending，生成器拒绝未决记录。
2. 用 `tools/content/draft.py <id> '<中文名>' --template <模板或现有料理 ID>` 生成独立草稿。审核后加入 `content/mari_content.json` 的 extra_content。source 记录依据，不能虚构以前已批准的设计。
3. 按原生像素 Skill 准备独立图标、编辑网格、色板和来源。需要摆放时另经 Blockbench MCP 制作模型和专用 UV；不得将二维图标作为 UV。
4. 使用独立 `.agents/tools/.venv/Scripts/python.exe` 运行 `tools/content/generate.py --dry-run`、`--apply`、`--check`。第二次运行应为 0 修改。过期的已管理生成文件会清理，原始源图和未知资源不会删除。
5. 回滚使用 `--rollback <transaction>`，事务位于 content/.history。撤销源定义时也要独立还原对应 manifest 记录，再检查不存在后续依赖；不能用全仓库 reset 撤销单个物品。
6. 运行 clean build、真实 GameTest、独立客户端及 Dedicated Server 验证。新的料理必须在真实 FID 设备中处理，不能只验证 Recipe.matches。变温烤箱仅一个输入槽，烤制须 mode=oven；相同标签集合可能与通用料理冲突，应实际验证选中的结果。

食品真实组件由 MariFoods 统一构建。有毒食物的 poison、nausea、blindness 均为 amplifier=1、300 ticks、概率 1。普通输入和毒性输入分离，不把标本前缀当作食品分类。JEED 使用 FoodProperties.effects()；不得通过自定义文字冒充食品效果。

所有本地实体自动取得创造专用刷怪蛋；不用 FIDA 的重复实体或重复蛋。物种定义、群系和底质标签为获取方式与栖息 Tooltip 的共同来源。全量 zh_cn/en_us、创造栏排序及模型引用必须检查。

M1 RC 保留 16 种可摆放标本和 10 道可摆放料理。取消摆放的六道料理不得被生成器恢复为 BlockItem；炒海葵的真实毒性组件仍保留。旧候选存档中的对应方块是破坏性兼容风险，务必在副本处理，不能直接载入正式存档并接受丢失。

独立扩展验证脚本为 `tools/content/test_extension.py`：只在 FID_LoRA/Phase_M1_1_0_0 下建立工程副本，测试冲突、翻译、配方、食品与毒性检查、幂等、实际注册/合成/Tooltip/创造栏及回滚。probe 不写入正式工程。

自然生成必须分别记录：A 条件与创建测试、B 真正服务端 tick 生成事件、C 默认参数真实地形生态观察。不要用 A 的通过数量替代 B 或 C。开发诊断通过 JVM 属性启用，正式默认关闭，测试倍率不得写入发布配置。

## M 4 A 滨海内容

- content/mari_content.json 中 plants 驱动 tools/content/plants.py 和 GeneratedPlants，ShorePlants 统一处理注册、含水、繁殖及地表采样。climate 允许 any、cool、warm、marsh。苔藓只转换 shore_moss_replaceable 标签内的裸露底质。编辑模型时复核方块 ID、同名 BlockItem 和双语 block 键。
- 采集时仅完整植物掉落。9 种独立原料通过单向配方获得，未赋 FOOD。三种装饰藻不进入 foods/edible_seaweed。foods/laver 仅 raw_laver。foods/ferns 只有原版蕨、大型蕨和卤蕨，属于游戏分类。料理经 GeneratedContent、CoastalCuisine、MariFoods 注册。
- 本批使用 FID CookingRecipe 的 Ingredient.CODEC_NONEMPTY 和 Ingredient.test。FIDA garlic_mince、steamed_lobster_pot、braised_prawns 及 FID tomatosaladmaking 为设备参考。c:eggs 含 #fid:egg 和蛋液。汤锅容器槽使用碗，食用后返碗。保留取消摆放名单。
- 使用项目虚拟环境和真实上游目录运行批量 dry-run / apply / check。核对 [注册清单](content/shore_registry.json)、[联系表](content/art/shore_contact.png) 和 [来源](content/art/shore_sources.json)。待验收的手工像素稿与生成的资源分开保留。

## 赶海指南图文核对
具体物品按纵向单行介绍，左侧单个实际图标，右侧本地化名称和短说明，每页建议 3～5 行。禁止顶部图标墙、装饰性配图及正文注册 ID。同条目避免重复，抽象机制用纯文字。优先用游戏资源和 Patchouli 原生组件，禁止重画已有物品、方块、生物或结构，禁止制作偏离实机的教学动画。复杂机制用真实模型配简短说明，多方块按实际成员和状态展示。新玩法涉及手册时同步核对双语正文、图文对应、分页和资源链接，运行 guide.py 和打包后的 audit_guide.py。离线预览不能代替实机验收。

## 20261214v5 实机反馈修订（覆盖早期冲突项）

海藻沙及气孔沙取消自身含水。自然和骨粉蔓延要求上方原版静止水源、同高度水平四邻至少一个水源及目标沙上方水源，裸露或缺水保留现状。世界生成和海藻土类草蔓延独立。海藻土接入泥底及滨海刷新。覆盖率、生态倍率、Spawn 蛤蜊保留率、立体浪与退潮冲岸参数见 CoastalSettings 的 shore 节。潮汐不改变水位，允许显式白名单自然实体退潮上岸。新增食材按真实配方或标签反查用途，手册逐行对应实物。每轮核查生成器幂等性、水源邻域、照明和碰撞，实机由用户验收。
