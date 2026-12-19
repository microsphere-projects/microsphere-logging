# 模块 `microsphere-log4j2` — 用户指南

[English](./module-log4j2.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-log4j2.zh.md)

## 概述

`microsphere-log4j2` 将 **Apache Log4j 2** 适配为 Microsphere Logging 契约。除了标准的 `Logging` 和
`LoggerFactory` 适配器外，本模块还增加了面向测试的基础设施：一个缓冲 `LogEvent` 的内存 `Appender`、一个事件时间戳
比较器、一个委托 layout，以及一个"智能"文件 appender layout（复用目标文件 appender 的 layout）。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-log4j2</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 类：`io.microsphere.logging.log4j2.Log4j2Logging`

源码：`.../log4j2/Log4j2Logging.java`。

| 成员 | 值 / 行为 |
|------|-----------|
| `PRIORITY` | `NORMAL_PRIORITY - 5` |
| `ALL_LEVELS` | `OFF, FATAL, ERROR, WARN, INFO, DEBUG, TRACE, ALL`（来自 `org.apache.logging.log4j.Level`） |
| `getRootLoggerName()` | `LogManager.ROOT_LOGGER_NAME`（`"ROOT"`） |
| `getName()` | `"Log4j2"` |

`getLoggerNames()` 将 `Log4j2Utils.getLoggers()` 映射为名称；级别操作委托给 `Log4j2Utils`。

### 类：`io.microsphere.logging.log4j2.Log4j2LoggerFactory`

- `LOG4J2_LOGGER_CLASS_NAME` = `"org.apache.logging.log4j.Logger"`
- `createLogger(String name)` — 返回 `Log4j2Logger`
- `getPriority()` — 返回 `Log4j2Logging.PRIORITY`

### 类：`Log4j2Logger`（包级私有）

基于 `org.apache.logging.log4j.Logger` 的适配器，继承 `AbstractLogger`，实现 `DelegatingWrapper`。转发所有
`isXxxEnabled()` 和 `trace/debug/info/warn/error(String[, Throwable])` 方法；`getDelegate()` 返回底层 Log4j2 logger。

### 类：`io.microsphere.logging.log4j2.util.Log4j2Utils`

源码：`.../log4j2/util/Log4j2Utils.java`。主要方法：

| 方法 | 描述 |
|------|------|
| `Configuration getConfiguration()` | 当前 `LoggerContext` 配置 |
| `LoggerContext getLoggerContext()` | `(LoggerContext) LogManager.getContext(false)` |
| `Logger getLogger(String)` / `getLogger(Class<?>)` | 解析 core `Logger` |
| `Level getLevel(String)` / `getLevel(Logger)` | 解析级别（`logger.getLevel()`） |
| `void setLoggerLevel(String, String)` / `(Logger, String)` / `(Logger, Level)` | 设置级别；字符串为 `null` 时 → `Level.toLevel(null)` |
| `String getLevelString(String)` / `(Level)` | 级别字符串 |
| `Collection<Logger> getLoggers()` | 上下文中所有 logger |
| `<T extends Appender> T findAppender(String name)` | 按名称查找 appender |
| `void doInLogger(Consumer<Logger>)` | 对每个 logger 应用 consumer |
| `void addAppender(Appender, Iterable<Logger>)` / `addAppenderForAllLoggers(Appender)` | 启动 + 注册 appender，附加到 logger config，`updateLoggers()`（mutex 同步） |
| `void removeAppender(Appender, Iterable<Logger>)` / `removeAppenderForAllLoggers(Appender)` | 停止 + 移除 appender 并从 logger config 分离 |

### 类：`io.microsphere.logging.log4j2.appender.InMemoryAppender`

源码：`.../log4j2/appender/InMemoryAppender.java`。一个 `AbstractLifeCycle` + `Appender`，将 `LogEvent` 存入按
`LogEventComparator` 排序的 `ConcurrentSkipListSet`，达到容量时淘汰最旧的事件。

