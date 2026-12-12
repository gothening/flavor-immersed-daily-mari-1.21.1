# mari 当前兼容性验证

2026-12-12：Java 21、NeoForge 21.1.259，FID/FIDA 与图鉴依赖组合中，18/18 GameTest 通过。新增注册别名、全量获取方式与独立标签页检查；旧版实测记录保留在下文，不将旧记录改写成新测试结果。

# 0.9.0 兼容性报告

| 环境 | 实测结果 |
|---|---|
| FID 2026.11.26、FIDA 2026.11.15、Coastal Life 0.9.0 | 16/16 GameTest。55 条实体定义载入。 |
| 上述组合增加 Biology Dictionary 1.4.0、Architectury 13.0.11、Cloth Config 15.0.140、Patchouli 93 | 16/16 GameTest。实体可登记、可识别，采集保留发现记录。 |

两个环境均运行实体采集、自然入场、生态补充、配方、餐具及实体存储回归。旧素材中的威海扇贝、乳山生蚝和 FIDA 泛称龙虾沿用注册名称。两组日志和 0.3.0 基线的 75 个上游失败配方 ID 完全相同。其余兼容依据见 [上游配方诊断](UPSTREAM_RECIPE_DIAGNOSTICS.md) 与 [食材配方矩阵](FINAL_TAG_AND_RECIPE_MATRIX.md)。

《开拓者日志》目录用于只读核对依赖制品。独立 GameTest 验证了明确列出的组合，整合包整体客户端与正式存档兼容仍属集中验收。
