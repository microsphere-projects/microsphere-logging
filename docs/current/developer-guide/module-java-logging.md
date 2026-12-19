# Module `microsphere-java-logging` — Developer Guide

[中文版](./module-java-logging.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-java-logging.md)

## Architecture Design

This module is the thinnest backend adapter: a single class, `JavaLogging`, implementing the `Logging` contract by
delegating to the JDK's own `java.util.logging.LogManager.getLoggingMXBean()`. There is no logger-factory adapter
because the JDK backend does not wrap `Logger` instances — management operations go straight to the platform MXBean.

## Source Code Analysis

### `JavaLogging` (`JavaLogging.java:37-173`)

- Constants (`:42-56`): `ROOT_LOGGER_NAME = ""`, `PRIORITY = NORMAL_PRIORITY + 10`, `ALL_LEVELS = INSTANCE.resolve(Level.class)`, and a static `loggingMXBean = LogManager.getLoggingMXBean()` (`:56`).
- Because `PRIORITY` is the highest among bundled backends (`+10`), `LoggingUtils.load()` selects JUL when several backends are present.
- `getRootLoggerName()` returns the empty string (`:68-71`), matching JUL's convention.
- `getLoggerNames()` / `getLoggerLevel(String)` / `setLoggerLevel(String, String)` / `getParentLoggerName(String)` all forward to `loggingMXBean` (`:82-143`).
- `getSupportedLoggingLevels()` returns the precomputed `ALL_LEVELS` (`:97-100`).
- `getName()` returns `"Java Logging"` (`:154-157`); `getPriority()` returns `PRIORITY` (`:169-172`).

The static `loggingMXBean` is initialized once at class-load time, so all `JavaLogging` instances share the same JDK MXBean.

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Adapter | `JavaLogging` | Adapts the JDK `LoggingMXBean` to the project's `Logging` |
| Facade | static `loggingMXBean` | Single shared entry point to JUL management |
| Strategy | `implements Logging` | One selectable backend strategy among many |
| Eager singleton-like state | `static final loggingMXBean` | One shared platform MXBean |

## Workflow

### Management call flow

```mermaid
flowchart TD
    A[Client calls LoggingUtils.load] --> B[ServiceLoader finds JavaLogging]
    B --> C{PRIORITY highest?}
    C -->|Yes| D[returns JavaLogging instance]
    D --> E[caller invokes setLoggerLevel name, level]
    E --> F[JavaLogging.setLoggerLevel]
    F --> G[loggingMXBean.setLoggerLevel]
    G --> H[JUL LogManager updates logger]
    I[getLoggerNames / getLoggerLevel / getParentLoggerName] --> G
```

### SPI discovery of the JUL backend

```mermaid
flowchart TD
    A[Classpath scan META-INF/services/io.microsphere.logging.Logging] --> B[file content: io.microsphere.logging.jdk.JavaLogging]
    B --> C[reflective instantiation]
    C --> D[register as Logging strategy with priority NORMAL+10]
```

## Module Dependencies

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> JAVA_LOG[microsphere-java-logging]
    MJA[microsphere-java-annotations optional] --> JAVA_LOG
    MJC[microsphere-java-core optional] --> JAVA_LOG
    JUL[JDK java.util.logging] --> JAVA_LOG
    JAVA_LOG --> SPI[META-INF/services/io.microsphere.logging.Logging]
```
