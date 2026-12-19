# 开发者指南 — `current`（`release` 分支）

[English](./README.md) · [全部文档](../../README.zh.md) · [用户指南](../user-guide/README.zh.md)

本文档集对应 `0.3.3-SNAPSHOT` 版本，从 `release` 分支生成。每个 Maven 模块都有一个独立文件，描述其**架构**、
**源码分析**、**设计模式**、**工作流流程图**和**模块依赖图**（Mermaid）。每个行为描述都可追溯到该分支中的文件。

## 模块

| 模块 | 开发者指南 |
|------|------------|
| Commons（核心 API） | [module-commons.zh.md](./module-commons.zh.md) · [EN](./module-commons.md) |
| Java Logging (JUL) | [module-java-logging.zh.md](./module-java-logging.zh.md) · [EN](./module-java-logging.md) |
| Log4j (1.x) | [module-log4j.zh.md](./module-log4j.zh.md) · [EN](./module-log4j.md) |
| Log4j2 | [module-log4j2.zh.md](./module-log4j2.zh.md) · [EN](./module-log4j2.md) |
| Logback | [module-logback.zh.md](./module-logback.zh.md) · [EN](./module-logback.md) |
| 测试支持 | [module-logging-test.zh.md](./module-logging-test.zh.md) · [EN](./module-logging-test.md) |
| 示例 | [module-examples.zh.md](./module-examples.zh.md) · [EN](./module-examples.md) |
| Parent POM | [module-parent.zh.md](./module-parent.zh.md) · [EN](./module-parent.md) |
| 依赖 BOM | [module-dependencies.zh.md](./module-dependencies.zh.md) · [EN](./module-dependencies.md) |

## 系统一览

```mermaid
flowchart TD
    APP[应用] --> U[LoggingUtils / LoggerFactory]
    U --> SPI[Java ServiceLoader]
    SPI --> L[Logging 实现]
    L --> JL[JavaLogging]
    L --> L4J[Log4jLogging]
    L --> L4J2[Log4j2Logging]
    L --> LB[LogbackLogging]
    JL & L4J & L4J2 & LB --> COMMONS[logging-commons 契约]
    COMMONS --> JMX[JMX Registrar / Adapter]
```

## 通用信息

| 项目 | 值 |
|------|-----|
| 分析的分支 | `release`（HEAD `4c637ee`，2026-12-05） |
| 工作版本 | `0.3.3-SNAPSHOT`，最新标签 `0.3.2` |
| 构建父工程 | `microsphere-build:1.0.3` |
| `microsphere-java` BOM | `0.3.22` |
| Java 基线 / CI 矩阵 | 8 / 8、11、17、21、25 |
