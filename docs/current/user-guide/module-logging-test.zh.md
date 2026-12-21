# 模块 `microsphere-logging-test` — 用户指南

[English](./module-logging-test.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-logging-test.zh.md)

## 概述

`microsphere-logging-test` 提供 JUnit 扩展，可按日志级别重复执行测试。它同时支持 **JUnit 4**（通过 `TestRule`）和
**JUnit Jupiter 5**（通过 `@TestTemplate` / `@ClassTemplate` 注解）。每次迭代都会对通过 SPI 发现的所有 `Logging`
设置目标级别，结束后恢复原级别。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-test</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### JUnit 4

#### 类：`io.microsphere.logging.test.junit4.LoggingLevelsRule`

- `static LoggingLevelsRule levels(String... levels)` — 工厂方法，为给定级别创建规则。构造器为 `protected`。
- `Statement apply(Statement base, Description description)` — 用 `LoggingLevelsStatement` 包装测试。
- 典型用法：`@ClassRule public static final LoggingLevelsRule rule = LoggingLevelsRule.levels("TRACE", "DEBUG", "INFO");`

#### 类：`LoggingLevelsStatement`（继承 `Statement`）

- `void evaluate()` — 对每个 SPI `Logging`，记录测试类所在包 logger 的当前级别，依次设置各配置级别并重新执行被包装的
  statement，最后在 `finally` 块中恢复原级别。每执行一个级别会添加一个子 `Description`。

### JUnit Jupiter 5

#### 注解：`io.microsphere.logging.test.jupiter.LoggingLevelsTest`

- 元注解包含 `@TestTemplate` 和 `@ExtendWith(LoggingLevelsTestExtension.class)`。
- 属性：`Class<?>[] loggingClasses() default {}`（要配置的 logger），`String[] levels()`（必需）。
- 目标：`ANNOTATION_TYPE`、`METHOD`；`RUNTIME`、`@Inherited`、`@Documented`。

#### 注解：`io.microsphere.logging.test.jupiter.LoggingLevelsClass`

- 元注解包含 `@ClassTemplate` 和 `@ExtendWith(LoggingLevelsClassExtension.class)`。
- 属性：`Class<?>[] loggingClasses() default {}`，`String[] levels()`（必需）。
- 目标：`ANNOTATION_TYPE`、`TYPE`。

#### 类：`LoggingLevelsExtension<A extends Annotation>`（抽象）

源码：`.../jupiter/extension/logging/LoggingLevelsExtension.java`。同时实现 `ClassTemplateInvocationContextProvider`
和 `TestTemplateInvocationContextProvider`，始终报告支持（`supportsClassTemplate` / `supportsTestTemplate` 返回 `true`）。

- `provideTestTemplateInvocationContexts(ExtensionContext)` 与 `provideClassTemplateInvocationContexts(...)` 为每个声明的
  级别生成一个调用上下文。
- `provideInvocationContexts(...)` 调用 `LoggingUtils.loadAll()`，解析注解属性（包括元注解），解析 logger 名称，
  并为每个级别构造一个 `LoggingLevelTemplateInvocationContext`。
- `getLoggerNames(...)` 使用 `loggingClasses()` 的类名；为空时回退到测试类的包名。

支持类（均在 `.../jupiter/extension/logging/`）：

| 类 | 角色 |
|----|------|
| `LoggingLevelTemplateInvocationContext` | 实现两个调用上下文接口；显示名 `[<级别>]`；贡献一个 `LoggingLevelCallback`，类模板还贡献 `LoggingLevelParameterResolver` |
| `LoggingLevelCallback` | `BeforeEachCallback` + `AfterEachCallback`：保存每个 logger 的原级别，应用目标级别，之后恢复 |
| `LoggingLevelParameterResolver` | 向测试/类模板参数注入级别（`String`）或其索引（`int`） |
| `LoggingLevelsAttributes` | 简单持有 `loggingClasses` 和 `levels` |
| `LoggingLevelsTestExtension` / `LoggingLevelsClassExtension` | 绑定到各注解的具体扩展 |

## 代码示例

源自 `microsphere-logging-test/src/test/java/io/microsphere/logging/test/jupiter/LoggingLevelsTestTest.java`、
`.../junit4/LoggingLevelsRuleTest.java` 和 `.../DefaultLoggingLevelsClass.java`。

```java
// JUnit 5：每个级别运行一次测试，断言级别不是 INFO
import io.microsphere.logging.test.jupiter.LoggingLevelsTest;
import static io.microsphere.logging.LoggingUtils.loadAll;

@Test
@LoggingLevelsTest(loggingClasses = {MyService.class}, levels = {"WARN", "ERROR"})
void test() {
    for (Logging logging : loadAll()) {
        assertNotEquals("INFO", logging.getLoggerLevel(MyService.class.getName()));
    }
}

// JUnit 5：组合一个可复用的类级别注解
@Target(TYPE) @Retention(RUNTIME)
@LoggingLevelsClass(levels = {"TRACE", "INFO", "WARN"})
public @interface DefaultLoggingLevelsClass {}

// JUnit 4：通过 @ClassRule 迭代级别
@ClassRule
public static final LoggingLevelsRule loggingLevelsRule = levels("TRACE", "DEBUG", "INFO");
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | JUnit 4 + JUnit Jupiter 基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `junit:junit`、`junit-jupiter`、`junit-jupiter-engine` | BOM 管理 | optional（compile） |
| `microsphere-logback`、`slf4j-api`、`logback-classic`、`junit-vintage-engine`、`microsphere-java-test` | BOM 管理 | test |
