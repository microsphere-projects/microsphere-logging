# 模块 `microsphere-java-logging` — 用户指南

[English](./module-java-logging.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-java-logging.zh.md)

## 概述

`microsphere-java-logging` 将 JDK 内置的 `java.util.logging`（JUL）框架适配为 `Logging` 契约。它提供 `JavaLogging`
实现并注册以供 SPI 发现。在内置的后端中它优先级最高，因此当存在多个后端时 `LoggingUtils.load()` 会选择它。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-java-logging</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 类：`io.microsphere.logging.jdk.JavaLogging`

源码：`microsphere-java-logging/src/main/java/io/microsphere/logging/jdk/JavaLogging.java`。

常量：

| 常量 | 值 | 含义 |
|------|-----|------|
| `ROOT_LOGGER_NAME` | `""` | JUL 根 logger 名称（空字符串） |
| `PRIORITY` | `NORMAL_PRIORITY + 10` | SPI 选择优先级（内置后端中最高） |
| `ALL_LEVELS` | 由 `java.util.logging.Level` 解析 | `OFF, SEVERE, WARNING, INFO, CONFIG, FINE, FINER, FINEST, ALL` |

#### 方法：`String getRootLoggerName()`

- 描述：返回 `""`（JUL 根 logger 名称）。
- 返回：`String` — 空字符串

#### 方法：`List<String> getLoggerNames()`

- 描述：委托给 `LogManager.getLoggingMXBean().getLoggerNames()`。
- 返回：非空 `List<String>`

#### 方法：`Set<String> getSupportedLoggingLevels()`

- 描述：返回 `ALL_LEVELS`，由 `java.util.logging.Level` 的 static final 字段解析得到。
- 返回：非空 `Set<String>`

#### 方法：`String getLoggerLevel(String loggerName)`

- 描述：委托给 JUL `LoggingMXBean`。
- 参数：`loggerName` — logger 名称
- 返回：级别名称；继承时为空字符串；logger 不存在时为 `null`

#### 方法：`void setLoggerLevel(String loggerName, String levelName)`

- 描述：委托给 JUL `LoggingMXBean`（`null` 恢复继承）。
- 参数：`loggerName`、`levelName`
- 抛出：`IllegalArgumentException` — logger 或级别无效时

#### 方法：`String getParentLoggerName(String loggerName)`

- 描述：委托给 JUL `LoggingMXBean`。
- 返回：父 logger 名称（可空）

#### 方法：`String getName()`

- 描述：返回 `"Java Logging"`。
- 返回：`String`

#### 方法：`int getPriority()`

- 描述：返回 `PRIORITY`（`NORMAL_PRIORITY + 10`）。
- 返回：`int`

## 代码示例

改编自 `microsphere-java-logging/src/test/java/io/microsphere/logging/jdk/JavaLoggingTest.java` 以及
`JavaLogging.java` 中嵌入的 Javadoc 用法示例。

```java
import io.microsphere.logging.jdk.JavaLogging;
import static io.microsphere.logging.LoggingUtils.load;

JavaLogging logging = new JavaLogging();
String root = logging.getRootLoggerName();          // ""（JUL 根）
String name = logging.getName();                    // "Java Logging"
int priority = logging.getPriority();               // JavaLogging.PRIORITY
java.util.Set<String> levels = logging.getSupportedLoggingLevels();

logging.setLoggerLevel("io.microsphere", "FINE");   // 运行时修改级别
String level = logging.getLoggerLevel("io.microsphere");
String parent = logging.getParentLoggerName("io.microsphere.logging"); // "io.microsphere"

// 或者让 SPI 挑选优先级最高的后端
io.microsphere.logging.Logging active = load();     // 当它是唯一/首个后端时为 JavaLogging
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | 仅使用 JDK 核心 `java.util.logging` |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-commons` | `${revision}` = `0.3.3-SNAPSHOT` | compile |
| `microsphere-java-annotations`、`microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `junit-jupiter`、`junit-jupiter-engine` | BOM 管理 | test |

### SPI 注册

`src/main/resources/META-INF/services/io.microsphere.logging.Logging` 内容为：

```
io.microsphere.logging.jdk.JavaLogging
```
