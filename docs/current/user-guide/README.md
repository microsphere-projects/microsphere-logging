# User Guide — `current` (`release` branch)

[中文版](./README.zh.md) · [All documentation](../../README.md) · [Developer Guide](../developer-guide/README.md)

This is the User Guide for the `0.3.3-SNAPSHOT` document set, generated from the `release` branch. Each Maven module
has one independent file covering its **public APIs**, **runnable code examples** (sourced from the branch's test
cases), **version information** and **compatibility range**.

## Modules

| Module | Artifact | User Guide |
|--------|----------|------------|
| Commons (core API) | `microsphere-logging-commons` | [module-commons.md](./module-commons.md) · [中文](./module-commons.zh.md) |
| Java Logging (JUL) | `microsphere-java-logging` | [module-java-logging.md](./module-java-logging.md) · [中文](./module-java-logging.zh.md) |
| Log4j (1.x) | `microsphere-log4j` | [module-log4j.md](./module-log4j.md) · [中文](./module-log4j.zh.md) |
| Log4j2 | `microsphere-log4j2` | [module-log4j2.md](./module-log4j2.md) · [中文](./module-log4j2.zh.md) |
| Logback | `microsphere-logback` | [module-logback.md](./module-logback.md) · [中文](./module-logback.zh.md) |
| Test support | `microsphere-logging-test` | [module-logging-test.md](./module-logging-test.md) · [中文](./module-logging-test.zh.md) |
| Examples | `microsphere-logging-examples` | [module-examples.md](./module-examples.md) · [中文](./module-examples.zh.md) |
| Parent POM | `microsphere-logging-parent` | [module-parent.md](./module-parent.md) · [中文](./module-parent.zh.md) |
| Dependencies BOM | `microsphere-logging-dependencies` | [module-dependencies.md](./module-dependencies.md) · [中文](./module-dependencies.zh.md) |

## Quick start

Import the BOM, add one backend module, then load the active `Logging` instance via SPI:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.microsphere-projects</groupId>
      <artifactId>microsphere-logging-dependencies</artifactId>
      <version>0.3.2</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

```java
import io.microsphere.logging.Logging;
import static io.microsphere.logging.LoggingUtils.load;

Logging logging = load();                       // highest-priority Logging from SPI
System.out.println(logging.getName());          // e.g. "Java Logging"
logging.setLoggerLevel("io.microsphere", "DEBUG");
```

## Shared version facts

| Item | Value |
|------|-------|
| Current version | `0.3.3-SNAPSHOT` |
| Latest published version | `0.3.2` (2026-12-05) |
| Java baseline | 8 |
| Tested on JDK | 8, 11, 17, 21, 25 |
| `microsphere-java` BOM | `0.3.22` |
