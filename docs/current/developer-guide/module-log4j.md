# Module `microsphere-log4j` — Developer Guide

[中文版](./module-log4j.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-log4j.md)

## Architecture Design

This module has two SPI surfaces and one adapter layer:

| Layer | Classes | Responsibility |
|-------|---------|----------------|
| Management | `Log4jLogging` | `Logging` contract over Log4j's `LoggerRepository` |
| Factory | `Log4jLoggerFactory` | `LoggerFactory` SPI that creates wrapped loggers |
| Logger adapter | `Log4jLogger` | Wraps `org.apache.log4j.Logger` via `AbstractLogger` + `DelegatingWrapper` |
| Utilities | `Log4jUtils` | Repository, logger, level access; static cached repository |

`Log4jUtils` eagerly caches `LogManager.getLoggerRepository()` and the root logger name at class-init time.

## Source Code Analysis

### `Log4jLogging` (`Log4jLogging.java:45-163`)

- `PRIORITY = NORMAL_PRIORITY - 3` (`:50`), `ALL_LEVELS = INSTANCE.resolve(Level.class)` (`:57`), root `"root"`, name `"Log4j"`.
- `getLoggerNames()` (`:82-90`) gets `loggerRepository.getCurrentLoggers()` (an `Enumeration`), converts to an `Iterable` via `CollectionUtils.toIterable`, then streams and maps `Logger::getName`.
- `getLoggerLevel(String)` delegates to `Log4jUtils.getLevelString`; `setLoggerLevel` to `Log4jUtils.setLoggerLevel` (`:116-133`).

### `Log4jUtils` (`Log4jUtils.java:38-167`)

- Static fields `loggerRepository` and `ROOT_LOGGER_NAME = getRootLogger().getName()` (`:40`,`:45`).
- `getLogger(String)` asserts non-null then `loggerRepository.getLogger(name)` (`:64-67`).
- `getLevel(Logger)` returns `logger.getEffectiveLevel()` for a non-null logger (`:99-106`).
- `setLoggerLevel(Logger, String)` uses `Level.toLevel(levelString)` (`:125-127`); `setLoggerLevel(Logger, Level)` is a null-safe `logger.setLevel(level)` (`:135-139`).
- `getLevelString(Level)` returns `null` for null else `level.toString()` (`:160-163`).

### `Log4jLoggerFactory` (`Log4jLoggerFactory.java:32-79`)

- `LOG4J_LOGGER_CLASS_NAME = "org.apache.log4j.Logger"` (`:34`); `getDelegateLoggerClassName()` returns it (`:46-49`).
- `createLogger(String)` returns `new Log4jLogger(name)` (`:60-63`); `getPriority()` returns `Log4jLogging.PRIORITY` (`:75-78`).

### `Log4jLogger` (`Log4jLogger.java:36-290`)

- Extends `AbstractLogger`, implements `DelegatingWrapper`; constructor resolves `this.logger = Log4jUtils.getLogger(loggerName)` (`:51-54`).
- Level checks: `isTraceEnabled()` → `logger.isTraceEnabled()`, `isDebugEnabled()`/`isInfoEnabled()` likewise, but `isWarnEnabled()`/`isErrorEnabled()` use `logger.isEnabledFor(WARN/ERROR)` (`:67-247`).
- Each log method forwards to the delegate; `getDelegate()` returns the underlying `org.apache.log4j.Logger` (`:286-289`).

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Adapter | `Log4jLogging`, `Log4jLogger` | Adapt Log4j repository and logger to project contracts |
| Factory Method | `Log4jLoggerFactory.createLogger` | Create backend-specific loggers |
| Strategy | `implements Logging` / `LoggerFactory` | Selectable backend strategies |
| Singleton / Eager init | `Log4jUtils.loggerRepository` | One cached repository per classloader |
| Delegation | `DelegatingWrapper` | Forward log calls to native logger |
| Null Object guard | null-safe setters | Skip operations when logger is null |

## Workflow

### Logger creation and logging flow

```mermaid
flowchart TD
    A[LoggerFactory.getLogger name] --> B[ServiceLoader -> Log4jLoggerFactory]
    B --> C[createLogger name -> new Log4jLogger]
    C --> D[constructor: Log4jUtils.getLogger name]
    D --> E[loggerRepository.getLogger]
    E --> F[caller: logger.info message]
    F --> G[Log4jLogger.info -> delegate.info]
    G --> H[native org.apache.log4j.Logger]
```

### Runtime level-change flow

```mermaid
flowchart TD
    A[Logging.setLoggerLevel name, level] --> B[Log4jLogging.setLoggerLevel]
    B --> C[Log4jUtils.setLoggerLevel]
    C --> D[getLogger name -> repository]
    D --> E[Level.toLevel level]
    E --> F[logger.setLevel]
    F --> G[subsequent isEnabledFor calls see new level]
```

## Module Dependencies

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOG4J[microsphere-log4j]
    MJC[microsphere-java-core optional] --> LOG4J
    L4J[log4j:log4j 1.x optional] --> LOG4J
    LOG4J --> SPI1[META-INF/services/io.microsphere.logging.Logging]
    LOG4J --> SPI2[META-INF/services/io.microsphere.logging.LoggerFactory]
```
