# 模块 `microsphere-java-logging` — 开发者指南

[中文版对应](./module-java-logging.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-java-logging.zh.md)

## 架构设计

本模块是最薄的后端适配器：只有一个类 `JavaLogging`，通过委托给 JDK 自带的
`java.util.logging.LogManager.getLoggingMXBean()` 来实现 `Logging` 契约。这里没有 logger 工厂适配器，因为 JDK 后端
不包装 `Logger` 实例 —— 管理操作直接走平台 MXBean。

## 源码分析

### `JavaLogging`（`JavaLogging.java:37-173`）

- 常量（`:42-56`）：`ROOT_LOGGER_NAME = ""`、`PRIORITY = NORMAL_PRIORITY + 10`、
  `ALL_LEVELS = INSTANCE.resolve(Level.class)`，以及静态的 `loggingMXBean = LogManager.getLoggingMXBean()`（`:56`）。
- 由于 `PRIORITY` 是内置后端中最高的（`+10`），当存在多个后端时 `LoggingUtils.load()` 会选择 JUL。
- `getRootLoggerName()` 返回空字符串（`:68-71`），符合 JUL 约定。
- `getLoggerNames()` / `getLoggerLevel(String)` / `setLoggerLevel(String, String)` / `getParentLoggerName(String)`
  全部转发给 `loggingMXBean`（`:82-143`）。
- `getSupportedLoggingLevels()` 返回预计算的 `ALL_LEVELS`（`:97-100`）。
- `getName()` 返回 `"Java Logging"`（`:154-157`）；`getPriority()` 返回 `PRIORITY`（`:169-172`）。

静态的 `loggingMXBean` 在类加载时初始化一次，因此所有 `JavaLogging` 实例共享同一个 JDK MXBean。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 适配器 | `JavaLogging` | 把 JDK `LoggingMXBean` 适配为项目的 `Logging` |
| 门面 | 静态 `loggingMXBean` | 访问 JUL 管理的单一共享入口 |
| 策略 | `implements Logging` | 众多后端中一种可选择的策略 |
| 渴望式单例状态 | `static final loggingMXBean` | 共享一个平台 MXBean |

## 工作流

### 管理调用流程

```mermaid
flowchart TD
    A[客户端调用 LoggingUtils.load] --> B[ServiceLoader 找到 JavaLogging]
    B --> C{PRIORITY 最高?}
    C -->|是| D[返回 JavaLogging 实例]
    D --> E[调用方执行 setLoggerLevel name, level]
    E --> F[JavaLogging.setLoggerLevel]
    F --> G[loggingMXBean.setLoggerLevel]
    G --> H[JUL LogManager 更新 logger]
    I[getLoggerNames / getLoggerLevel / getParentLoggerName] --> G
```

### JUL 后端的 SPI 发现

```mermaid
flowchart TD
    A[类路径扫描 META-INF/services/io.microsphere.logging.Logging] --> B[文件内容: io.microsphere.logging.jdk.JavaLogging]
    B --> C[反射实例化]
    C --> D[以优先级 NORMAL+10 注册为 Logging 策略]
```

## 模块依赖

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> JAVA_LOG[microsphere-java-logging]
    MJA[microsphere-java-annotations optional] --> JAVA_LOG
    MJC[microsphere-java-core optional] --> JAVA_LOG
    JUL[JDK java.util.logging] --> JAVA_LOG
    JAVA_LOG --> SPI[META-INF/services/io.microsphere.logging.Logging]
```
