# Developer Guide — `current` (`release` branch)

[中文版](./README.zh.md) · [All documentation](../../README.md) · [User Guide](../user-guide/README.md)

This is the Developer Guide for the `0.3.3-SNAPSHOT` document set, generated from the `release` branch. Each Maven
module has one independent file describing its **architecture**, **source-code analysis**, **design patterns**, a
**workflow flowchart** and a **module dependency diagram** (Mermaid). Every behavioral claim is traceable to a file in
that branch.

## Modules

| Module | Developer Guide |
|--------|-----------------|
| Commons (core API) | [module-commons.md](./module-commons.md) · [中文](./module-commons.zh.md) |
| Java Logging (JUL) | [module-java-logging.md](./module-java-logging.md) · [中文](./module-java-logging.zh.md) |
| Log4j (1.x) | [module-log4j.md](./module-log4j.md) · [中文](./module-log4j.zh.md) |
| Log4j2 | [module-log4j2.md](./module-log4j2.md) · [中文](./module-log4j2.zh.md) |
| Logback | [module-logback.md](./module-logback.md) · [中文](./module-logback.zh.md) |
| Test support | [module-logging-test.md](./module-logging-test.md) · [中文](./module-logging-test.zh.md) |
| Examples | [module-examples.md](./module-examples.md) · [中文](./module-examples.zh.md) |
| Parent POM | [module-parent.md](./module-parent.md) · [中文](./module-parent.zh.md) |
| Dependencies BOM | [module-dependencies.md](./module-dependencies.md) · [中文](./module-dependencies.zh.md) |

## System at a glance

```mermaid
flowchart TD
    APP[Application] --> U[LoggingUtils / LoggerFactory]
    U --> SPI[Java ServiceLoader]
    SPI --> L[Logging implementations]
    L --> JL[JavaLogging]
    L --> L4J[Log4jLogging]
    L --> L4J2[Log4j2Logging]
    L --> LB[LogbackLogging]
    JL & L4J & L4J2 & LB --> COMMONS[logging-commons contracts]
    COMMONS --> JMX[JMX Registrar / Adapter]
```

## Shared facts

| Item | Value |
|------|-------|
| Branch analyzed | `release` (HEAD `4c637ee`, 2026-12-05) |
| Working version | `0.3.3-SNAPSHOT`, latest tag `0.3.2` |
| Build parent | `microsphere-build:1.0.3` |
| `microsphere-java` BOM | `0.3.22` |
| Java baseline / CI matrix | 8 / 8, 11, 17, 21, 25 |
