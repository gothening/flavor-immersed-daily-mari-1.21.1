# CurseForge 英中双语模组描述（Markdown）

适用模组：烟火南山：碧海听潮生 / Flavor Immersed Daily: mari（`flavor_immersed_daily_mari`）
对应版本：20261218v3 · Minecraft 1.21.1 · NeoForge 21.1.219+ · Java 21
语法：Markdown。CurseForge 创建项目时提供 WYSIWYG / Markdown 两种编辑器，选 Markdown 后直接粘贴下方对应段落。
审核提示：CurseForge 官方《Creating and Submitting a Project》写明「All titles and descriptions must be in English」，中文段可能被要求移除；英文段可直接提交，中文段供 Modrinth 或中文发布页使用。

---

## 一、Summary 栏（简短描述，各 ≤ 250 字符）

### English

An add-on for Flavor Immersed Daily: 55 coastal species across beaches, reefs, cold oceans and mangrove mudflats. Catch, dig and cook 50 seafood dishes, collect 16 display specimens, and explore with a bilingual guide.

### 中文

《烟火南山》海滨附属：55 种海岸生物，分布于沙滩、岩岸、暖洋礁区、寒洋与红树林泥滩。捕捞、挖埋、烹制 50 道海味，收集 16 种陈列标本，附双语赶海指南。

---

## 二、Description 栏（详细描述，Markdown 正文）

### English

# Flavor Immersed Daily: mari
**烟火南山：碧海听潮生**

A coastal add-on for Flavor Immersed Daily and Flavor Immersed Daily: Argo. The subtitle borrows "海上明月共潮生" from Zhang Ruoxu's Tang-dynasty poem *Spring River in the Flower Moon Night*.

- **55 coastal species** — 48 add-on entity types plus 7 reused FIDA creatures, across sandy shores, stony shores, warm reefs, cold oceans and mangrove mudflats. Shrimp, mantis shrimp, crabs, lobsters, burrowing clams, sea anemones, urchins and more.
- **Four ways to harvest** — pick exposed shellfish and anemones up with an empty hand, dig burrowers with a shovel, catch shrimp and mantis shrimp with a net (sticks + string), and grab live crabs and lobsters with Coastal Tongs (iron ingots + sticks).
- **50 dishes in the existing kitchen** — 39 new ingredients feed tag-based recipes through FID/FIDA cooking appliances, including 10 placeable dishes and soup-bowl recipes using the dedicated container slot.
- **16 specimens and 48 spawn eggs** — static placeable specimens on land or underwater without spawning living mobs. A dedicated creative tab holds 159 related items.
- **Tides and living shores** — client-side wave particles use vanilla splash and mist particles; the water level never changes. Loaded chunks periodically replenish coastal seafood, with harvest cooldowns and local population caps.
- **Guide and advancements** — a bilingual Patchouli guide and 29 coastal advancements, plus advancement sets that light up when the upstream mods are loaded.

## Requirements
- Minecraft 1.21.1, NeoForge 21.1.219 or newer, Java 21
- Required: Flavor Immersed Daily (2026.11.26 or newer) and Flavor Immersed Daily: Argo (2026.11.15 or newer)
- Optional: Biology Dictionary 1.4.0+ (tested with Architectury 13.0.11 and Cloth Config 15.0.140), Patchouli 1.21.1-93+

## Configuration and data packs
Edit `flavor_immersed_daily_mari-server.toml` to adjust replenishment rate, search budget, population limits, harvest cooldown and individual habitats. Data packs can override species definitions under `data/<namespace>/coastal_species/` and extend biome, substrate and ingredient tags.

## Notes
Two fictional toxic anemone ingredients and stir-fried sea anemone carry Poison II, Nausea II and Blindness II (300 ticks, 100%). This is game design, not real-world dietary advice. Back up existing worlds before updating; registry aliases do not migrate external scripts, tags or removed dish blocks. License and upstream asset credits are recorded in the mod metadata.

---

### 中文

# 烟火南山：碧海听潮生
**Flavor Immersed Daily: mari**

《烟火南山：碧海听潮生》是 Flavor Immersed Daily（烟火南山）与 Flavor Immersed Daily: Argo（东篱南山居）的海滨附属。副标题化用唐代张若虚《春江花月夜》「海上明月共潮生」，取海滨听潮的生活意象。

- **55 种海岸生物** — 48 种本附属实体，另复用 7 种 FIDA 生物；覆盖沙质海岸、岩石海岸、温暖海洋、寒冷海洋与红树林泥滩，含虾、虾蛄、蟹、龙虾、埋栖贝类、海葵、海胆等。
- **四种采集方式** — 空手拾取外露海产，用铲挖出埋沙贝类，用捕捞网（木棍 + 线）捕捉虾与虾蛄，用赶海钳（铁锭 + 木棍）夹取活蟹与龙虾。
- **50 道料理，沿用原厨具** — 39 种新增食材通过原料标签接入 FID/FIDA 原有厨具，其中 10 道支持摆放；汤锅碗装菜使用专用容器槽。
- **16 种标本与 48 种刷怪蛋** — 标本支持陆地及水下静态摆放，不释放活体；独立创造模式标签页收录 159 个相关物品。
- **潮汐与海岸生态** — 浪花由客户端使用原版水花与云雾粒子表现，不改变水位；已载入区块按周期补充海产，带采集冷却与局部数量上限。
- **赶海指南与进度** — 双语 Patchouli 指南、29 项本附属进度，以及与上游模组联动加载的进度节点。

## 依赖要求
- Minecraft 1.21.1、NeoForge 21.1.219 及以上、Java 21
- 必需：Flavor Immersed Daily（2026.11.26 及以上）、Flavor Immersed Daily: Argo（2026.11.15 及以上）
- 可选：Biology Dictionary 1.4.0+（测试环境含 Architectury 13.0.11、Cloth Config 15.0.140）、Patchouli 1.21.1-93+

## 配置与数据包
服务端配置文件 `flavor_immersed_daily_mari-server.toml` 可调整补充倍率、采样预算、局部上限、采集冷却和生态区域开关。数据包可覆盖 `data/<namespace>/coastal_species/` 下的物种定义，并扩展群系、底质与食材标签。

## 说明
两种虚构有毒海葵原料及炒海葵带中毒 II、反胃 II、失明 II 效果（300 ticks，100% 触发），属游戏设定，非现实食用建议。更新旧存档前请先备份；注册别名不等于完整存档迁移，外部脚本、标签与已移除的料理方块需单独处理。授权与上游美术归属见模组元数据。
