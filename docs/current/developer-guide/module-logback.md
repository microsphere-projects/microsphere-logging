# Module `microsphere-logback` — Developer Guide

[中文版](./module-logback.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-logback.md)

## Architecture Design

This module adapts Logback's SLF4J `LoggerContext`. It has two classes:

| Layer | Classes | Responsibility |
|-------|---------|----------------|
| Management | `LogbackLogging` | `Logging` contract over Logback loggers |
| Utilities | `LogbackUtils` | Cached `LoggerContext`, logger/level access |

Unlike Log4j2, Logback has no `LoggerFactory` adapter and no logger wrapper in this module — the project's `Logger` is
provided by `microsphere-java-core` (an optional dependency), not by this backend module.

## Source Code Analysis

### `LogbackLogging` (`LogbackLogging.java:41-158`)

- `PRIORITY = NORMAL_PRIORITY` (`:46`, the baseline), `ALL_LEVELS = INSTANCE.resolve(Level.class)` (`:53`).
- `getRootLoggerName()` returns `org.slf4j.Logger.ROOT_LOGGER_NAME` = `"ROOT"` (`:65-68`).
- `getLoggerNames()` streams `getLoggerContext().getLoggerList()` names (`:79-85`).
- Level operations delegate to `LogbackUtils` (`:111-128`). `getName()` = `"Logback"` (`:139-142`).

### `LogbackUtils` (`LogbackUtils.java:36-161`)

- Static field `loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory()` (`:38`), cached once.
- `getLogger(String)` resolves `loggerContext.getLogger(name)` (`:56-59`).
- `getLevel(Logger)` (`:90-100`) is notable: it first uses `logger.getLevel()` and, if that is `null`, falls back to
  `logger.getEffectiveLevel()` — so inherited levels are reported, not `null`.
- `setLoggerLevel(Logger, String)` uses `Level.toLevel(levelString)` (`:119-121`); null-safe `setLevel` (`:129-133`).
- `getLevelString(Level)` returns `null` for null else `toString()` (`:154-157`).

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Adapter | `LogbackLogging` | Adapts Logback's `LoggerContext` to `Logging` |
| Facade / Eager singleton | `LogbackUtils.loggerContext` | Single cached context handle |
| Strategy | `implements Logging` | Backend selection strategy |
| Null-safe delegation | setters | Avoid NPE when logger is absent |
| Two-stage lookup | `getLevel(Logger)` | explicit level → effective level fallback |

## Workflow

### Level query with effective-level fallback

```mermaid
flowchart TD
    A[getLoggerLevel name] --> B[LogbackUtils.getLogger name]
    B --> C[getLevel logger]
    C --> D{logger.getLevel != null?}
    D -->|Yes| E[use explicit level]
    D -->|No| F[use logger.getEffectiveLevel]
    E --> G[getLevelString -> name]
    F --> G
```

### Management flow

```mermaid
flowchart TD
    A[LoggingUtils.load / loadAll] --> B[ServiceLoader -> LogbackLogging]
    B --> C[getLoggerNames -> LoggerContext.getLoggerList]
    B --> D[setLoggerLevel -> LogbackUtils.setLoggerLevel]
    D --> E[logger.setLevel Level.toLevel]
```

## Module Dependencies

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOGBACK[microsphere-logback]
    MJA[microsphere-java-annotations optional] --> LOGBACK
    MJC[microsphere-java-core optional] --> LOGBACK
    SLF4J[slf4j-api optional] --> LOGBACK
    LB[logback-classic optional] --> LOGBACK
    LOGBACK --> SPI[META-INF/services/io.microsphere.logging.Logging]
```
