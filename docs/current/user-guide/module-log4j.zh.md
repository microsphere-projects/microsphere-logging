# 模块 `microsphere-log4j` — 用户指南

[English](./module-log4j.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-log4j.zh.md)

## 概述

`microsphere-log4j` 将 **Log4j 1.x**（`org.apache.log4j`）适配为 Microsphere Logging 契约。它提供 `Logging` 实现、
通过 `LoggerFactory` SPI 创建包装 logger 的工厂类，以及用于仓库和级别操作的工具类。注意 `Log4jLogger` 和
`Log4jLoggerFactory` 通过 `LoggerFactory` SPI 发现，而 `Log4jLogging` 通过 `Logging` SPI 发现。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-log4j</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 类：`io.microsphere.logging.log4j.Log4jLogging`

源码：`.../log4j/Log4jLogging.java`。

| 成员 | 值 / 行为 |
|------|-----------|
| `PRIORITY` | `NORMAL_PRIORITY - 3` |
| `ALL_LEVELS` | `OFF, FATAL, ERROR, WARN, INFO, DEBUG, TRACE, ALL`（来自 `org.apache.log4j.Level`） |
| `getRootLoggerName()` | `"root"`（来自 `Log4jUtils.ROOT_LOGGER_NAME`） |
| `getName()` | `"Log4j"` |

方法 `getLoggerNames()`、`getLoggerLevel(String)`、`setLoggerLevel(String, String)` 委托给 `Log4jUtils` 和 Log4j
`LoggerRepository`。继承的默认 `getParentLoggerName(String)` 使用点号表示法。

### 类：`io.microsphere.logging.log4j.util.Log4jUtils`

源码：`.../log4j/util/Log4jUtils.java`。

| 方法 | 描述 | 说明 |
|------|------|------|
| `LoggerRepository getLoggerRepository()` | 返回共享的 `LogManager.getLoggerRepository()` | 非空 |
| `String getRootLoggerName`（`ROOT_LOGGER_NAME`） | 根 logger 名称 `"root"` | 常量 |
| `Logger getLogger(String name)` | 按名称获取 logger | 断言 name 非空；可能为 null |
| `Logger getLogger(Class<?>)` | 按类名获取 logger | 断言 class 非空 |
| `Level getLevel(String name)` / `getLevel(Logger)` | 获取有效级别 | 可空 |
| `void setLoggerLevel(String, String)` | 按名称设置级别 | `null` → `Level.toLevel(null)`（DEBUG） |
| `void setLoggerLevel(Logger, String)` / `setLoggerLevel(Logger, Level)` | 在 logger 上设置级别 | logger 为 null 时无操作 |
| `String getLevelString(String)` / `getLevelString(Level)` | 级别字符串 | 可空 |

### 类：`io.microsphere.logging.log4j.Log4jLoggerFactory`

- `LOG4J_LOGGER_CLASS_NAME` = `"org.apache.log4j.Logger"`
- `getDelegateLoggerClassName()` — 返回上述类名（protected，供基类 `LoggerFactory` 使用）
- `createLogger(String name)` — 返回包装 `org.apache.log4j.Logger` 的 `Log4jLogger`
- `getPriority()` — 返回 `Log4jLogging.PRIORITY`

### 类：`Log4jLogger`（包级私有）

基于 `org.apache.log4j.Logger` 的适配器，继承 `AbstractLogger` 并实现 `DelegatingWrapper`。它转发
`isTraceEnabled/isDebugEnabled/isInfoEnabled/isWarnEnabled/isErrorEnabled` 及对应的
`trace/debug/info/warn/error(String)` 和 `(String, Throwable)` 方法；`isWarnEnabled()`/`isErrorEnabled()` 使用
`isEnabledFor(WARN/ERROR)`。`getDelegate()` 返回底层的 `org.apache.log4j.Logger`。

## 代码示例

源自 `microsphere-log4j/src/test/java/io/microsphere/logging/log4j/util/Log4jUtilsTest.java`、
`Log4jLoggerFactoryTest.java`、`Log4jLoggerTest.java`、`Log4JLoggingTest.java` 以及内嵌的 Javadoc 示例。

```java
import io.microsphere.logging.log4j.Log4jLogging;
import io.microsphere.logging.log4j.Log4jLoggerFactory;
import io.microsphere.logging.log4j.util.Log4jUtils;
import io.microsphere.logging.Logger;

Log4jLogging logging = new Log4jLogging();
logging.getRootLoggerName();                 // "root"
logging.getName();                           // "Log4j"
logging.setLoggerLevel("io.microsphere", "DEBUG");

// 工具操作
org.apache.log4j.Logger logger = Log4jUtils.getLogger("io.microsphere");
Log4jUtils.setLoggerLevel(logger, "INFO");
org.apache.log4j.Level level = Log4jUtils.getLevel("io.microsphere");

// 工厂创建包装 logger（也可通过 LoggerFactory SPI 发现）
Logger wrapped = new Log4jLoggerFactory().createLogger("io.microsphere");
wrapped.info("application started");
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | Log4j 1.x 基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `log4j:log4j`（1.x） | BOM 管理 | optional |
| `junit-jupiter`、`junit-jupiter-engine` | BOM 管理 | test |

### SPI 注册

- `META-INF/services/io.microsphere.logging.Logging` → `io.microsphere.logging.log4j.Log4jLogging`
- `META-INF/services/io.microsphere.logging.LoggerFactory` → `io.microsphere.logging.log4j.Log4jLoggerFactory`
