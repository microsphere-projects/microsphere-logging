# 模块 `microsphere-logging-test` — 开发者指南

[English](./module-logging-test.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-logging-test.zh.md)

## 架构设计

本模块有两条并行的扩展模型：

| 模型 | 入口 | 引擎 |
|------|------|------|
| JUnit 4 | `LoggingLevelsRule`、`LoggingLevelsStatement` | `TestRule` + 自定义 `Statement` |
| JUnit Jupiter 5 | `@LoggingLevelsTest`、`@LoggingLevelsClass`、`LoggingLevelsExtension` 及支持类 | `TestTemplate` / `ClassTemplate` 调用上下文提供者 |

两种模型共享相同的运行时行为：通过 `LoggingUtils.loadAll()` 发现所有 `Logging`，在相关 logger 名称上设置目标级别，
执行测试，然后恢复原级别。

## 源码分析

### JUnit 4 路径

- `LoggingLevelsRule`（`junit4/LoggingLevelsRule.java:33-71`）：`levels(String...)` 工厂（`:68-70`）；`apply(...)` 返回
  `new LoggingLevelsStatement(base, description, levels)`（`:50-53`）。
- `LoggingLevelsStatement`（`junit4/LoggingLevelsStatement.java`）：持有 `next`、`description`、`testClass`、`Set<String> levels`。
  `evaluate()`：logger 名称 = `testClass.getPackage().getName()`；`loadAll(classLoader)`；对每个 `Logging` 保存
  `originalLevel`，遍历级别（添加子 `Description` 并逐级别调用 `next.evaluate()`），最后在 `finally` 块中恢复。

### Jupiter 路径

- `LoggingLevelsTest`（`jupiter/LoggingLevelsTest.java:46-61`）：元注解 `@TestTemplate` +
  `@ExtendWith(LoggingLevelsTestExtension.class)`；属性 `loggingClasses`、`levels`。
- `LoggingLevelsClass`（`jupiter/LoggingLevelsClass.java:46-61`）：元注解 `@ClassTemplate` +
  `@ExtendWith(LoggingLevelsClassExtension.class)`。
- `LoggingLevelsExtension<A>`（`jupiter/extension/logging/LoggingLevelsExtension.java:56-221`）：
  - 构造器通过 `JavaType.from(getClass()).as(LoggingLevelsExtension.class).getGenericType(0).toClass()` 从泛型参数解析
    `annotationType`（`:70-79`）。
  - `provideInvocationContexts(context, isClassTemplate)`（`:180-197`）：`loadAll()`、
    `getLoggingLevelsAttributes(...)`（用 `findMetaAnnotation` 支持组合注解，`:138-149`）、`getLoggerNames(...)`
    （`:213-220`，回退到测试类包名），为每个级别构造一个 `LoggingLevelTemplateInvocationContext`。
- `LoggingLevelTemplateInvocationContext`（`.../LoggingLevelTemplateInvocationContext.java`）：显示名
  `"[" + level + "]"`；`getAdditionalExtensions()` 添加 `LoggingLevelCallback`，类模板还添加
  `LoggingLevelParameterResolver`。
- `LoggingLevelCallback`（`.../LoggingLevelCallback.java`）：`beforeEach` 保存每个 logger 的原级别并应用目标；
  `afterEach` 恢复。
- `LoggingLevelParameterResolver`（`.../LoggingLevelParameterResolver.java`）：支持 `String`（级别）和 `int`（索引）
  参数并相应解析。
- 具体扩展 `LoggingLevelsTestExtension` / `LoggingLevelsClassExtension` 将抽象引擎绑定到各注解。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 模板方法 | `LoggingLevelsExtension.provideInvocationContexts` | 共享算法 + 类/测试特化标志 |
| 装饰器 / 包装 | `LoggingLevelsStatement` 包装 `Statement` | 增加级别迭代行为 |
| 策略 | `LoggingLevelParameterResolver`、`LoggingLevelCallback` | 每次调用贡献的可插拔扩展 |
| 元注解组合 | `@DefaultLoggingLevelsClass` | 通过 `findMetaAnnotation` 支持可复用组合注解 |
| 泛型类型解析 | `resolveAnnotationType()` | 从泛型父类推断注解类型 |
| 保存/恢复（类似备忘录） | 回调与 statement | 捕获原级别，测试后恢复 |

## 工作流

### Jupiter 测试模板流程

```mermaid
flowchart TD
    A[测试标注 @LoggingLevelsTest] --> B[LoggingLevelsTestExtension]
    B --> C[LoggingLevelsExtension.provideInvocationContexts]
    C --> D[LoggingUtils.loadAll]
    C --> E[解析注解属性含元注解]
    C --> F[解析 logger 名称]
    C --> G[每个级别一个 LoggingLevelTemplateInvocationContext]
    G --> H[getAdditionalExtensions: LoggingLevelCallback]
    H --> I[beforeEach: 保存原级别, 设置目标级别]
    I --> J[执行测试]
    J --> K[afterEach: 恢复原级别]
```

### JUnit 4 规则流程

```mermaid
flowchart TD
    A[@ClassRule LoggingLevelsRule.levels] --> B[apply -> LoggingLevelsStatement]
    B --> C[evaluate: loadAll]
    C --> D[对每个 Logging]
    D --> E[保存原级别]
    E --> F[对每个级别: setLoggerLevel + next.evaluate]
    F --> G[finally: 恢复原级别]
```

## 模块依赖

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> TEST[microsphere-logging-test]
    MJC[microsphere-java-core optional] --> TEST
    JUNIT4[junit:junit optional] --> TEST
    JUPITER[junit-jupiter optional] --> TEST
    LOGBACK[microsphere-logback test] --> TEST
    JUPITER_ENGINE[junit-jupiter-engine optional] --> TEST
```
