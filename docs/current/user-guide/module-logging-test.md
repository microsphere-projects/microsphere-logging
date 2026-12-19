# Module `microsphere-logging-test` — User Guide

[中文版](./module-logging-test.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-logging-test.md)

## Overview

`microsphere-logging-test` provides JUnit extensions that repeat a test once per logging level. It supports both
**JUnit 4** (via a `TestRule`) and **JUnit Jupiter 5** (via `@TestTemplate` / `@ClassTemplate` annotations). In each
iteration it sets the desired level on every SPI-discovered `Logging`, then restores the original levels afterwards.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-test</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API Reference

### JUnit 4

#### Class: `io.microsphere.logging.test.junit4.LoggingLevelsRule`

- `static LoggingLevelsRule levels(String... levels)` — factory creating a rule for the given levels. Constructor is `protected`.
- `Statement apply(Statement base, Description description)` — wraps the test in a `LoggingLevelsStatement`.
- Typical use: `@ClassRule public static final LoggingLevelsRule rule = LoggingLevelsRule.levels("TRACE", "DEBUG", "INFO");`

#### Class: `LoggingLevelsStatement` (extends `Statement`)

- `void evaluate()` — for each SPI `Logging`, records the current level of the test class's package logger, sets each
  configured level in turn and re-evaluates the wrapped statement, then restores the original level in a `finally`
  block. Adds a child `Description` per level.

### JUnit Jupiter 5

#### Annotation: `io.microsphere.logging.test.jupiter.LoggingLevelsTest`

- Meta-annotated with `@TestTemplate` and `@ExtendWith(LoggingLevelsTestExtension.class)`.
- Attributes: `Class<?>[] loggingClasses() default {}` (loggers to configure), `String[] levels()` (required).
- Target: `ANNOTATION_TYPE`, `METHOD`; `RUNTIME`, `@Inherited`, `@Documented`.

#### Annotation: `io.microsphere.logging.test.jupiter.LoggingLevelsClass`

- Meta-annotated with `@ClassTemplate` and `@ExtendWith(LoggingLevelsClassExtension.class)`.
- Attributes: `Class<?>[] loggingClasses() default {}`, `String[] levels()` (required).
- Target: `ANNOTATION_TYPE`, `TYPE`.

#### Class: `LoggingLevelsExtension<A extends Annotation>` (abstract)

Source: `.../jupiter/extension/logging/LoggingLevelsExtension.java`. Implements both `ClassTemplateInvocationContextProvider`
and `TestTemplateInvocationContextProvider`, always reporting support (`supportsClassTemplate` / `supportsTestTemplate`
return `true`).

- `provideTestTemplateInvocationContexts(ExtensionContext)` and `provideClassTemplateInvocationContexts(...)` produce one
  invocation context per declared level.
- `provideInvocationContexts(...)` calls `LoggingUtils.loadAll()`, resolves annotation attributes (including meta-annotations),
  resolves logger names, and builds a `LoggingLevelTemplateInvocationContext` per level.
- `getLoggerNames(...)` uses `loggingClasses()` class names, or falls back to the test class's package name when empty.

Supporting classes (all in `.../jupiter/extension/logging/`):

| Class | Role |
|-------|------|
| `LoggingLevelTemplateInvocationContext` | Implements both invocation-context interfaces; display name `[<LEVEL>]`; contributes a `LoggingLevelCallback` and, for class templates, a `LoggingLevelParameterResolver` |
| `LoggingLevelCallback` | `BeforeEachCallback` + `AfterEachCallback`: saves each logger's original level, applies the target level, restores afterwards |
| `LoggingLevelParameterResolver` | Injects the level (`String`) or its index (`int`) into test/class-template parameters |
| `LoggingLevelsAttributes` | Simple holder for `loggingClasses` and `levels` |
| `LoggingLevelsTestExtension` / `LoggingLevelsClassExtension` | Concrete extensions bound to each annotation |

## Code Examples

Derived from `microsphere-logging-test/src/test/java/io/microsphere/logging/test/jupiter/LoggingLevelsTestTest.java`,
`.../junit4/LoggingLevelsRuleTest.java`, and `.../DefaultLoggingLevelsClass.java`.

```java
// JUnit 5: run the test once per level; assert the level is not INFO
import io.microsphere.logging.test.jupiter.LoggingLevelsTest;
import static io.microsphere.logging.LoggingUtils.loadAll;

@Test
@LoggingLevelsTest(loggingClasses = {MyService.class}, levels = {"WARN", "ERROR"})
void test() {
    for (Logging logging : loadAll()) {
        assertNotEquals("INFO", logging.getLoggerLevel(MyService.class.getName()));
    }
}

// JUnit 5: compose a reusable class-level annotation
@Target(TYPE) @Retention(RUNTIME)
@LoggingLevelsClass(levels = {"TRACE", "INFO", "WARN"})
public @interface DefaultLoggingLevelsClass {}

// JUnit 4: iterate levels via a @ClassRule
@ClassRule
public static final LoggingLevelsRule loggingLevelsRule = levels("TRACE", "DEBUG", "INFO");
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Since: `1.0.0`
- Changelog summary: 0.3.x aligned with `microsphere-java` 0.3.x and refreshed docs; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | JUnit 4 + JUnit Jupiter baseline |
| 11 | Yes | Verified in CI |
| 17 | Yes | Verified in CI |
| 21 | Yes | Verified in CI |
| 25 | Yes | Verified in CI |

| Dependency | Version / Range | Scope |
|------------|----------------|-------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-core` | `0.3.22` (BOM-managed) | optional |
| `junit:junit`, `junit-jupiter`, `junit-jupiter-engine` | BOM-managed | optional (compile) |
| `microsphere-logback`, `slf4j-api`, `logback-classic`, `junit-vintage-engine`, `microsphere-java-test` | BOM-managed | test |
