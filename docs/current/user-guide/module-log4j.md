# Module `microsphere-log4j` — User Guide

[中文版](./module-log4j.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-log4j.md)

## Overview

`microsphere-log4j` adapts **Log4j 1.x** (`org.apache.log4j`) to the Microsphere Logging contract. It supplies a
`Logging` implementation, a `LoggerFactory` SPI that creates wrapped loggers, and a utility class for repository and
level operations. Note that `Log4jLogger` and `Log4jLoggerFactory` are discovered through the `LoggerFactory` SPI,
while `Log4jLogging` is discovered through the `Logging` SPI.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-log4j</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Class: `io.microsphere.logging.log4j.Log4jLogging`

Source: `.../log4j/Log4jLogging.java`.

| Member | Value / Behavior |
|--------|------------------|
| `PRIORITY` | `NORMAL_PRIORITY - 3` |
| `ALL_LEVELS` | `OFF, FATAL, ERROR, WARN, INFO, DEBUG, TRACE, ALL` (from `org.apache.log4j.Level`) |
| `getRootLoggerName()` | `"root"` (from `Log4jUtils.ROOT_LOGGER_NAME`) |
| `getName()` | `"Log4j"` |

Methods `getLoggerNames()`, `getLoggerLevel(String)`, `setLoggerLevel(String, String)` delegate to
`Log4jUtils` and the Log4j `LoggerRepository`. The inherited default `getParentLoggerName(String)` uses dot notation.

### Class: `io.microsphere.logging.log4j.util.Log4jUtils`

Source: `.../log4j/util/Log4jUtils.java`.

| Method | Description | Notes |
|--------|-------------|-------|
| `LoggerRepository getLoggerRepository()` | Returns the shared `LogManager.getLoggerRepository()` | non-null |
| `String getRootLoggerName` (`ROOT_LOGGER_NAME`) | Root logger name `"root"` | constant |
| `Logger getLogger(String name)` | Gets a logger by name | asserts name non-null; may be null |
| `Logger getLogger(Class<?>)` | Gets a logger by class name | asserts class non-null |
| `Level getLevel(String name)` / `getLevel(Logger)` | Gets effective level | nullable |
| `void setLoggerLevel(String, String)` | Sets level by name | `null` → `Level.toLevel(null)` (DEBUG) |
| `void setLoggerLevel(Logger, String)` / `setLoggerLevel(Logger, Level)` | Sets level on a logger | no-op if logger null |
| `String getLevelString(String)` / `getLevelString(Level)` | Level as string | nullable |

### Class: `io.microsphere.logging.log4j.Log4jLoggerFactory`

- `LOG4J_LOGGER_CLASS_NAME` = `"org.apache.log4j.Logger"`
- `getDelegateLoggerClassName()` — returns the above class name (protected, used by the base `LoggerFactory`)
- `createLogger(String name)` — returns a `Log4jLogger` wrapping `org.apache.log4j.Logger`
- `getPriority()` — returns `Log4jLogging.PRIORITY`

### Class: `Log4jLogger` (package-private)

Adapter over `org.apache.log4j.Logger`, extending `AbstractLogger` and implementing `DelegatingWrapper`. It forwards
`isTraceEnabled/isDebugEnabled/isInfoEnabled/isWarnEnabled/isErrorEnabled` and the corresponding
`trace/debug/info/warn/error(String)` and `(String, Throwable)` methods; `isWarnEnabled()`/`isErrorEnabled()` use
`isEnabledFor(WARN/ERROR)`. `getDelegate()` returns the underlying `org.apache.log4j.Logger`.

## Code Examples

Derived from `microsphere-log4j/src/test/java/io/microsphere/logging/log4j/util/Log4jUtilsTest.java`,
`Log4jLoggerFactoryTest.java`, `Log4jLoggerTest.java` and `Log4JLoggingTest.java`, plus the embedded Javadoc examples.

```java
import io.microsphere.logging.log4j.Log4jLogging;
import io.microsphere.logging.log4j.Log4jLoggerFactory;
import io.microsphere.logging.log4j.util.Log4jUtils;
import io.microsphere.logging.Logger;

Log4jLogging logging = new Log4jLogging();
logging.getRootLoggerName();                 // "root"
logging.getName();                           // "Log4j"
logging.setLoggerLevel("io.microsphere", "DEBUG");

// Utility operations
org.apache.log4j.Logger logger = Log4jUtils.getLogger("io.microsphere");
Log4jUtils.setLoggerLevel(logger, "INFO");
org.apache.log4j.Level level = Log4jUtils.getLevel("io.microsphere");

// Factory creates wrapped loggers (also discovered via LoggerFactory SPI)
Logger wrapped = new Log4jLoggerFactory().createLogger("io.microsphere");
wrapped.info("application started");
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Log4j 1.x baseline |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `log4j:log4j` (1.x) | BOM-managed | optional |
| `junit-jupiter`, `junit-jupiter-engine` | BOM-managed | test |

### SPI registration

- `META-INF/services/io.microsphere.logging.Logging` → `io.microsphere.logging.log4j.Log4jLogging`
- `META-INF/services/io.microsphere.logging.LoggerFactory` → `io.microsphere.logging.log4j.Log4jLoggerFactory`
