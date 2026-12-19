# Module `microsphere-logging-commons` — User Guide

[中文版](./module-commons.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-commons.md)

## Overview

`microsphere-logging-commons` is the framework-agnostic core of Microsphere Logging. It defines the `Logging`
management contract, the SPI loading utilities (`LoggingUtils`), the level-resolution strategy, a property-name
constant, and the JMX bridge (`LoggingMXBeanAdapter` / `LoggingMXBeanRegistrar`). All backend modules (JUL, Log4j,
Log4j2, Logback) depend on it and implement the `Logging` interface declared here.

Artifact coordinates:

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-commons</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Interface: `Logging`

The management interface for a logging framework; largely compatible with `java.util.logging.LoggingMXBean`.
Source: `microsphere-logging-commons/src/main/java/io/microsphere/logging/Logging.java`.

#### Method: `String getRootLoggerName()`

- Description: Returns the name of the root logger (non-null). Each backend defines its own value: JUL `""`, Log4j `"root"`, Log4j2 / Logback `"ROOT"`.
- Parameters: none
- Returns: `String` — the root logger name
- Throws: none

#### Method: `List<String> getLoggerNames()`

- Description: Returns the names of all currently registered loggers.
- Parameters: none
- Returns: `List<String>` — non-null list of logger names
- Throws: none

#### Method: `Set<String> getSupportedLoggingLevels()`

- Description: Returns the set of log-level names supported by the backend (e.g. `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`).
- Parameters: none
- Returns: `Set<String>` — non-null set of level names
- Throws: none

#### Method: `String getLoggerLevel(String loggerName)`

- Description: Gets the level name associated with a logger. Returns `null` if the logger does not exist; returns an empty string when the level is inherited from an ancestor.
- Parameters: `loggerName` — the logger name to query
- Returns: `String` (nullable) — level name, empty string, or `null`
- Throws: none

#### Method: `void setLoggerLevel(String loggerName, String levelName)`

- Description: Sets a logger to a new level. Passing `null` restores inheritance from the nearest ancestor with a concrete level.
- Parameters: `loggerName` — logger name (must be non-null); `levelName` — level name, or `null` to inherit
- Returns: `void`
- Throws: `IllegalArgumentException` if the logger does not exist or `levelName` is invalid

#### Method: `String getParentLoggerName(String loggerName)` (default)

- Description: Computes the nearest existing parent name using dot notation. Returns `null` for the root logger; for a name without a dot, returns the root logger name.
- Parameters: `loggerName` — the logger name
- Returns: `String` (nullable)
- Throws: none

#### Method: `String getName()`

- Description: Returns the human-readable framework name, e.g. `"Java Logging"`, `"Log4j"`, `"Log4j2"`, `"Logback"`.
- Parameters: none
- Returns: `String` — non-null framework name
- Throws: none

> `Logging` also extends `io.microsphere.lang.Prioritized`, so implementations expose `int getPriority()` used by SPI loading.

### Class: `LoggingUtils`

Static utilities for loading `Logging` implementations via Java `ServiceLoader`. Source:
`.../logging/LoggingUtils.java`.

| Method | Description | Returns | Throws |
|--------|-------------|---------|--------|
| `List<Logging> loadAll()` | Loads all `Logging` implementations, sorted by priority, using the caller's class loader | non-null `List<Logging>` | `IllegalArgumentException` if none declared in `META-INF/services` |
| `List<Logging> loadAll(ClassLoader classLoader)` | Same as above with an explicit class loader | non-null `List<Logging>` | `IllegalArgumentException` |
| `Logging load()` | Loads the single highest-priority `Logging` | non-null `Logging` | `IllegalArgumentException` |
| `Logging load(ClassLoader classLoader)` | Same as above with an explicit class loader | non-null `Logging` | `IllegalArgumentException` |

### Interface: `LoggingLevelsResolver` and `DefaultLoggingLevelsResolver`

- `Set<String> resolve(Class<?> levelClass)` — resolves all supported level names from a framework's `Level` class by reflecting over its public static final fields of that type.
- `DefaultLoggingLevelsResolver.INSTANCE` is the shared singleton; every backend uses it to build its `ALL_LEVELS` set.

