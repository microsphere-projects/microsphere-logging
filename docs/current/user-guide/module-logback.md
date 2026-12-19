# Module `microsphere-logback` — User Guide

[中文版](./module-logback.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-logback.md)

## Overview

`microsphere-logback` adapts **Logback** (via its SLF4J `LoggerContext`) to the Microsphere Logging contract. It
provides the `LogbackLogging` implementation (with the baseline priority `NORMAL_PRIORITY`) and a `LogbackUtils`
helper for logger and level operations.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logback</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Class: `io.microsphere.logging.logback.LogbackLogging`

Source: `.../logback/LogbackLogging.java`.

| Member | Value / Behavior |
|--------|------------------|
| `PRIORITY` | `NORMAL_PRIORITY` |
| `ALL_LEVELS` | `OFF, ERROR, WARN, INFO, DEBUG, TRACE, ALL` (from `ch.qos.logback.classic.Level`) |
| `getRootLoggerName()` | `org.slf4j.Logger.ROOT_LOGGER_NAME` (`"ROOT"`) |
| `getName()` | `"Logback"` |
| `getLoggerNames()` | Streams `LoggerContext.getLoggerList()` names |
| `getLoggerLevel(String)` / `setLoggerLevel(String, String)` | Delegate to `LogbackUtils` |

### Class: `io.microsphere.logging.logback.util.LogbackUtils`

Source: `.../logback/util/LogbackUtils.java`.

| Method | Description | Notes |
|--------|-------------|-------|
| `LoggerContext getLoggerContext()` | The cached `(LoggerContext) LoggerFactory.getILoggerFactory()` | non-null |
| `Logger getLogger(String name)` / `getLogger(Class<?>)` | Resolve a `ch.qos.logback.classic.Logger` | nullable |
| `Level getLevel(String name)` / `getLevel(Logger)` | Get level; falls back to `getEffectiveLevel()` when `getLevel()` is `null` | nullable |
| `void setLoggerLevel(String, String)` | Set level by logger name | — |
| `void setLoggerLevel(Logger, String)` / `setLoggerLevel(Logger, Level)` | Set level on a logger; `null` string → `Level.toLevel(null)` | no-op if logger null |
| `String getLevelString(String)` / `getLevelString(Level)` | Level as string | nullable |

> Unlike Log4j2's `getLevel()`, Logback's resolver explicitly falls back to `getEffectiveLevel()`, so a logger with no
> explicitly assigned level still reports the effective inherited level.

## Code Examples

Derived from `microsphere-logback/src/test/java/io/microsphere/logging/logback/LogbackLoggingTest.java` and
`.../util/LogbackUtilsTest.java`, plus the embedded Javadoc examples.

```java
import io.microsphere.logging.logback.LogbackLogging;
import io.microsphere.logging.logback.util.LogbackUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;

LogbackLogging logging = new LogbackLogging();
logging.getRootLoggerName();                       // "ROOT"
logging.getName();                                 // "Logback"
logging.setLoggerLevel("io.microsphere", "DEBUG");

Logger logger = LogbackUtils.getLogger("io.microsphere");
LogbackUtils.setLoggerLevel(logger, "INFO");
Level level = LogbackUtils.getLevel("io.microsphere"); // explicit or effective level

ch.qos.logback.classic.LoggerContext context = LogbackUtils.getLoggerContext();
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Logback / SLF4J baseline |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-annotations`, `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `slf4j-api`, `logback-classic` | BOM-managed | optional |
| `junit-jupiter`, `junit-jupiter-engine` | BOM-managed | test |
| `microsphere-java-test` | BOM-managed | test |

### SPI registration

`META-INF/services/io.microsphere.logging.Logging` contains:

```
io.microsphere.logging.logback.LogbackLogging
```
