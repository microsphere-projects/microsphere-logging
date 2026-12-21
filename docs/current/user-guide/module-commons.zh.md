# 模块 `microsphere-logging-commons` — 用户指南

[English](./module-commons.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-commons.zh.md)

## 概述

`microsphere-logging-commons` 是 Microsphere Logging 的框架无关核心。它定义了 `Logging` 管理契约、SPI 加载工具
（`LoggingUtils`）、日志级别解析策略、属性名常量以及 JMX 桥接（`LoggingMXBeanAdapter` / `LoggingMXBeanRegistrar`）。
所有后端模块（JUL、Log4j、Log4j2、Logback）都依赖它并实现此处声明的 `Logging` 接口。

Artifact 坐标：

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-commons</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 接口：`Logging`

日志框架的管理接口，与 `java.util.logging.LoggingMXBean` 基本兼容。源码：
`microsphere-logging-commons/src/main/java/io/microsphere/logging/Logging.java`。

#### 方法：`String getRootLoggerName()`

- 描述：返回根 logger 的名称（非空）。各后端取值不同：JUL 为 `""`，Log4j 为 `"root"`，Log4j2 / Logback 为 `"ROOT"`。
- 参数：无
- 返回：`String` — 根 logger 名称
- 抛出：无

#### 方法：`List<String> getLoggerNames()`

- 描述：返回所有当前已注册 logger 的名称。
- 参数：无
- 返回：`List<String>` — 非空的 logger 名称列表
- 抛出：无

#### 方法：`Set<String> getSupportedLoggingLevels()`

- 描述：返回后端支持的日志级别名称集合（如 `TRACE`、`DEBUG`、`INFO`、`WARN`、`ERROR`）。
- 参数：无
- 返回：`Set<String>` — 非空的级别名称集合
- 抛出：无

#### 方法：`String getLoggerLevel(String loggerName)`

- 描述：获取某个 logger 关联的级别名称。logger 不存在时返回 `null`；级别继承自祖先时返回空字符串。
- 参数：`loggerName` — 要查询的 logger 名称
- 返回：`String`（可空）— 级别名称、空字符串或 `null`
- 抛出：无

#### 方法：`void setLoggerLevel(String loggerName, String levelName)`

- 描述：将 logger 设置为新级别。传入 `null` 时恢复为从最近的具体级别祖先继承。
- 参数：`loggerName` — logger 名称（必须非空）；`levelName` — 级别名称，或 `null` 表示继承
- 返回：`void`
- 抛出：`IllegalArgumentException` — logger 不存在或 `levelName` 无效时

#### 方法：`String getParentLoggerName(String loggerName)`（默认方法）

- 描述：使用点号表示法计算最近的父级名称。根 logger 返回 `null`；名称不含点号时返回根 logger 名称。
- 参数：`loggerName` — logger 名称
- 返回：`String`（可空）
- 抛出：无

#### 方法：`String getName()`

- 描述：返回可读的框架名称，如 `"Java Logging"`、`"Log4j"`、`"Log4j2"`、`"Logback"`。
- 参数：无
- 返回：`String` — 非空的框架名称
- 抛出：无

> `Logging` 同时继承 `io.microsphere.lang.Prioritized`，因此实现类会暴露 `int getPriority()`，供 SPI 加载排序使用。

### 类：`LoggingUtils`

通过 Java `ServiceLoader` 加载 `Logging` 实现的静态工具。源码：`.../logging/LoggingUtils.java`。

| 方法 | 描述 | 返回 | 抛出 |
|------|------|------|------|
| `List<Logging> loadAll()` | 按优先级加载所有 `Logging` 实现，使用调用方类加载器 | 非空 `List<Logging>` | `IllegalArgumentException`（`META-INF/services` 中未声明时） |
| `List<Logging> loadAll(ClassLoader classLoader)` | 同上，使用指定类加载器 | 非空 `List<Logging>` | `IllegalArgumentException` |
| `Logging load()` | 加载优先级最高的单个 `Logging` | 非空 `Logging` | `IllegalArgumentException` |
| `Logging load(ClassLoader classLoader)` | 同上，使用指定类加载器 | 非空 `Logging` | `IllegalArgumentException` |

### 接口：`LoggingLevelsResolver` 与 `DefaultLoggingLevelsResolver`