### Interface: `constants.PropertyConstants`

- `String MICROSPHERE_LOGGING_PROPERTY_NAME_PREFIX` — the system-property prefix `"microsphere.logging."` (built from the microsphere-java core prefix).

### Class: `jmx.LoggingMXBeanAdapter`

Adapts any `Logging` instance to the standard `java.util.logging.LoggingMXBean` (also implements `DelegatingWrapper`).
Constructor `LoggingMXBeanAdapter(Logging logging)` requires a non-null delegate. It forwards `getLoggerNames()`,
`getLoggerLevel(String)`, `setLoggerLevel(String, String)`, `getParentLoggerName(String)`, and implements
`equals` / `hashCode` / `toString` / `getDelegate()` based on the delegate.

### Class: `jmx.LoggingMXBeanRegistrar`

Static helper that registers every SPI-loaded `Logging` as an MXBean on the platform MBean server.

| Method | Description | Returns |
|--------|-------------|---------|
| `List<ObjectInstance> registerAll()` | Registers all `Logging` instances using the default class loader | non-null list |
| `List<ObjectInstance> registerAll(ClassLoader cl)` | Registers all with an explicit class loader | non-null list |
| `ObjectInstance register(Logging logging)` | Registers one; returns `null` on failure, reuses an existing registration if present | nullable |
| `Set<ObjectInstance> getRegisteredLoggingObjectInstances()` | Queries all registered beans under the JMX domain | non-null set |

Object names use the domain `io.microsphere.logging` with `type=<logging.getName()>`, e.g.
`io.microsphere.logging:type=Logback`. Registration failures are logged as warnings and do not throw.

## Code Examples

The following examples are adapted from `microsphere-logging-commons/src/test/java/io/microsphere/logging/LoggingUtilsTest.java`
and the Javadoc examples in `jmx/LoggingMXBeanAdapter.java`.

```java
import io.microsphere.logging.Logging;
import java.util.List;
import static io.microsphere.logging.LoggingUtils.load;
import static io.microsphere.logging.LoggingUtils.loadAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// From LoggingUtilsTest: loadAll returns all SPI contributions (2 in the test fixture)
List<Logging> loggings = loadAll();
assertEquals(2, loggings.size());
assertEquals(loadAll(), loggings);

// From LoggingUtilsTest: load returns the highest-priority implementation
Logging logging = load();
assertInstanceOf(TestingLogging.class, logging);

// From LoggingMXBeanAdapter Javadoc: adapt a Logging to the standard MXBean
LoggingMXBeanAdapter adapter = new LoggingMXBeanAdapter(LoggingUtils.load());
String level = adapter.getLoggerLevel("io.microsphere");
adapter.setLoggerLevel("io.microsphere", "DEBUG");
String parent = adapter.getParentLoggerName("io.microsphere.logging"); // "io.microsphere"

// Register all discovered Logging implementations as MXBeans
List<ObjectInstance> beans = LoggingMXBeanRegistrar.registerAll();
```

> Note: the exact count and concrete class returned by `load()` depend on which backend modules and SPI files are on
> the classpath. The values above reflect this module's own test fixture (`TestingLogging` / `ThrowableLogging`,
> declared in `src/test/resources/META-INF/services/io.microsphere.logging.Logging`).

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` branch HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (tag dated 2026-12-05)
- Since: `1.0.0` (per class Javadoc `@since` tags)
- Changelog summary (from `release-notes.md`): the 0.3.x line aligned the build with `microsphere-java` 0.3.x, added
  the JMX `LoggingMXBean` adapter/registrar and refreshed the documentation; 0.3.2 was the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Compilation baseline inherited from `microsphere-build` |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `commons-logging`, `slf4j-api`, `log4j`, `log4j-api`, `log4j-core`, `logback-classic` | BOM-managed | optional |
| `junit-jupiter` | BOM-managed | test |
| Build parent `microsphere-build` | `1.0.3` | build |
