# Module `microsphere-java-logging` — User Guide

[中文版](./module-java-logging.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-java-logging.md)

## Overview

`microsphere-java-logging` adapts the JDK's built-in `java.util.logging` (JUL) framework to the `Logging` contract. It
provides the `JavaLogging` implementation and registers it for SPI discovery. Among the bundled backends it has the
highest priority, so `LoggingUtils.load()` selects it when multiple backends are present.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-java-logging</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Class: `io.microsphere.logging.jdk.JavaLogging`

Source: `microsphere-java-logging/src/main/java/io/microsphere/logging/jdk/JavaLogging.java`.

Constants:

| Constant | Value | Meaning |
|----------|-------|---------|
| `ROOT_LOGGER_NAME` | `""` | JUL root logger name (empty string) |
| `PRIORITY` | `NORMAL_PRIORITY + 10` | SPI selection priority (highest among bundled backends) |
| `ALL_LEVELS` | resolved from `java.util.logging.Level` | `OFF, SEVERE, WARNING, INFO, CONFIG, FINE, FINER, FINEST, ALL` |

#### Method: `String getRootLoggerName()`

- Description: Returns `""` (the JUL root logger name).
- Returns: `String` — empty string

#### Method: `List<String> getLoggerNames()`

- Description: Delegates to `LogManager.getLoggingMXBean().getLoggerNames()`.
- Returns: non-null `List<String>`

#### Method: `Set<String> getSupportedLoggingLevels()`

- Description: Returns `ALL_LEVELS`, resolved from the static final fields of `java.util.logging.Level`.
- Returns: non-null `Set<String>`

#### Method: `String getLoggerLevel(String loggerName)`

- Description: Delegates to the JUL `LoggingMXBean`.
- Parameters: `loggerName` — logger name
- Returns: level name, empty string when inherited, or `null` when the logger does not exist

#### Method: `void setLoggerLevel(String loggerName, String levelName)`

- Description: Delegates to the JUL `LoggingMXBean` (`null` restores inheritance).
- Parameters: `loggerName`, `levelName`
- Throws: `IllegalArgumentException` for an invalid logger or level

#### Method: `String getParentLoggerName(String loggerName)`

- Description: Delegates to the JUL `LoggingMXBean`.
- Returns: parent logger name (nullable)

#### Method: `String getName()`

- Description: Returns `"Java Logging"`.
- Returns: `String`

#### Method: `int getPriority()`

- Description: Returns `PRIORITY` (`NORMAL_PRIORITY + 10`).
- Returns: `int`

## Code Examples

Adapted from `microsphere-java-logging/src/test/java/io/microsphere/logging/jdk/JavaLoggingTest.java` and the Javadoc
usage examples embedded in `JavaLogging.java`.

```java
import io.microsphere.logging.jdk.JavaLogging;
import static io.microsphere.logging.LoggingUtils.load;

JavaLogging logging = new JavaLogging();
String root = logging.getRootLoggerName();          // "" (JUL root)
String name = logging.getName();                    // "Java Logging"
int priority = logging.getPriority();               // JavaLogging.PRIORITY
java.util.Set<String> levels = logging.getSupportedLoggingLevels();

logging.setLoggerLevel("io.microsphere", "FINE");   // change level at runtime
String level = logging.getLoggerLevel("io.microsphere");
String parent = logging.getParentLoggerName("io.microsphere.logging"); // "io.microsphere"

// Or let SPI pick the highest-priority backend
io.microsphere.logging.Logging active = load();     // JavaLogging when it is the only/first backend
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Uses only JDK core `java.util.logging` |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-commons` | `${revision}` = `0.3.3-SNAPSHOT` | compile |
| `microsphere-java-annotations`, `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `junit-jupiter`, `junit-jupiter-engine` | BOM-managed | test |

### SPI registration

`src/main/resources/META-INF/services/io.microsphere.logging.Logging` contains:

```
io.microsphere.logging.jdk.JavaLogging
```
