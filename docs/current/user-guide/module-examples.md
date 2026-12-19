# Module `microsphere-logging-examples` — User Guide

[中文版](./module-examples.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-examples.md)

## Overview

`microsphere-logging-examples` is a runnable demonstration module. It is not published (`central-publishing-maven-plugin`
is configured with `<skipPublishing>true</skipPublishing>`). It wires in **all** backends (JUL, Log4j, Log4j2, Logback)
plus `microsphere-java-core` so the SPI loader can resolve a real `Logging` implementation at runtime.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-examples</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### Class: `io.microsphere.logging.examples.LoggingExample`

Source: `microsphere-logging-examples/src/main/java/io/microsphere/logging/examples/LoggingExample.java`.

| Member | Description |
|--------|-------------|
| `private static final Logger logger` | `LoggerFactory.getLogger(LoggingExample.class)` |
| `public static void main(String[] args)` | Loads the highest-priority `Logging` via `LoggingUtils.load()` and logs its name and logger names |

`main` performs two operations:

1. `Logging logging = load();` — resolves the highest-priority `Logging` from SPI.
2. `logger.info(...)` calls print the framework name (`logging.getName()`) and all logger names (`logging.getLoggerNames()`).

There is no public instance API beyond the `main` entry point; this module is documentation-by-example rather than a
library.

## Code Examples

Full source of `LoggingExample.java` (this is the example):

```java
import io.microsphere.logging.Logger;
import io.microsphere.logging.Logging;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.logging.LoggingUtils.load;

public class LoggingExample {
    private static final Logger logger = getLogger(LoggingExample.class);

    public static void main(String[] args) {
        // The highest priority Logging instance will be loaded
        Logging logging = load();
        logger.info("The name of Logging : {}", logging.getName());

        // All logger names of Logging
        logger.info("All logger names of Logging : {}", logging.getLoggerNames());
    }
}
```

Run it against the `release` branch:

```bash
mvn -pl microsphere-logging-examples -am package
mvn -pl microsphere-logging-examples exec:java \
  -Dexec.mainClass=io.microsphere.logging.examples.LoggingExample
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05) — note this module sets `skipPublishing=true` and is not published
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Inherits project baseline |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-dependencies` BOM | `${revision}` | import |
| `microsphere-java-core`, `microsphere-java-logging`, `microsphere-logback`, `microsphere-log4j`, `microsphere-log4j2` | `${revision}` (BOM-managed) | compile |
| `logback-classic`, `log4j`, `log4j-core` | BOM-managed | compile |
