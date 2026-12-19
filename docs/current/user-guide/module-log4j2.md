# Module `microsphere-log4j2` — User Guide

[中文版](./module-log4j2.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-log4j2.md)

## Overview

`microsphere-log4j2` adapts **Apache Log4j 2** to the Microsphere Logging contract. Beyond the standard `Logging` and
`LoggerFactory` adapters, this module adds testing-oriented infrastructure: an in-memory `Appender` that buffers
`LogEvent`s, a comparator for event timestamps, a delegating layout and a "smart" file-appender layout that reuses
the target file appender's layout.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-log4j2</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Class: `io.microsphere.logging.log4j2.Log4j2Logging`

Source: `.../log4j2/Log4j2Logging.java`.

| Member | Value / Behavior |
|--------|------------------|
| `PRIORITY` | `NORMAL_PRIORITY - 5` |
| `ALL_LEVELS` | `OFF, FATAL, ERROR, WARN, INFO, DEBUG, TRACE, ALL` (from `org.apache.logging.log4j.Level`) |
| `getRootLoggerName()` | `LogManager.ROOT_LOGGER_NAME` (`"ROOT"`) |
| `getName()` | `"Log4j2"` |

`getLoggerNames()` maps `Log4j2Utils.getLoggers()` to names; level operations delegate to `Log4j2Utils`.

### Class: `io.microsphere.logging.log4j2.Log4j2LoggerFactory`

- `LOG4J2_LOGGER_CLASS_NAME` = `"org.apache.logging.log4j.Logger"`
- `createLogger(String name)` — returns a `Log4j2Logger`
- `getPriority()` — returns `Log4j2Logging.PRIORITY`

### Class: `Log4j2Logger` (package-private)

Adapter over `org.apache.logging.log4j.Logger`, extending `AbstractLogger`, implementing `DelegatingWrapper`. Forwards
all `isXxxEnabled()` and `trace/debug/info/warn/error(String[, Throwable])` methods; `getDelegate()` returns the
underlying Log4j2 logger.

### Class: `io.microsphere.logging.log4j2.util.Log4j2Utils`

Source: `.../log4j2/util/Log4j2Utils.java`. Key methods:

| Method | Description |
|--------|-------------|
| `Configuration getConfiguration()` | Current `LoggerContext` configuration |
| `LoggerContext getLoggerContext()` | `(LoggerContext) LogManager.getContext(false)` |
| `Logger getLogger(String)` / `getLogger(Class<?>)` | Resolve a core `Logger` |
| `Level getLevel(String)` / `getLevel(Logger)` | Resolve level (`logger.getLevel()`) |
| `void setLoggerLevel(String, String)` / `(Logger, String)` / `(Logger, Level)` | Set level; `null` string → `Level.toLevel(null)` |
| `String getLevelString(String)` / `(Level)` | Level as string |
| `Collection<Logger> getLoggers()` | All loggers in context |
| `<T extends Appender> T findAppender(String name)` | Find appender by name |
| `void doInLogger(Consumer<Logger>)` | Apply a consumer to every logger |
| `void addAppender(Appender, Iterable<Logger>)` / `addAppenderForAllLoggers(Appender)` | Start + register appender, attach to logger configs, `updateLoggers()` (synchronized on a mutex) |
| `void removeAppender(Appender, Iterable<Logger>)` / `removeAppenderForAllLoggers(Appender)` | Stop + remove appender and detach from logger configs |

### Class: `io.microsphere.logging.log4j2.appender.InMemoryAppender`

Source: `.../log4j2/appender/InMemoryAppender.java`. An `AbstractLifeCycle` + `Appender` that stores `LogEvent`s in a
`ConcurrentSkipListSet` ordered by `LogEventComparator`, evicting the oldest when capacity is reached.

