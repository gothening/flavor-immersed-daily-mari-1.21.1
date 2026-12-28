# Flavor Immersed Daily: mari / 烟火南山：碧海听潮生

- 正式 Mod ID 与资源命名空间：`flavor_immersed_daily_mari`；Java 主入口：`com.flavor_immersed_daily_mari.Mari`。
- 技术基线保持 Minecraft 1.21.1、NeoForge 21.1.259、Java 21；交付版本 20261213v1。正式 JAR 名为 `flavor_immersed_daily_mari-1.21.1-20261213v1.jar`。
- 当前源码目录：`Flavor-Immersed-Daily-Mari-1.21.1`；美术目录：同级 `Mari-Art`。外层 Codex 工作区物理名称暂时保持原名。
- 所有 `coastal_species`、`coastal_net`、`coastal_cheese` 等玩法路径保留；只迁移模组身份和命名空间。
- 144 个本地物品与 15 个复用原料进入独立 `main` 标签页。统一图鉴读取实际配方、物种和上游钓鱼数据，登录与重载时由服务器同步。
- 50 道本地料理中 10 道可摆放。六道已取消摆放的料理保持普通食品。
- L4.1 已批准美术和 L6–L7 已集成美术保持像素不变。上游 `flavor_immersed_daily_argo` 的三个覆盖仍属于上游命名空间。
- 当前二维来源索引以 `Mari-Art/final_texture_manifest.json` 为准；`FID_LoRA/Phase_L*` 原报告、训练与生产实验脚本按历史归档保留，不作为当前自动集成入口。
- 本轮 JAR、构建记录、归档审计和逐行变更见 `D:\03_LLM\FID_LoRA\Delivery_20261213v1`。实机项目见 `USER_GAME_TEST_CHECKLIST.md`。
- 使用官方注册别名兼容旧物品和实体查找。旧存档须先备份并验证副本；历史料理方块、外部标签/脚本/任务及配置文件不因注册别名而自动完成迁移。
- 保持两个上游源码目录和正式整合包只读。不得自动部署旧 ID 补丁或替换正式 JAR。

命名意象：“海上明月共潮生”，出自唐代张若虚《春江花月夜》；“烟火南山”遵循上游作者的命名要求。
