# 浅滩世界生成

## 适用范围

主世界的 LevelEvent.Load 在 MinecraftServer.createLevels 检查初始化状态前触发。仅在 NoiseBasedChunkGenerator 配合 MultiNoiseBiomeSource 时读取主世界 SavedData 的 flavor_immersed_daily_mari_shoal，首次初始化时落盘 version=1。已初始化且无标记、未知版本和其他维度不启用。区块读取不会触发补写。启用上下文按 BiomeSource 实例隔离，世界卸载清理。自定义维度若跨世界复用同一源实例存在冲突风险。

## 群系和地形

- 数据包注册唯一的 `flavor_immersed_daily_mari:shoal`。从 1.21.1 beach 继承地下车削、矿物和非敌对池，关闭降水、冻结顶层特征与 monster 池。保留合法序列化气候。BiomesMixin 将浅滩加入已启用源的 possibleBiomes，供特征排序和定位使用。服务端 PotentialSpawns 和 FinalizeSpawnEvent 分别处理敌对候选池和 NATURAL 最终位置，蛋、命令、刷怪笼和迁入不走自然限制。
- SourceMixin 仅在坐标重载返回时判断海平面上下各两个 quart 内的原海洋。Shoreline 在海平面查询原始 Climate.Sampler，调用 TargetPoint 重载直接查参数表，避开坐标注入。排除河流，要求海洋标签与 shoal_coasts 岸线标签相邻。第三方可追加泥滩、石岸和特殊沿海群系。贴有海洋标签的封闭内海可能命中，普通湖泊没有海洋标签。
- 搜索半径平方上限为 5 个 quart 坐标单位的平方，直岸两列共 8 格。狭窄处沿远离海岸方向多留一列海水。岛屿保留陆地。弯折、斜线、锯齿岸段、两侧都是海岸的海峡可偏离 6～10 格，原版群系边界扰动也会造成地貌和显示名称错位。未读取相邻区块。
- SurfaceMixin 在原版 buildSurface 返回时按区块实际海平面群系写表层。使用 OCEAN_FLOOR_WG 和生成器海平面，砂岩填充，上覆原版沙，按种子与全局 3×3 格微地貌单元分出约四分之一的一格深水洼。只改当前区块。跳过高于海平面 1 格以上、低于海平面 48 格以下或含非白名单基底的列。海侧可能出现陡坎，后续 carvers、结构、装饰和其他模组仍可能改变表面。
- 生成接口为 `ShoalWorldgen.layout(source)` 和 `forEachColumn(chunk, action)`。回调提供当前区块、目标表面坐标与原始岸海信息。后续阶段必须再次验证实际表面、空间及占用。最终地表使用原版水、海藻沙及适地泥/石基材。成形后依序接入 ReefBlock.seed、ShorePlants.populate。海藻沙初始候选通过延迟 tick 交给埋沙系统核对真实栖息条件及预算。

## 气候

ShoreClimate.at 复用 BiomeManager.withDifferentSource 获取原版选择的 quart，保留原岸、原海两个 Holder。temperature(pos, aquatic) 通过原生高度修正方法计算位置温度，原生修饰器与基础温度来自对应 Holder。CoastalEcology 的水域使用海洋，干岸使用海岸。缓存只记录本世界海平面分类，标签重载时清空。原始信息从同一种子与当前参数表重算，改变标签或地形包会影响重算结果。

单个 Biome 的无世界上下文 getBaseTemperature 仍返回 Codec 基础值。外部模组直接读取该值无法获得局部气候。此阶段提供服务端动态查询和生态入口，客户端水色采用设计基准。其他模组改写参数表查询、提前缓存 possibleBiomes、覆写 surface 或使用独立生成器时须单独验证。

## 验证

Java 21 对 259 与隔离 219 的 compileJava 和 processResources 均通过。已检查处理后的双语键、群系字段、生成池与混入目标源码。纯 Java 测试用 javac 将 Shoreline.java 和 tools/shoreline/ShorelineTest.java 编译到 build/shoreline-test，再运行 `java -ea -cp build/shoreline-test ShorelineTest`。覆盖跨负坐标直岸、岛屿、非海洋、水道、种子和区块局部坐标换算。真实宽度分布、混入加载、冷暖边界、第三方预设与重启仅由用户实机验收。

M5 主工程使用实际 NeoForge 21.1.219。四个 Mixin 目标与 219 编译制品签名已比对。详见 [最终验收](docs/M5_STATIC_ACCEPTANCE.md)。

## 20261214v5 实机反馈修订（覆盖早期冲突项）

海藻沙及气孔沙取消自身含水。自然和骨粉蔓延要求上方原版静止水源、同高度水平四邻至少一个水源及目标沙上方水源，裸露或缺水保留现状。世界生成和海藻土类草蔓延独立。海藻土接入泥底及滨海刷新。覆盖率、生态倍率、Spawn 蛤蜊保留率、立体浪与退潮冲岸参数见 CoastalSettings 的 shore 节。潮汐不改变水位，允许显式白名单自然实体退潮上岸。新增食材按真实配方或标签反查用途，手册逐行对应实物。每轮核查生成器幂等性、水源邻域、照明和碰撞，实机由用户验收。