- `Set<String> resolve(Class<?> levelClass)` — 通过反射框架 `Level` 类中该类型的 public static final 字段，解析出所有支持的级别名称。
- `DefaultLoggingLevelsResolver.INSTANCE` 是共享单例；所有后端都用它构建各自的 `ALL_LEVELS` 集合。

### 接口：`constants.PropertyConstants`

- `String MICROSPHERE_LOGGING_PROPERTY_NAME_PREFIX` — 系统属性前缀 `"microsphere.logging."`（由 microsphere-java core 的前缀拼接而来）。

### 类：`jmx.LoggingMXBeanAdapter`

将任意 `Logging` 实例适配为标准 `java.util.logging.LoggingMXBean`（同时实现 `DelegatingWrapper`）。构造器
`LoggingMXBeanAdapter(Logging logging)` 要求委托对象非空。它转发 `getLoggerNames()`、`getLoggerLevel(String)`、
`setLoggerLevel(String, String)`、`getParentLoggerName(String)`，并基于委托对象实现 `equals` / `hashCode` /
`toString` / `getDelegate()`。

### 类：`jmx.LoggingMXBeanRegistrar`

静态工具类，把每个通过 SPI 加载的 `Logging` 注册为平台 MBean server 上的 MXBean。

| 方法 | 描述 | 返回 |
|------|------|------|
| `List<ObjectInstance> registerAll()` | 使用默认类加载器注册所有 `Logging` 实例 | 非空列表 |
| `List<ObjectInstance> registerAll(ClassLoader cl)` | 使用指定类加载器注册所有实例 | 非空列表 |
| `ObjectInstance register(Logging logging)` | 注册单个；失败返回 `null`，已注册则复用 | 可空 |
| `Set<ObjectInstance> getRegisteredLoggingObjectInstances()` | 查询 JMX 域下所有已注册的 bean | 非空集合 |

Object Name 使用域 `io.microsphere.logging`，`type=<logging.getName()>`，例如 `io.microsphere.logging:type=Logback`。
注册失败仅记录警告日志，不会抛出异常。

## 代码示例

以下示例改编自 `microsphere-logging-commons/src/test/java/io/microsphere/logging/LoggingUtilsTest.java`
以及 `jmx/LoggingMXBeanAdapter.java` 中的 Javadoc 示例。

```java
import io.microsphere.logging.Logging;
import java.util.List;
import static io.microsphere.logging.LoggingUtils.load;
import static io.microsphere.logging.LoggingUtils.loadAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// 来自 LoggingUtilsTest：loadAll 返回所有 SPI 贡献（测试夹具中为 2 个）
List<Logging> loggings = loadAll();
assertEquals(2, loggings.size());
assertEquals(loadAll(), loggings);

// 来自 LoggingUtilsTest：load 返回优先级最高的实现
Logging logging = load();
assertInstanceOf(TestingLogging.class, logging);

// 来自 LoggingMXBeanAdapter Javadoc：把 Logging 适配为标准 MXBean
LoggingMXBeanAdapter adapter = new LoggingMXBeanAdapter(LoggingUtils.load());
String level = adapter.getLoggerLevel("io.microsphere");
adapter.setLoggerLevel("io.microsphere", "DEBUG");
String parent = adapter.getParentLoggerName("io.microsphere.logging"); // "io.microsphere"

// 把所有发现的 Logging 注册为 MXBean
List<ObjectInstance> beans = LoggingMXBeanRegistrar.registerAll();
```

> 注意：`load()` 返回的具体数量与类取决于类路径上的后端模块和 SPI 文件。上述值反映本模块自身的测试夹具
> （`TestingLogging` / `ThrowableLogging`，声明在 `src/test/resources/META-INF/services/io.microsphere.logging.Logging`）。

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` 分支 HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（标签日期 2026-12-05）
- 起始版本：`1.0.0`（依据类 Javadoc 的 `@since` 标记）
- 变更摘要（来自 `release-notes.md`）：0.3.x 系列将构建与 `microsphere-java` 0.3.x 对齐，新增 JMX `LoggingMXBean`
  适配器/注册器并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | 继承自 `microsphere-build` 的编译基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-java-core` | `0.3.22`（BOM 管理） | optional |
| `commons-logging`、`slf4j-api`、`log4j`、`log4j-api`、`log4j-core`、`logback-classic` | BOM 管理 | optional |
| `junit-jupiter` | BOM 管理 | test |
| 构建父工程 `microsphere-build` | `1.0.3` | build |