| 常量 | 值 |
|------|-----|
| `NAME` | `"InMemory"` |
| `PROPERTY_NAME_PREFIX` | `"microsphere.logging.log4j2.appender.in-memory."` |
| `LOG_EVENTS_MAX_CAPACITY_PROPERTY_NAME` | `"microsphere.logging.log4j2.appender.in-memory.max-capacity"` |
| `DEFAULT_LOG_EVENTS_MAX_CAPACITY` | `"99999"` |

方法：`getMaxCapacity()` / `setMaxCapacity(int)`、`append(LogEvent)`（达到容量时 `pollFirst()`）、`getName()`
（`"InMemory"`）、`getLayout()`（`null`）、`getLevel()` 相关、`start()`、`stop()`（清空缓冲事件）、`transfer(Appender)`
（把所有事件转移给另一个 appender）、`findInMemoryAppender()`（按名称 `InMemory` 查找已注册的 appender）。

### 类：`io.microsphere.logging.log4j2.LogEventComparator`

基于时间戳比较两个 `LogEvent` 的 `Comparator` 单例 `INSTANCE`：先比较 `getInstant().getEpochMillisecond()`，
相同时比较 `getInstant().getNanoOfMillisecond()`。

### 类：`io.microsphere.logging.log4j2.constants.PropertyConstants`

- `MICROSPHERE_LOG4J2_PROPERTY_NAME_PREFIX` = `"microsphere.logging.log4j2."`
- `MICROSPHERE_LOG4J2_APPENDER_PROPERTY_NAME_PREFIX` = `"microsphere.logging.log4j2.appender."`

### 布局类

- `DelegatingLayout<T>` — 包装 `Layout<T>` 委托（带委托的构造器或无参 + `setDelegate`）；转发 `getHeader`、
  `getFooter`、`toByteArray`、`toSerializable`、`getContentType`、`getContentFormat`、`encode`；暴露 `getDelegate()` /
  `setDelegate()`。
- `SmartFileAppenderLayout<T>` — 构造时传入 `LoggerContext`，为每个 logger 选择委托 layout：取自该 logger 的
  `RollingFileAppender`（优先）或 `FileAppender`，排除 `InMemory` appender，向上递归父 logger，找不到时用默认
  pattern `"%m"`。`getDelegate(LogEvent)` 按事件的 logger 名称选择。

## 代码示例

源自 `microsphere-log4j2` 的测试用例（`Log4j2LoggingTest.java`、`Log4j2UtilsTest.java`、
`InMemoryAppenderTest.java`、`LogEventComparatorTest.java`）以及内嵌的 Javadoc 示例。

```java
import io.microsphere.logging.log4j2.Log4j2Logging;
import io.microsphere.logging.log4j2.appender.InMemoryAppender;
import io.microsphere.logging.log4j2.util.Log4j2Utils;

Log4j2Logging logging = new Log4j2Logging();
logging.getRootLoggerName();                       // "ROOT"
logging.getName();                                 // "Log4j2"
logging.setLoggerLevel("io.microsphere", "DEBUG");

// 把内存 appender 附加到所有 logger，然后按名称查找
InMemoryAppender appender = new InMemoryAppender();
appender.setMaxCapacity(1000);
Log4j2Utils.addAppenderForAllLoggers(appender);
InMemoryAppender registered = InMemoryAppender.findInMemoryAppender();
Log4j2Utils.removeAppenderForAllLoggers(appender);
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | Log4j 2 基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-commons` | `${revision}` | compile |
| `microsphere-java-annotations`、`microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `log4j-api`、`log4j-core` | BOM 管理 | optional |
| `junit-jupiter`、`junit-jupiter-engine` | BOM 管理 | test |

### SPI 注册

- `META-INF/services/io.microsphere.logging.Logging` → `io.microsphere.logging.log4j2.Log4j2Logging`
- `META-INF/services/io.microsphere.logging.LoggerFactory` → `io.microsphere.logging.log4j2.Log4j2LoggerFactory`
