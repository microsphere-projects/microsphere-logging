# Module `microsphere-log4j2` — Developer Guide

[中文版](./module-log4j2.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-log4j2.md)

## Architecture Design

| Layer | Classes | Responsibility |
|-------|---------|----------------|
| Management | `Log4j2Logging` | `Logging` contract over Log4j2 `LoggerContext` |
| Factory | `Log4j2LoggerFactory` | Creates `Log4j2Logger` wrappers |
| Logger adapter | `Log4j2Logger` | Wraps `org.apache.logging.log4j.Logger` |
| Utilities | `Log4j2Utils` | Context/configuration/appender operations |
| Testing appender | `appender.InMemoryAppender` | Buffers `LogEvent`s in memory with FIFO eviction |
| Comparator | `LogEventComparator` | Chronological `LogEvent` ordering |
| Layouts | `layout.DelegatingLayout`, `layout.SmartFileAppenderLayout` | Layout delegation and file-layout selection |
| Constants | `constants.PropertyConstants` | Property-name prefixes |

## Source Code Analysis

### `Log4j2Logging` (`Log4j2Logging.java:41-160`)

- `PRIORITY = NORMAL_PRIORITY - 5` (`:46`) — lowest among bundled backends; `ALL_LEVELS` from `org.apache.logging.log4j.Level` (`:53`).
- Root name = `LogManager.ROOT_LOGGER_NAME` = `"ROOT"`; name = `"Log4j2"`.
- `getLoggerNames()` maps `Log4j2Utils.getLoggers()` to names (`:79-85`); level ops delegate to `Log4j2Utils`.

### `Log4j2Utils` (`Log4j2Utils.java:44-320`)

- `getLoggerContext()` = `(LoggerContext) LogManager.getContext(false)` (`:181-183`); `getConfiguration()` = context config (`:53-56`).
- `getLevel(Logger)` uses `logger.getLevel()` (`:99-105`) — no effective-level fallback (contrast with Logback).
- Appender management is synchronized:
  - `addAppender(...)` (`:281-297`) uses a private `mutex` (`private static final Object mutex`, `:46`): starts the appender if needed, `configuration.addAppender`, calls `loggerConfig.addAppender(appender, null, null)` for each logger, then `loggerContext.updateLoggers()`.
  - `removeAppender(...)` (`:299-316`) synchronizes on the `loggerContext`, stops the appender, removes it from `configuration.getAppenders()`, calls `loggerConfig.removeAppender(name)` per logger, then `updateLoggers()`.
- `doInLogger(Consumer<Logger>)` (`:205-207`) applies a consumer to all loggers.

### `InMemoryAppender` (`appender/InMemoryAppender.java:43-303`)

- Extends `AbstractLifeCycle`, implements `Appender`; stores events in `ConcurrentSkipListSet<LogEvent>` ordered by `LogEventComparator.INSTANCE` (`:65`).
- `maxCapacity` from system property `microsphere.logging.log4j2.appender.in-memory.max-capacity`, default `99999` (`:58-76`); annotated `@ConfigurationProperty`.
- `append(LogEvent)` (`:125-131`): when `size() >= maxCapacity`, `pollFirst()` evicts the oldest, then adds.
- `getLayout()` returns `null`, `ignoreExceptions()` returns `false`, `getHandler()` returns `null`, `setHandler` is no-op (`:162-215`).
- `stop()` clears buffered events (`:257-261`); `transfer(Appender)` drains events into another appender via `pollFirst()` (`:278-283`); `findInMemoryAppender()` = `findAppender(NAME)` (`:300-302`).

### `LogEventComparator` (`LogEventComparator.java:30-66`)

- Singleton `INSTANCE`; `compare` first compares `getInstant().getEpochMillisecond()`, then `getInstant().getNanoOfMillisecond()` for sub-millisecond ordering (`:58-65`).

### Layouts

- `DelegatingLayout<T>` (`layout/DelegatingLayout.java:33-195`): holds a `Layout<T> delegate`, forwards all layout methods.
- `SmartFileAppenderLayout<T>` (`layout/SmartFileAppenderLayout.java:46-220`): constructor builds a `Map<loggerName, Layout>` by inspecting each logger's appenders (`:69-77`); `selectAppender` prefers `RollingFileAppender` over `FileAppender`, excludes the `InMemory` appender (`appendersMap.remove(NAME)`, `:96`), and recurses to the parent logger when no appenders (`:98-101`); falls back to `DEFAULT_LAYOUT` (pattern `"%m"`, `:48`). `getDelegate(event)` resolves by `event.getLoggerName()` (`:216-219`).

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Adapter / Strategy | `Log4j2Logging`, `Log4j2Logger` | Adapt Log4j2 to project contracts |
| Factory Method | `Log4j2LoggerFactory.createLogger` | Create backend loggers |
| Singleton | `LogEventComparator.INSTANCE`, `DefaultLoggingLevelsResolver.INSTANCE` | Shared stateless instances |
| Comparator / Strategy | `LogEventComparator` | Pluggable event ordering for the sorted set |
| Decorator / Delegation | `DelegatingLayout`, `DelegatingWrapper` | Wrap and forward to a delegate |
| Bounded buffer / Eviction | `InMemoryAppender` | `ConcurrentSkipListSet` with oldest-first eviction |
| Chain of Responsibility | `SmartFileAppenderLayout.selectAppender` | Walk parent loggers to find a file appender |
| Facade | `Log4j2Utils` | Simplify appender/level manipulation |

## Workflow

### Appender attachment flow

```mermaid
flowchart TD
    A[addAppenderForAllLoggers appender] --> B[getLoggerContext]
    B --> C[addAppender mutex-synchronized]
    C --> D{appender.isStarted?}
    D -->|No| E[appender.start]
    D -->|Yes| F[configuration.addAppender]
    E --> F
    F --> G[for each Logger: loggerConfig.addAppender]
    G --> H[loggerContext.updateLoggers]
```

### Event buffering, ordering and transfer

```mermaid
flowchart TD
    A[LogEvent] --> B[InMemoryAppender.append]
    B --> C{size >= maxCapacity?}
    C -->|Yes| D[pollFirst evict oldest]
    C -->|No| E[add event]
    D --> E
    E --> F[ConcurrentSkipListSet ordered by LogEventComparator]
    F --> G[transfer Appender: drain pollFirst into target]
    F --> H[stop: clear all events]
```

### Smart layout selection

```mermaid
flowchart TD
    A[event.getLoggerName] --> B[lookup delegatingLayouts]
    B --> C{found?}
    C -->|Yes| D[use selected Layout]
    C -->|No| E[DEFAULT_LAYOUT %m]
    D --> F[encode / toSerializable]
    E --> F
    subgraph init[Selection at construction]
        G[RollingFileAppender preferred] --> H[FileAppender fallback]
        H --> I[exclude InMemory]
        I --> J[recurse to parent logger]
    end
```

## Module Dependencies

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOG4J2[microsphere-log4j2]
    MJA[microsphere-java-annotations optional] --> LOG4J2
    MJC[microsphere-java-core optional] --> LOG4J2
    API[log4j-api optional] --> LOG4J2
    CORE[log4j-core optional] --> LOG4J2
    LOG4J2 --> SPI1[META-INF/services/io.microsphere.logging.Logging]
    LOG4J2 --> SPI2[META-INF/services/io.microsphere.logging.LoggerFactory]
```
