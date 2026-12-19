# Module `microsphere-logging-examples` — Developer Guide

[中文版](./module-examples.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-examples.md)

## Architecture Design

This is a single-class demonstration module with no library layers. Its role in the reactor is to provide a runnable
integration point where all backends are on the classpath simultaneously, so the SPI resolution performed by
`LoggingUtils.load()` can be observed end-to-end. Publishing is disabled
(`central-publishing-maven-plugin` → `<skipPublishing>true</skipPublishing>`).

## Source Code Analysis

### `LoggingExample` (`LoggingExample.java:33-45`)

- `private static final Logger logger = getLogger(LoggingExample.class)` (`:35`) — obtains the project's `Logger` from `microsphere-java-core`.
- `main(String[])` (`:37-44`):
  - `Logging logging = load();` (`:39`) — triggers SPI discovery; the highest-priority `Logging` on the classpath wins.
  - Two `logger.info(...)` calls with `{}` placeholders (`:40`,`:43`) print the resolved framework name and all logger names.

There is no branching, state or error handling; the educational value is in the classpath/dependency wiring and the
SPI call path.

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Service Locator | `LoggingUtils.load()` | Resolve the active backend at runtime |
| Static logger | `private static final Logger` | Standard logging idiom |
| Demonstration / Samples pattern | whole module | Runnable example wiring all modules together |

## Workflow

```mermaid
flowchart TD
    A[main] --> B[load via LoggingUtils]
    B --> C[ServiceLoader scans all backend SPI files]
    C --> D[JavaLogging +10 / Logback 0 / Log4j -3 / Log4j2 -5]
    D --> E[highest priority selected]
    E --> F[logger.info name and logger names]
```

## Module Dependencies

```mermaid
flowchart LR
    BOM[microsphere-logging-dependencies import] --> EX[microsphere-logging-examples]
    JC[microsphere-java-core] --> EX
    JL[microsphere-java-logging] --> EX
    LB[microsphere-logback] --> EX
    L4J[microsphere-log4j] --> EX
    L4J2[microsphere-log4j2] --> EX
    LIBS[logback-classic / log4j / log4j-core] --> EX
    EX --> MAIN[LoggingExample.main]
```
