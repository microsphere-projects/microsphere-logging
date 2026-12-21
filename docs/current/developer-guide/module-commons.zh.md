# 模块 `microsphere-logging-commons` — 开发者指南

[English](./module-commons.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-commons.zh.md)

## 架构设计

`microsphere-logging-commons` 是整个项目的依赖根。其分层如下：

| 层 | 类 | 职责 |
|----|----|------|
| 契约 | `Logging`、`LoggingLevelsResolver` | 定义与后端无关的管理操作和级别解析 |
| 策略 | `DefaultLoggingLevelsResolver` | 从框架的 `Level` 类反射提取级别常量 |
| 引导 | `LoggingUtils` | 通过 SPI 发现 `Logging` 实现，按优先级排序 |
| 常量 | `constants.PropertyConstants` | 命名空间化系统属性（`microsphere.logging.`） |
| JMX 桥 | `jmx.LoggingMXBeanAdapter`、`jmx.LoggingMXBeanRegistrar` | 把发现的 `Logging` 实例暴露为标准 MXBean |

本模块依赖 `microsphere-java-core`（optional），使用其中的 `Prioritized`、`DelegatingWrapper`、`ServiceLoaderUtils`、
`ClassLoaderUtils` 和注解。所有后端库都声明为 `optional`，因此消费者只需引入实际使用的依赖。

## 源码分析

### `Logging` 接口（`Logging.java:39-137`）

- 继承 `io.microsphere.lang.Prioritized`，因此实现类暴露 `getPriority()` —— `LoggingUtils` 用它来排序发现结果。
- `getParentLoggerName(String)`（`:118-128`）是唯一的默认方法：根 logger 返回 `null`，否则返回最后一个 `.` 之前的
  子串，没有点号时返回根名称。
- 可空性通过 `microsphere-java-annotations` 的 `@Nonnull` / `@Nullable` 表达。

### `LoggingUtils`（`LoggingUtils.java:37-86`）

- `loadAll()` 委托给 `loadAll(getClassLoader(LoggingUtils.class))`（`:45-47`）。
- `loadAll(ClassLoader)` 调用 `ServiceLoaderUtils.loadServicesList(Logging.class, classLoader, true)`（`:58`）。
- `load()` 和 `load(ClassLoader)` 调用 `loadFirstService(...)`（`:69`、`:81`）获取优先级最高的服务。
- 工具类构造器为私有（`:84`）。

### `DefaultLoggingLevelsResolver`（`DefaultLoggingLevelsResolver.java:35-63`）

`resolve(Class<?>)`（`:55-62`）流式处理 `levelClass.getFields()`，保留 `static`、`final` 且类型等于 `levelClass` 的字段，
映射为字段名后包装为 `unmodifiableSet`。这正是各后端 `ALL_LEVELS` 与其 `Level` 类 public static final 常量完全一致的原因。

### `LoggingMXBeanAdapter`（`jmx/LoggingMXBeanAdapter.java:34-185`）

- 实现 `LoggingMXBean` 和 `DelegatingWrapper`，持有单个 `Logging logging` 字段（`:36`）。
- 每个 MXBean 方法都是对委托对象的直接转发（`:64-113`）。
- `equals`（`:157-168`）将委托对象与另一个适配器的委托或原始 `Logging` 比较；`hashCode`/`toString` 同样委托。
  `getDelegate()` 返回 `Logging`（`:126-128`）。

### `LoggingMXBeanRegistrar`（`jmx/LoggingMXBeanRegistrar.java:52-142`）

- `JMX_DOMAIN = "io.microsphere.logging"`（`:56`）。
- `registerAll(ClassLoader)`（`:77-87`）遍历 `loadAll(classLoader)`，对每个 `Logging` 调用 `register(logging)`，收集非空
  `ObjectInstance`。
- `register(Logging)`（`:96-114`）：构建适配器，计算形如 `io.microsphere.logging:type=<name>` 的 `ObjectName`
  （`:136-138`）；若已注册则返回已有实例并记录警告，否则注册；所有 `Exception` 都被捕获记录（返回 `null`）。
- `getRegisteredLoggingObjectInstances()`（`:122-130`）用通配符类型 `*` 执行 `queryMBeans`。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 策略 | `Logging`、`LoggingLevelsResolver` | 各后端可互换的管理与级别解析策略 |
| 适配器 | `LoggingMXBeanAdapter` | 将 `Logging` 适配为 JDK `LoggingMXBean` 接口 |
| 门面 | `LoggingUtils`、`LoggingMXBeanRegistrar` | 用静态方法封装 SPI 加载和 JMX 注册 |
| 单例 | `DefaultLoggingLevelsResolver.INSTANCE`（`:37`） | 共享的唯一解析器 |
| 空对象 / 委托 | `DelegatingWrapper` 实现 | 把操作转发给被包装的委托对象 |
| 模板策略 | `getParentLoggerName` 默认方法 | 提供可复用行为，同时允许覆盖 |

## 工作流

### SPI 加载 + JMX 注册流程

```mermaid
flowchart TD
    A[调用方: LoggingUtils.load / loadAll] --> B[getClassLoader]
    B --> C[ServiceLoaderUtils.loadServicesList]
    C --> D[读取 META-INF/services/io.microsphere.logging.Logging]
    D --> E[实例化 Logging 实现]
    E --> F[按 Prioritized.getPriority 排序]
    F --> G[load: 取第一个 / loadAll: 列表]

    G --> H[LoggingMXBeanRegistrar.registerAll]
    H --> I[对每个 Logging]
    I --> J[创建 LoggingMXBeanAdapter]
    J --> K{ObjectName 是否已注册?}
    K -->|是| L[getObjectInstance + 警告]
    K -->|否| M[在平台 MBeanServer 上 registerMBean]
    M --> N[收集 ObjectInstance]
    L --> N
    N --> O[返回不可变列表]
```

### 级别解析流程

```mermaid
flowchart TD
    A[resolve Level.class] --> B[levelClass.getFields]
    B --> C{static && final && type == levelClass?}
    C -->|是| D[收集字段名]
    C -->|否| E[跳过]
    D --> F[级别的不可变集合]
    E --> B
    F --> G[后端 ALL_LEVELS]
```

## 模块依赖

```mermaid
flowchart LR
    subgraph external[外部（optional）]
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
