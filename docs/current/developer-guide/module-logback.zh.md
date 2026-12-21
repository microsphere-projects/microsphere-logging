# 模块 `microsphere-logback` — 开发者指南

[English](./module-logback.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-logback.zh.md)

## 架构设计

本模块适配 Logback 的 SLF4J `LoggerContext`，包含两个类：

| 层 | 类 | 职责 |
|----|----|------|
| 管理 | `LogbackLogging` | 基于 Logback logger 的 `Logging` 契约 |
| 工具类 | `LogbackUtils` | 缓存的 `LoggerContext`、logger/级别访问 |

与 Log4j2 不同，本模块没有 `LoggerFactory` 适配器，也没有 logger 包装类 —— 项目的 `Logger` 由
`microsphere-java-core`（一个 optional 依赖）提供，而非本后端模块。

## 源码分析

### `LogbackLogging`（`LogbackLogging.java:41-158`）

- `PRIORITY = NORMAL_PRIORITY`（`:46`，基线值），`ALL_LEVELS = INSTANCE.resolve(Level.class)`（`:53`）。
- `getRootLoggerName()` 返回 `org.slf4j.Logger.ROOT_LOGGER_NAME` = `"ROOT"`（`:65-68`）。
- `getLoggerNames()` 流式处理 `getLoggerContext().getLoggerList()` 的名称（`:79-85`）。
- 级别操作委托给 `LogbackUtils`（`:111-128`）。`getName()` = `"Logback"`（`:139-142`）。

### `LogbackUtils`（`LogbackUtils.java:36-161`）

- 静态字段 `loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory()`（`:38`），只缓存一次。
- `getLogger(String)` 解析 `loggerContext.getLogger(name)`（`:56-59`）。
- `getLevel(Logger)`（`:90-100`）值得注意：先使用 `logger.getLevel()`，若为 `null` 则回退到
  `logger.getEffectiveLevel()` —— 因此继承的级别会被报告，而不是 `null`。
- `setLoggerLevel(Logger, String)` 使用 `Level.toLevel(levelString)`（`:119-121`）；空安全的 `setLevel`（`:129-133`）。
- `getLevelString(Level)` 为 null 时返回 `null`，否则 `toString()`（`:154-157`）。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 适配器 | `LogbackLogging` | 把 Logback 的 `LoggerContext` 适配为 `Logging` |
| 门面 / 渴望式单例 | `LogbackUtils.loggerContext` | 单个缓存的上下文句柄 |
| 策略 | `implements Logging` | 后端选择策略 |
| 空安全委托 | setter | logger 不存在时避免 NPE |
| 两阶段查找 | `getLevel(Logger)` | 显式级别 → 有效级别回退 |

## 工作流

### 带有效级别回退的级别查询

```mermaid
flowchart TD
    A[getLoggerLevel name] --> B[LogbackUtils.getLogger name]
    B --> C[getLevel logger]
    C --> D{logger.getLevel != null?}
    D -->|是| E[使用显式级别]
    D -->|否| F[使用 logger.getEffectiveLevel]
    E --> G[getLevelString -> 名称]
    F --> G
```

### 管理流程

```mermaid
flowchart TD
    A[LoggingUtils.load / loadAll] --> B[ServiceLoader -> LogbackLogging]
    B --> C[getLoggerNames -> LoggerContext.getLoggerList]
    B --> D[setLoggerLevel -> LogbackUtils.setLoggerLevel]
    D --> E[logger.setLevel Level.toLevel]
```

## 模块依赖

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOGBACK[microsphere-logback]
    MJA[microsphere-java-annotations optional] --> LOGBACK
    MJC[microsphere-java-core optional] --> LOGBACK
    SLF4J[slf4j-api optional] --> LOGBACK
    LB[logback-classic optional] --> LOGBACK
    LOGBACK --> SPI[META-INF/services/io.microsphere.logging.Logging]
```
