# Module `microsphere-logging-commons` — Developer Guide

[中文版](./module-commons.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-commons.md)

## Architecture Design

`microsphere-logging-commons` is the dependency root of the whole project. Its layers:

| Layer | Classes | Responsibility |
|-------|---------|----------------|
| Contract | `Logging`, `LoggingLevelsResolver` | Define backend-agnostic management operations |
| Strategy | `DefaultLoggingLevelsResolver` | Reflect level constants from a framework's `Level` class |
| Bootstrap | `LoggingUtils` | Discover `Logging` implementations via SPI, sorted by priority |
| Constants | `constants.PropertyConstants` | Namespace system properties (`microsphere.logging.`) |
| JMX bridge | `jmx.LoggingMXBeanAdapter`, `jmx.LoggingMXBeanRegistrar` | Expose discovered `Logging` instances as standard MXBeans |

The module depends on `microsphere-java-core` (optional) for `Prioritized`, `DelegatingWrapper`, `ServiceLoaderUtils`,
`ClassLoaderUtils` and annotations. All backend libraries are declared `optional` so consumers pull only what they use.

## Source Code Analysis

### `Logging` interface (`Logging.java:39-137`)

- Extends `io.microsphere.lang.Prioritized`, so implementations expose `getPriority()` — the value `LoggingUtils` uses to order discoveries.
- `getParentLoggerName(String)` (`:118-128`) is the only default method: it returns `null` for the root, otherwise the substring before the last `.`, or the root name when no dot exists.
- Nullability is expressed with `@Nonnull` / `@Nullable` from `microsphere-java-annotations`.

### `LoggingUtils` (`LoggingUtils.java:37-86`)

- `loadAll()` delegates to `loadAll(getClassLoader(LoggingUtils.class))` (`:45-47`).
- `loadAll(ClassLoader)` calls `ServiceLoaderUtils.loadServicesList(Logging.class, classLoader, true)` (`:58`) — the `true` likely enables validation/required semantics.
- `load()` and `load(ClassLoader)` call `loadFirstService(...)` (`:69`, `:81`) to get the highest-priority service.
- Utility constructor is private (`:84`).

### `DefaultLoggingLevelsResolver` (`DefaultLoggingLevelsResolver.java:35-63`)

`resolve(Class<?>)` (`:55-62`) streams `levelClass.getFields()` and keeps fields that are `static`, `final`, and whose
type equals `levelClass`, then maps to field names and wraps in `unmodifiableSet`. This is why each backend's `ALL_LEVELS`
exactly mirrors the public static final constants of its `Level` class.

### `LoggingMXBeanAdapter` (`jmx/LoggingMXBeanAdapter.java:34-185`)

- Implements `LoggingMXBean` and `DelegatingWrapper`; holds a single `Logging logging` field (`:36`).
- Every MXBean method is a thin pass-through to the delegate (`:64-113`).
- `equals` (`:157-168`) compares the delegate with either another adapter's delegate or a raw `Logging`; `hashCode`/`toString` delegate too. `getDelegate()` returns the `Logging` (`:126-128`).

### `LoggingMXBeanRegistrar` (`jmx/LoggingMXBeanRegistrar.java:52-142`)

- `JMX_DOMAIN = "io.microsphere.logging"` (`:56`).
- `registerAll(ClassLoader)` (`:77-87`) iterates `loadAll(classLoader)`, calls `register(logging)` for each, collecting non-null `ObjectInstance`s.
- `register(Logging)` (`:96-114`): builds an adapter, computes an `ObjectName` of the form `io.microsphere.logging:type=<name>` (`:136-138`); if already registered, returns the existing instance and logs a warning; otherwise registers; all `Exception`s are caught and logged (returning `null`).
- `getRegisteredLoggingObjectInstances()` (`:122-130`) queries `queryMBeans` with wildcard type `*`.

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Strategy | `Logging`, `LoggingLevelsResolver` | Interchangeable management & level-resolution strategies per backend |
| Adapter | `LoggingMXBeanAdapter` | Adapts `Logging` to the JDK `LoggingMXBean` interface |
| Facade | `LoggingUtils`, `LoggingMXBeanRegistrar` | Simplify SPI loading and JMX registration behind static methods |
| Singleton | `DefaultLoggingLevelsResolver.INSTANCE` (`:37`) | One shared resolver |
| Null Object / Delegation | `DelegatingWrapper` implementations | Forward operations to a wrapped delegate |
| Template Strategy | `getParentLoggerName` default method | Provides reusable behavior while allowing overrides |

## Workflow

### SPI load + JMX registration flow

```mermaid
flowchart TD
    A[Caller: LoggingUtils.load / loadAll] --> B[getClassLoader]
    B --> C[ServiceLoaderUtils.loadServicesList]
    C --> D[Read META-INF/services/io.microsphere.logging.Logging]
    D --> E[Instantiate Logging implementations]
    E --> F[Sort by Prioritized.getPriority]
    F --> G[load: first / loadAll: list]

    G --> H[LoggingMXBeanRegistrar.registerAll]
    H --> I[for each Logging]
    I --> J[create LoggingMXBeanAdapter]
    J --> K{ObjectName already registered?}
    K -->|Yes| L[getObjectInstance + warn]
    K -->|No| M[registerMBean on platform MBeanServer]
    M --> N[collect ObjectInstance]
    L --> N
    N --> O[return unmodifiable list]
```

### Level-resolution flow

```mermaid
flowchart TD
    A[resolve Level.class] --> B[levelClass.getFields]
    B --> C{static && final && type == levelClass?}
    C -->|Yes| D[collect field name]
    C -->|No| E[skip]
    D --> F[unmodifiableSet of names]
    E --> B
    F --> G[backend ALL_LEVELS]
```

## Module Dependencies

```mermaid
flowchart LR
    subgraph external[External (optional)]
        MJC[microsphere-java-core]
        MJA[microsphere-java-annotations]
        LIBS[commons-logging / slf4j / log4j / log4j-api / logback-classic]
    end
    COMMONS[microsphere-logging-commons] --> MJC
    COMMONS --> MJA
    COMMONS -.optional.-> LIBS
    JAVA_LOG[microsphere-java-logging] --> COMMONS
    LOG4J[microsphere-log4j] --> COMMONS
    LOG4J2[microsphere-log4j2] --> COMMONS
    LOGBACK[microsphere-logback] --> COMMONS
    TEST[microsphere-logging-test] --> COMMONS
```
