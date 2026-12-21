# 模块 `microsphere-log4j` — 开发者指南

[English](./module-log4j.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-log4j.zh.md)

## 架构设计

本模块有两个 SPI 面和一个适配层：

| 层 | 类 | 职责 |
|----|----|------|
| 管理 | `Log4jLogging` | 基于 Log4j `LoggerRepository` 的 `Logging` 契约 |
| 工厂 | `Log4jLoggerFactory` | 创建包装 logger 的 `LoggerFactory` SPI |
| Logger 适配器 | `Log4jLogger` | 通过 `AbstractLogger` + `DelegatingWrapper` 包装 `org.apache.log4j.Logger` |
| 工具类 | `Log4jUtils` | 仓库、logger、级别访问；静态缓存仓库 |

`Log4jUtils` 在类初始化时eagerly缓存 `LogManager.getLoggerRepository()` 和根 logger 名称。

## 源码分析

### `Log4jLogging`（`Log4jLogging.java:45-163`）

- `PRIORITY = NORMAL_PRIORITY - 3`（`:50`），`ALL_LEVELS = INSTANCE.resolve(Level.class)`（`:57`），根为 `"root"`，名称为 `"Log4j"`。
- `getLoggerNames()`（`:82-90`）获取 `loggerRepository.getCurrentLoggers()`（一个 `Enumeration`），用
  `CollectionUtils.toIterable` 转为 `Iterable`，再流式映射 `Logger::getName`。
- `getLoggerLevel(String)` 委托给 `Log4jUtils.getLevelString`；`setLoggerLevel` 委托给 `Log4jUtils.setLoggerLevel`
  （`:116-133`）。

### `Log4jUtils`（`Log4jUtils.java:38-167`）

- 静态字段 `loggerRepository` 和 `ROOT_LOGGER_NAME = getRootLogger().getName()`（`:40`、`:45`）。
- `getLogger(String)` 先断言非空，再 `loggerRepository.getLogger(name)`（`:64-67`）。
- `getLevel(Logger)` 对非空 logger 返回 `logger.getEffectiveLevel()`（`:99-106`）。
- `setLoggerLevel(Logger, String)` 使用 `Level.toLevel(levelString)`（`:125-127`）；`setLoggerLevel(Logger, Level)` 是
  空安全的 `logger.setLevel(level)`（`:135-139`）。
- `getLevelString(Level)` 为 null 时返回 `null`，否则 `level.toString()`（`:160-163`）。

### `Log4jLoggerFactory`（`Log4jLoggerFactory.java:32-79`）

- `LOG4J_LOGGER_CLASS_NAME = "org.apache.log4j.Logger"`（`:34`）；`getDelegateLoggerClassName()` 返回它（`:46-49`）。
- `createLogger(String)` 返回 `new Log4jLogger(name)`（`:60-63`）；`getPriority()` 返回 `Log4jLogging.PRIORITY`（`:75-78`）。

### `Log4jLogger`（`Log4jLogger.java:36-290`）

- 继承 `AbstractLogger`，实现 `DelegatingWrapper`；构造器解析 `this.logger = Log4jUtils.getLogger(loggerName)`（`:51-54`）。
- 级别检查：`isTraceEnabled()` → `logger.isTraceEnabled()`，`isDebugEnabled()`/`isInfoEnabled()` 类似，但
  `isWarnEnabled()`/`isErrorEnabled()` 使用 `logger.isEnabledFor(WARN/ERROR)`（`:67-247`）。
- 每个日志方法转发给委托；`getDelegate()` 返回底层 `org.apache.log4j.Logger`（`:286-289`）。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 适配器 | `Log4jLogging`、`Log4jLogger` | 把 Log4j 仓库和 logger 适配为项目契约 |
| 工厂方法 | `Log4jLoggerFactory.createLogger` | 创建后端特定的 logger |
| 策略 | `implements Logging` / `LoggerFactory` | 可选择的后端策略 |
| 单例 / 渴望初始化 | `Log4jUtils.loggerRepository` | 每个 classloader 一个缓存仓库 |
| 委托 | `DelegatingWrapper` | 把日志调用转发给原生 logger |
| 空对象防护 | 空安全 setter | logger 为 null 时跳过操作 |

## 工作流

### Logger 创建与日志流程

```mermaid
flowchart TD
    A[LoggerFactory.getLogger name] --> B[ServiceLoader -> Log4jLoggerFactory]
    B --> C[createLogger name -> new Log4jLogger]
    C --> D[构造器: Log4jUtils.getLogger name]
    D --> E[loggerRepository.getLogger]
    E --> F[调用方: logger.info message]
    F --> G[Log4jLogger.info -> delegate.info]
    G --> H[原生 org.apache.log4j.Logger]
```

### 运行时级别变更流程

```mermaid
flowchart TD
    A[Logging.setLoggerLevel name, level] --> B[Log4jLogging.setLoggerLevel]
    B --> C[Log4jUtils.setLoggerLevel]
    C --> D[getLogger name -> repository]
    D --> E[Level.toLevel level]
    E --> F[logger.setLevel]
    F --> G[后续 isEnabledFor 调用看到新级别]
```

## 模块依赖

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOG4J[microsphere-log4j]
    MJC[microsphere-java-core optional] --> LOG4J
    L4J[log4j:log4j 1.x optional] --> LOG4J
    LOG4J --> SPI1[META-INF/services/io.microsphere.logging.Logging]
    LOG4J --> SPI2[META-INF/services/io.microsphere.logging.LoggerFactory]
```
