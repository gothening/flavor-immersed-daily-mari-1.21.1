# Biology Dictionary 兼容

审计本机 NeoForge 1.21.1 发布 jar `biology-dictionary-1.4.0-mc1.21.1-neoforge.jar`，并对照作者 1.4.0 提交 [47d3631](https://github.com/xienaoban/minecraft-biology-dictionary/commit/47d3631)。

- `EntityManager.initEntities` 枚举 `BuiltInRegistries.ENTITY_TYPE`，检查功能开关并创建实例。普通第三方 `LivingEntity` 自动登记，按独立 EntityType 区分，NoAI 不参与筛选。配置黑名单会过滤图鉴或发现，实体构造失败单独标记。五种贝类共用 CoastalShellfish 实现，分别注册 EntityType，并关闭 AI。
- `DiscoveryManager.onDiscoveryEvent` 读取实体类型、来源开关和黑名单，交给 Always Unlocked、Vanilla Kill 或 Biology Dictionary 策略。后者支持配置的交互、击杀、被击杀、详情界面、望远镜和高亮触发。1.4.0 的 `PlayerMixin.interactOn` 在方法入口尝试友善实体的交互发现，随后 NeoForge 处理采集。默认策略下，已存记录按玩家和 EntityType 查询，移除某只实体不删除记录。
- `EntityDisplayWidget` 和 `ScreenRenderingContext` 用已注册渲染器渲染重新创建的实体。FIDA 的活动模型使用原注册渲染器，花蛤有独立实体模型和渲染器。服务端测试确认图鉴成功创建实体。客户端在独立世界中显示两种实例，图鉴搜索与详情均显示正确模型。
- 兼容层用原生实例识别、语言描述键及十二个 `biologydictionary/entity_spawn` 数据文件补充自定义生成信息。附属没有 Mixin，也没有自管图鉴进度。望远镜或详情页仍可按配置提前发现实体。
- 发布 jar 需要 Architectury ≥13.0.8 和 Cloth Config ≥15.0.0。附属把 Biology Dictionary 本身声明为可选。

生成描述格式见作者 [自定义数据文档](https://github.com/xienaoban/minecraft-biology-dictionary/blob/47d3631/docs/custom-data.zh-CN.md)。实测范围见 [Phase 0 测试报告](TEST_REPORT_0.1.0.md)。

客户端证据 [菲律宾花蛤](evidence/manila-clam-dictionary.png) · [面包蟹](evidence/brown-crab-dictionary.png)。

0.2.0 还覆盖 FIDA 七种活动海产和五种静态贝类的服务端发现查询。见 [新版测试报告](TEST_REPORT_0.2.0.md)。
