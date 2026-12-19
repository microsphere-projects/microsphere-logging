# 模块 `microsphere-logback` — 用户指南

[English](./module-logback.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-logback.zh.md)

## 概述

`microsphere-logback` 将 **Logback**（通过其 SLF4J `LoggerContext`）适配为 Microsphere Logging 契约。它提供
`LogbackLogging` 实现（优先级为基线值 `NORMAL_PRIORITY`）和用于 logger 与级别操作的 `LogbackUtils` 工具类。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logback</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 类：`io.microsphere.logging.logback.LogbackLogging`

源码：`.../logback/LogbackLogging.java`。

| 成员 | 值 / 行为 |
|------|-----------|
| `PRIORITY` | `NORMAL_PRIORITY` |
| `ALL_LEVELS` | `OFF, ERROR, WARN, INFO, DEBUG, TRACE, ALL`（来自 `ch.qos.logback.classic.Level`） |
| `getRootLoggerName()` | `org.slf4j.Logger.ROOT_LOGGER_NAME`（`"ROOT"`） |
| `getName()` | `"Logback"` |
| `getLoggerNames()` | 流式映射 `LoggerContext.getLoggerList()` 的名称 |
| `getLoggerLevel(String)` / `setLoggerLevel(String, String)` | 委托给 `LogbackUtils` |

### 类：`io.microsphere.logging.logback.util.LogbackUtils`

源码：`.../logback/util/LogbackUtils.java`。

| 方法 | 描述 | 说明 |
|------|------|------|
| `LoggerContext getLoggerContext()` | 缓存的 `(LoggerContext) LoggerFactory.getILoggerFactory()` | 非空 |
| `Logger getLogger(String name)` / `getLogger(Class<?>)` | 解析 `ch.qos.logback.classic.Logger` | 可空 |
| `Level getLevel(String name)` / `getLevel(Logger)` | 获取级别；`getLevel()` 为 `null` 时回退到 `getEffectiveLevel()` | 可空 |
| `void setLoggerLevel(String, String)` | 按 logger 名称设置级别 | — |
| `void setLoggerLevel(Logger, String)` / `setLoggerLevel(Logger, Level)` | 在 logger 上设置级别；字符串为 `null` 时 → `Level.toLevel(null)` | logger 为 null 时无操作 |
| `String getLevelString(String)` / `getLevelString(Level)` | 级别字符串 | 可空 |

> 与 Log4j2 的 `getLevel()` 不同，Logback 的解析器显式回退到 `getEffectiveLevel()`，因此未显式设置级别的 logger
> 仍能报告其继承的有效级别。

## 代码示例

源自 `microsphere-logback/src/test/java/io/microsphere/logging/logback/LogbackLoggingTest.java` 和
`.../util/LogbackUtilsTest.java` 以及内嵌的 Javadoc 示例。

```java
import io.microsphere.logging.logback.LogbackLogging;
import io.microsphere.logging.logback.util.LogbackUtils;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;

LogbackLogging logging = new LogbackLogging();
logging.getRootLoggerName();                       // "ROOT"
logging.getName();                                 // "Logback"
logging.setLoggerLevel("io.microsphere", "DEBUG");

Logger logger = LogbackUtils.getLogger("io.microsphere");
LogbackUtils.setLoggerLevel(logger, "INFO");
Level level = LogbackUtils.getLevel("io.microsphere"); // 显式或有效级别

ch.qos.logback.classic.LoggerContext context = LogbackUtils.getLoggerContext();
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | Logback / SLF4J 基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-annotations`、`microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `slf4j-api`、`logback-classic` | BOM 管理 | optional |
| `junit-jupiter`、`junit-jupiter-engine` | BOM 管理 | test |
| `microsphere-java-test` | BOM 管理 | test |

### SPI 注册

`META-INF/services/io.microsphere.logging.Logging` 内容为：

```
io.microsphere.logging.logback.LogbackLogging
```