| Constant | Value |
|----------|-------|
| `NAME` | `"InMemory"` |
| `PROPERTY_NAME_PREFIX` | `"microsphere.logging.log4j2.appender.in-memory."` |
| `LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME` | `"microsphere.logging.log4j2.appender.in-memory.max-capacity"` |
| `DEFAULT_LOG_EVENTS_MAX_CAPACITY` | `"99999"` |

Methods: `getMaxCapacity()` / `setMaxCapacity(int)`, `append(LogEvent)` (evicts `pollFirst()` at capacity), `getName()`
(`"InMemory"`), `getLayout()` (`null`), `ignoreExceptions()` (`false`), `getHandler()` (`null`), `setHandler()` (no-op),
`start()`, `stop()` (clears buffered events), `transfer(Appender)` (polls all events into another appender), and static
`findInMemoryAppender()` (looks up the appender named `InMemory`).

### Class: `io.microsphere.logging.log4j2.LogEventComparator`

`Comparator<LogEvent>` singleton `INSTANCE`. Compares `getInstant().getEpochMillisecond()` then
`getInstant().getNanoOfMillisecond()` for stable chronological ordering.

### Class: `io.microsphere.logging.log4j2.constants.PropertyConstants`

- `MICROSPHERE_LOG4J2_PROPERTY_NAME_PREFIX` = `"microsphere.logging.log4j2."`
- `MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX` = `"microsphere.logging.log4j2.appender."`

### Layouts

- `DelegatingLayout<T>` — wraps a `Layout<T>` delegate (constructor with delegate or no-arg + `setDelegate`); forwards
  `getHeader`, `getFooter`, `toByteArray`, `toSerializable`, `getContentType`, `getContentFormat`, `encode`; exposes
  `getDelegate()` / `setDelegate()`.
- `SmartFileAppenderLayout<T>` — built from a `LoggerContext`; selects per-logger a `Layout` taken from that logger's
  `RollingFileAppender` (preferred) or `FileAppender`, excluding the `InMemory` appender, walking up parent loggers,
  falling back to `DEFAULT_LAYOUT` (pattern `"%m"`). `getDelegate(LogEvent)` resolves by event logger name.

## Code Examples

Derived from the Log4j2 test cases (`Log4j2UtilsTest.java`, `InMemoryAppenderTest.java`, `LogEventComparatorTest.java`,
`SmartFileAppenderLayoutTest.java`, `DelegatingLayoutTest.java`) and the embedded Javadoc examples.

```java
import io.microsphere.logging.log4j2.Log4j2Logging;
import io.microsphere.logging.log4j2.appender.InMemoryAppender;
import io.microsphere.logging.log4j2.util.Log4j2Utils;
import org.apache.logging.log4j.core.LogEvent;

Log4j2Logging logging = new Log4j2Logging();
logging.getRootLoggerName();                       // "ROOT"
logging.getName();                                 // "Log4j2"
logging.setLoggerLevel("io.microsphere", "DEBUG");

// Attach an in-memory appender to every logger, then find it again by name
InMemoryAppender appender = new InMemoryAppender();
appender.setMaxCapacity(1000);
Log4j2Utils.addAppenderForAllLoggers(appender);
InMemoryAppender registered = InMemoryAppender.findInMemoryAppender(); // the registered appender
Log4j2Utils.removeAppenderForAllLoggers(appender);

// Transfer buffered events to another appender
InMemoryAppender source = new InMemoryAppender();
source.start();
// source.append(event);
// source.transfer(targetAppender);
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Log4j2 baseline |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-annotations`, `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `log4j-api`, `log4j-core` | BOM-managed | optional |
| `junit-jupiter`, `junit-jupiter-engine` | BOM-managed | test |

### SPI registration

- `META-INF/services/io.microsphere.logging.Logging` → `io.microsphere.logging.log4j2.Log4j2Logging`
- `META-INF/services/io.microsphere.logging.LoggerFactory` → `io.microsphere.logging.log4j2.Log4j2LoggerFactory`
