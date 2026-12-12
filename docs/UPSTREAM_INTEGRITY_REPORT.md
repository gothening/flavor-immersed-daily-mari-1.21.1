# 上游完整性报告

对照 Phase 0 SHA-256 清单，两个上游工程及初始 Registry v1.0 的 9,414 个文件全部一致。
以下测试依赖与本机原始 JAR 逐字节一致。附属的上游配方适配位于附属自身的数据资源目录。

| 上游发布文件 | SHA-256 |
|---|---|
| `flavor_immersed_daily-1.21.1-neoforge-2026.11.26.jar` | `28656c9147c21b7d7ee0dc660d6ac784a202d8433d70c805fc292756bed0f9f1` |
| `flavor_immersed_daily_argo-1.21.1-neoforge-2026.11.15.jar` | `97185640a91e4b64c4261947ae55286ea51afe8519c4424a80eedd5dddcf5da5` |

核对操作只读取依赖安装目录。实际验收使用隔离 GameTest 目录。
