# Module `microsphere-logging-test` — Developer Guide

[中文版](./module-logging-test.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-logging-test.md)

## Architecture Design

The module has two parallel extension models:

| Model | Entry points | Engine |
|-------|--------------|--------|
| JUnit 4 | `LoggingLevelsRule`, `LoggingLevelsStatement` | `TestRule` + custom `Statement` |
| JUnit Jupiter 5 | `@LoggingLevelsTest`, `@LoggingLevelsClass`, `LoggingLevelsExtension` and supporting classes | `TestTemplate` / `ClassTemplate` invocation-context providers |

Both models share the same runtime behavior: discover all `Logging` via `LoggingUtils.loadAll()`, set the target level
on the relevant logger names, execute the test, then restore original levels.

## Source Code Analysis

### JUnit 4 path

- `LoggingLevelsRule` (`junit4/LoggingLevelsRule.java:33-71`): `levels(String...)` factory (`:68-70`); `apply(...)` returns `new LoggingLevelsStatement(base, description, levels)` (`:50-53`).
- `LoggingLevelsStatement` (`junit4/LoggingLevelsStatement.java`): holds `next`, `description`, `testClass`, `Set<String> levels`. `evaluate()`:
  - logger name = `testClass.getPackage().getName()`;
  - `loadAll(classLoader)`;
  - for each `Logging`, saves `originalLevel`, iterates levels (adding a child `Description` and calling `next.evaluate()` per level), and restores in a `finally` block.

### Jupiter path

- `LoggingLevelsTest` (`jupiter/LoggingLevelsTest.java:46-61`): meta-annotated `@TestTemplate` + `@ExtendWith(LoggingLevelsTestExtension.class)`; attributes `loggingClasses`, `levels`.
- `LoggingLevelsClass` (`jupiter/LoggingLevelsClass.java:46-61`): meta-annotated `@ClassTemplate` + `@ExtendWith(LoggingLevelsClassExtension.class)`.
- `LoggingLevelsExtension<A>` (`jupiter/extension/logging/LoggingLevelsExtension.java:56-221`):
  - constructor resolves `annotationType` from generic parameter via `JavaType.from(getClass()).as(LoggingLevelsExtension.class).getGenericType(0).toClass()` (`:70-79`).
  - `provideInvocationContexts(context, isClassTemplate)` (`:180-197`): `loadAll()`, `getLoggingLevelsAttributes(...)` (using `findMetaAnnotation` for composed annotations, `:138-149`), `getLoggerNames(...)` (`:213-220`, fallback to test class package), builds one `LoggingLevelTemplateInvocationContext` per level.
- `LoggingLevelTemplateInvocationContext` (`.../LoggingLevelTemplateInvocationContext.java`): display name `"[" + level + "]"`; `getAdditionalExtensions()` adds a `LoggingLevelCallback` and, for class templates, a `LoggingLevelParameterResolver`.
- `LoggingLevelCallback` (`.../LoggingLevelCallback.java`): `beforeEach` saves original levels per logger and applies the target; `afterEach` restores them.
- `LoggingLevelParameterResolver` (`.../LoggingLevelParameterResolver.java`): supports `String` (level) and `int` (index) parameters; resolves accordingly.
- Concrete extensions `LoggingLevelsTestExtension` / `LoggingLevelsClassExtension` bind the abstract engine to each annotation.

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Template Method | `LoggingLevelsExtension.provideInvocationContexts` | Shared algorithm with class vs test specialization flag |
| Decorator / Wrapper | `LoggingLevelsStatement` wraps `Statement` | Adds level-iteration behavior |
| Strategy | `LoggingLevelParameterResolver`, `LoggingLevelCallback` | Pluggable extensions contributed per invocation |
| Meta-annotation composition | `@DefaultLoggingLevelsClass` | Reusable composed annotations via `findMetaAnnotation` |
| Generic type resolution | `resolveAnnotationType()` | Infer annotation type from generic superclass |
| Save/restore (memento-like) | callbacks and statement | Capture original level, restore after test |

## Workflow

### Jupiter test-template flow

```mermaid
flowchart TD
    A[Test annotated @LoggingLevelsTest] --> B[LoggingLevelsTestExtension]
    B --> C[LoggingLevelsExtension.provideInvocationContexts]
    C --> D[LoggingUtils.loadAll]
    C --> E[resolve annotation attrs incl meta-annotation]
    C --> F[resolve logger names]
    C --> G[one LoggingLevelTemplateInvocationContext per level]
    G --> H[getAdditionalExtensions: LoggingLevelCallback]
    H --> I[beforeEach: save original, set target level]
    I --> J[execute test]
    J --> K[afterEach: restore original]
```

### JUnit 4 rule flow

```mermaid
flowchart TD
    A[@ClassRule LoggingLevelsRule.levels] --> B[apply -> LoggingLevelsStatement]
    B --> C[evaluate: loadAll]
    C --> D[for each Logging]
    D --> E[save original level]
    E --> F[for each level: setLoggerLevel + next.evaluate]
    F --> G[finally: restore original level]
```

## Module Dependencies

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> TEST[microsphere-logging-test]
    MJC[microsphere-java-core optional] --> TEST
    JUNIT4[junit:junit optional] --> TEST
    JUPITER[junit-jupiter optional] --> TEST
    LOGBACK[microsphere-logback test] --> TEST
    JUPITER_ENGINE[junit-jupiter-engine optional] --> TEST
```
