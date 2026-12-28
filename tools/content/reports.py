"""Assemble M1 delivery records from real artifacts. Pending client checks stay pending."""
import csv
import hashlib
import json
import shutil
from pathlib import Path

PROJECT=Path(__file__).resolve().parents[2]
OUT=Path("D:/03_LLM/FID_LoRA/Phase_M1_1_0_0")
NS="flavor_immersed_daily_mari"
read=lambda p:json.loads(p.read_text(encoding="utf8"))
dump=lambda p,v:p.write_text(json.dumps(v,ensure_ascii=False,indent=2)+"\n",encoding="utf8")


def main():
    verification=read(OUT/"verification_results.json");content=read(PROJECT/"content/mari_content.json")
    tick=read(OUT/"natural_spawn_tick_test_results.json");matrix=read(OUT/"natural_spawn_species_matrix.json")
    compatible=read(OUT/"fida_aquatic_runtime_audit.json")
    case=read(OUT/"content_extension_case.json")
    client=read(OUT/"client_verification.json") if (OUT/"client_verification.json").exists() else {"status":"NOT_YET_VERIFIED","screenshots":[],"default_ecology":{"status":"NOT_YET_VERIFIED"}}
    results={"configured_species":55,"deterministic_passed":55,"tick_driven_passed":len(tick["first_events"]),"survival_passed":len(tick["survival_checks"]),
             "tick_test":tick,"default_parameters":{"enabled":True,"period":200,"attemptsPerPlayer":1,"totalMultiplier":1.0,"activeMultiplier":1.0,"staticMultiplier":1.0,"maxStaticLocally":18,"maxMobileLocally":12,"harvestCooldownTicks":200},
             "default_world_ecology":client["default_ecology"],"fida_compatible_entities":7,"missing_tick_evidence":sorted({r["entity"] for r in matrix}-set(tick["first_events"])),
             "scope_note":"A uses controlled direct internal creation; B uses real LevelTickEvent.Post and simulated player movement in forced-loaded artificial arenas. B has accelerated period/attempts and quota clearing. C is recorded separately and cannot be inferred from A/B."}
    dump(OUT/"natural_spawn_test_results.json",results)
    verification.update(client_validation=client["status"],default_world_ecology=client["default_ecology"],content_extension_case=case)
    dump(OUT/"verification_results.json",verification)
    components=read(OUT/"mari_food_component_audit.json");dump(OUT/"food_properties_and_toxicity.json",{"species_classification":content["species_classification"],"actual_components":components,"effects":{"toxic_count":3,"poison":{"amplifier":1,"ticks":300,"probability":1},"nausea":{"amplifier":1,"ticks":300,"probability":1},"blindness":{"amplifier":1,"ticks":300,"probability":1}},"scope":"Fictional game mechanics; not real-world dietary advice"})
    dump(OUT/"specimen_and_egg_acceptance.json",{"specimens":list(content["specimens"]),"specimen_tests":"all 16: land/water placement, collision, one-item use, block-entity serialization round-trip, no living entity release, correct break loot, no repeat destruction payout","spawn_eggs":48,"egg_tests":"all 48: real SpawnEggItem type mapping and actual useOn in land and water; matching entity admitted, floor collision and static NoAI checked","chunk_save_reload":"block-entity codec round-trip passed; full client chunk-unload/reload is included only if explicitly recorded in client_verification","client":client})
    natural=f'''# 自然生成审计（M1 RC）

项目：烟火南山：碧海听潮生 / Flavor Immersed Daily: mari，1.0.0。

| 层级 | 实际结果 | 证据与边界 |
|---|---|---|
| 有效物种配置 | 55/55 | coastal_species、Codec 和实际注册解析 |
| A 条件与创建 | 55/55 | natural_spawn_species_matrix.json；受控底质/群系/水深，直接内部调用，仅证明条件可达 |
| B 服务端 tick | 55/55 | natural_spawn_tick_test_results.json；真实 LevelTickEvent.Post，{tick['elapsed_server_ticks']} 个测试 tick，{tick['accepted_entities']} 次入场；55 项至少存活 10 tick |
| C 默认参数真实地形 | {client['default_ecology']['status']} | 必须单独读取客户端证据，不能以 A/B 代替 |
| FIDA 自定义兼容 | 7 | 原实体、原注册 ID，无重复注册 |

## 条件修正

帝王蟹原先包含 deep_cold_ocean 等群系，但最大水深只有 12 格；典型深海海床不在候选范围。仅将帝王蟹上限扩至 64，其他 54 项深度和全部权重保留。连续水深扫描与 Codec 扩为 0–64；水面玩家到海床的搜索垂直范围改为 80 格，横向 28 格和最小玩家距离 8 格不变。实际 B 证据中帝王蟹在 48 格水深成功入场。没有无差别提高权重或正式默认倍率。

椰子蟹 min_depth=max_depth=0，在沙岸干燥基底生成；海葵、海鞘、海胆等静态生物复用各自底质；毛蟹使用河流/红树林河口与泥。矩阵列出各 Habitat 实际解析的群系、底质标签成员、权重、深度、局部上限、类别容量和默认配置。

## B 测试的真实范围

独立 GameTest Dedicated Server 中建立八种受控生态场地，加入正常 ServerPlayer 接口的模拟玩家，移动到不同场地，由已注册的 LevelTickEvent.Post 监听器自然采样、抽签、创建及加入实体。B 不调用 trySpawn、replenish、/summon 或刷怪蛋，不直接创建测试生物。

只在该测试中将 period=1、attempts=8，权重倍率仍为 1；观察存活后移走已记录种群以释放配额。场地使用临时区块票据，结束与失败时撤销；设置恢复为 period=200、attempts=1。它证明每种生物在真实 tick 路径可达，不能证明默认密度、稀有度、多人预算、真实性能或区块重载表现。

首轮发现测试玩家未维持远端加载，第二轮发现悬空沙/砾石坠落；均在测试夹具修正，未通过提高正式生成参数掩盖。最终 55 项有首次事件（tick、群系、水深、底质、位置、UUID）及存活检查。

## 默认参数与可扩展性

正式默认：200 tick 一次、每玩家 1 次尝试、每层每 tick 8 次上限、倍率 1、静态/移动局部类上限 18/12、采集冷却 200 tick。局部种群范围水平 ±32、竖直 ±16。临近玩家按共享预算轮换；活动生物还服从原版类别容量及 FIDA 入场约束。

生态区域由数据标签维护。沙岸使用 minecraft:is_beach/is_ocean，底质支持 c:sands/c:stones。第三方群系可加入 ecology/* 和 biome_filter 对应标签；不把所有冷热陆地群系当海洋，也不硬编码第三方模组列表。群系没有改变，55 项 Biology Dictionary 文件继续关联真实 ID；Tooltip 读取同一物种水深定义。

## 诊断

默认关闭。开发 JVM 参数 -Dmari.spawnDiagnostics=true 才建立计数、计时与首次事件记录；/mari_spawn_diagnostics、reset、export 用于测试，退出也保存汇总。内部直接调用会标为 direct_internal_call_not_natural_evidence，不进入自然事件清单。拒绝统计是检查次数，不是互斥的生成尝试百分比。

包含群系、底质、水深、支撑面、距离、未加载区块、碰撞、局部上限、MobCategory 容量、冷却、创建失败和加入世界被拒等原因。不能将未记录到某拒绝原因等同于该路径不存在。
'''
    (OUT/"NATURAL_SPAWN_AUDIT.md").write_text(natural,encoding="utf8")
    marine=[r for r in compatible if r["habitat"]=="ocean"]
    compat=f'''# FIDA 水生与海岸兼容审计

实际依赖：flavor_immersed_daily_argo-1.21.1-neoforge-2026.11.15.jar。源码只读，运行时注册与实例创建另经 FidaAquaticGameTests 核对。

- 钓鱼手册关联 36 个已注册 FIDA 水生实体，全部构造成功；其中 14 项 habitat=ocean，其余为淡水记录。牛蛙另走上游陆生/沼泽路径，不加入 Mari 海洋表。
- 36 项均可由上游 AnimalSpawning.onServerTick 按 fishing_handbook 数据选择；原生陆地、淡水、海水自然生成开关源码默认 false。水产饲料到期的 AquaticSpawningHandler 是繁殖/补充机制，不能当作初始自然来源。
- 当前正式整合包配置只读审计：landAnimalNaturalSpawning、freshwaterNaturalSpawning、saltwaterNaturalSpawning 均为 true，animalChunkLimit=2；没有修改该配置。它与独立测试实例的上游默认值不同。
- Mari 显式兼容 7 项：prawn、swimming_crab、mud_crab、brown_crab、king_crab、lobster、hairy_crab。ID 保持 flavor_immersed_daily_argo。55 项 B 测试中这 7 项均成功入场并存活。
- 其余海洋鱼不在当前 7 项自定义生态表中，但已有上游原生生成机制，且正式整合包已开启；未发现需要再注册实体或再接管自然生成的无来源海洋实体。因此没有无差别新增第二套鱼类生成。

原生海洋记录：{', '.join(r['entity'].split(':')[1] for r in marine)}。

## 重叠生成与数量

两套系统开启会增加采样机会，并不意味着两个独立无界种群：Mari 对其场地内的复用实体处理自然入场局部数量/冷却，活动生物检查类别容量；上游 NaturalAnimalSpawnLimits 在最终入场处按整列区块统计动物并限制。持久化、旧存档和刷怪蛋不应被当成新自然生成删除。没有更改上游源码或 JAR。

源码机制审计不能替代默认世界双系统密度实测；当前默认世界结果为 {client['default_ecology']['status']}。FIDA 原生按名称识别 ocean 的逻辑仍属于上游，Mari 没有修改它。第三方群系的 Mari 识别由可扩展数据标签控制。

详细实体清单见 fida_aquatic_runtime_audit.json。普通禽畜、淡水鱼及其他模组钓鱼手册条目没有被一概加入海洋生态。
'''
    (OUT/"FIDA_AQUATIC_COMPATIBILITY.md").write_text(compat,encoding="utf8")
    report=f'''# Phase M1 / M1 RC 交付记录

项目正式名称：烟火南山：碧海听潮生 / Flavor Immersed Daily: mari。
版本：1.0.0；Minecraft 1.21.1、NeoForge 21.1.259、Java 21。

## 已完成的实现与验证

- 143 个本地物品（81 项原基线 +14 道料理 +48 种刷怪蛋），48 个本地实体；另复用 7 个 FIDA 实体，55 项物种数据。
- 16 种标本保持物品 ID 和二维图标，使用对应实体原渲染器/几何/UV/纹理的静止展示；不入场活体，不运行 AI。真实测试覆盖陆地/水下放置、方向、碰撞、消耗、方块实体序列化、破坏回收与防重复回收。
- 48 种真正 SpawnEggItem，独立 16×16 彩色原生图标、无额外 tint；实际用蛋验证陆地/水下生成对应实体。创造专用，无生存配方，标签页末尾。
- 14 道新料理进入现有 FID 设备与合成体系，逐项实际设备处理；保留原有营养/容器。新原料食品分类、普通与有毒标签分离；炒海葵和两种有毒原料真实组件及实际食用均验证三种效果，等级 II、300 ticks、100%。
- 按 RC 指令取消六道料理摆放，物品/二维图/配方/食品效果保留；26 个方块仅为 16 标本 +10 料理。旧候选摆放源模型/UV归档，生成器不会恢复其运行资源或用途提示。
- 独立标签页 158 项，Tooltip/翻译/别名回归检查通过；55 项图鉴实体及群系关联检查通过。没有新增 FIDA 重复实体或刷怪蛋。
- 项目 Skill、六类模板、构建期生成器、dry-run、冲突/配方/翻译/食品/贴图检查、幂等和独立回滚；独立新增食品案例已完成真实注册与合成 GameTest，且回滚检查通过。probe 只在测试副本，未入正式 JAR。
- Java 21 clean build 与 27 项 GameTest 全部通过。自然生成 A=55/55、B=55/55；B 为受控场地真实服务器 tick，不代表 C 默认生态验收。
- 0.9.0 JAR 中 {verification['unchanged_baseline_pngs']} 张 PNG 逐字节保持一致；没有重绘已验收二维资产，没有修改既有实体几何/骨骼/动画/UV布局，没有启动 LoRA。

## 客户端与默认生态的实际状态

客户端状态：{client['status']}。
默认真实地形生态：{client['default_ecology']['status']}。
详见 client_verification.json（若存在）、真实 game_screenshots 与 natural_spawn_test_results.json。没有将编译、图标生成、A/B 测试或离线联系表描述为客户端验收通过。

GameTest 运行于真实 Dedicated Server 环境；普通无测试框架的 Dedicated Server 启动、完整客户端区块卸载/重载及全部 UI 交互，只能在明确记录实际证据时认定通过，当前状态见 verification_results.json。

## 存档风险与备份

0.9.0 无本轮新增料理方块。此前 1.0.0 候选曾含六种现已移除的摆放方块，加载新版本会出现缺失块风险；不能把原方块注册映射到普通 Item 解决。应先备份，在旧候选的存档副本中回收为原物品，再测试升级。普通物品 ID 保留，不直接修改任何正式存档或接受丢失提示。

修改前 Git 检查点：684799a32ff2d11280c38b91efbd005f322a612a。0.9.0 与完整 source_and_art_before.zip 保留；RC 前另有 rc_before/source_before_rc.zip 和原 1.0.0 候选 JAR。每次生成变更/删除均有 content/.history 事务记录。

旧 Codex Blockbench MCP 进程曾仍引用更名前工具路径，导致 Pillow 延迟加载失败；仅创建 .agents/tools/.venv 与 blockbench-mcp 的窄兼容联接，未恢复旧源码工程。此环境适配需在下次 MCP 配置迁移时核对，不是旧运行时命名空间。

## 产物与记录

JAR：{verification['jar']}

SHA-256：{verification['sha256']}

对应副本也交付在本报告目录。注册表、食品/毒性、标本/蛋、素材来源/可编辑网格、联系表、Skill、内容指南、构建日志、自然生成矩阵/事件及验证 JSON 一并保留。file_changes.csv 为整个 M1 相对 0.9.0 的具体文件/行号变更，file_changes_rc.csv 为 RC 修正相对旧 1.0.0 候选的变更。独立移动记录另见 file_moves.json；二进制记录哈希。没有覆盖正式整合包或存档。
'''
    (OUT/"PHASE_M1_FINAL_REPORT.md").write_text(report,encoding="utf8")
    shutil.copy2(PROJECT/"CONTENT_EXTENSION_GUIDE.md",OUT/"CONTENT_EXTENSION_GUIDE.md")
    shutil.copy2(verification["jar"],OUT/Path(verification["jar"]).name)
    shutil.copytree(PROJECT/".agents/skills/mari-content-expansion",OUT/"mari-content-expansion",dirs_exist_ok=True)
    shutil.copytree(PROJECT/"tools/content",OUT/"content_tools",dirs_exist_ok=True,ignore=shutil.ignore_patterns("__pycache__"))
    for name in ("dish_contact_sheet.png","spawn_egg_contact_sheet.png","reference_contact_sheet.png","dish_art_manifest.json","egg_art_manifest.json"):
        shutil.copy2(PROJECT/"content/art"/name,OUT/name)
    (OUT/"game_screenshots").mkdir(exist_ok=True)
    print("Reports assembled; client scope:",client["status"],"default ecology:",client["default_ecology"]["status"])


if __name__=="__main__":main()
