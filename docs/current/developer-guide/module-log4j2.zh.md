# 模块 `microsphere-log4j2` — 开发者指南

[English](./module-log4j2.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-log4j2.zh.md)

## 架构设计

| 层 | 类 | 职责 |
|----|----|------|
| 管理 | `Log4j2Logging` | 基于 Log4j2 `LoggerContext` 的 `Logging` 契约 |
| 工厂 | `Log4j2LoggerFactory` | 创建 `Log4j2Logger` 包装器 |
| Logger 适配器 | `Log4j2Logger` | 包装 `org.apache.logging.log4j.Logger` |
| 工具类 | `Log4j2Utils` | 上下文/配置/appender 操作 |
| 测试用 appender | `appender.InMemoryAppender` | 在内存中缓冲 `LogEvent`，FIFO 淘汰 |
| 比较器 | `LogEventComparator` | `LogEvent` 的时间顺序排序 |
| 布局类 | `layout.DelegatingLayout`、`layout.SmartFileAppenderLayout` | 布局委托与文件布局选择 |
| 常量 | `constants.PropertyConstants` | 属性名前缀 |

## 源码分析

### `Log4j2Logging`（`Log4j2Logging.java:41-160`）

- `PRIORITY = NORMAL_PRIORITY - 5`（`:46`）—— 内置后端中最低；`ALL_LEVELS` 来自 `org.apache.logging.log4j.Level`（`:53`）。
- 根名称 = `LogManager.ROOT_LOGGER_NAME` = `"ROOT"`；名称 = `"Log4j2"`。
- `getLoggerNames()` 映射 `Log4j2Utils.getLoggers()` 为名称（`:79-85`）；级别操作委托给 `Log4j2Utils`。

### `Log4j2Utils`（`Log4j2Utils.java:44-320`）

- `getLoggerContext()` = `(LoggerContext) LogManager.getContext(false)`（`:181-183`）；`getConfiguration()` = 上下文配置（`:53-56`）。
- `getLevel(Logger)` 使用 `logger.getLevel()`（`:99-105`）—— 没有有效级别回退（与 Logback 对比）。
- appender 管理是同步的：
  - `addAppender(...)`（`:281-297`）使用私有 `mutex`（`private static final Object mutex`，`:46`）：必要时启动 appender、
    `configuration.addAppender`、对每个 logger 调用 `loggerConfig.addAppender(appender, null, null)`，最后
    `loggerContext.updateLoggers()`。
  - `removeAppender(...)`（`:299-316`）在 `loggerContext` 上同步，停止 appender、从 `configuration.getAppenders()` 移除、
    对每个 logger 调用 `loggerConfig.removeAppender(name)`，再 `updateLoggers()`。
- `doInLogger(Consumer<Logger>)`（`:205-207`）对所有 logger 应用 consumer。

### `InMemoryAppender`（`appender/InMemoryAppender.java:43-303`）

- 继承 `AbstractLifeCycle`，实现 `Appender`；将事件存入按 `LogEventComparator.INSTANCE` 排序的
  `ConcurrentSkipListSet<LogEvent>`（`:65`）。
- `maxCapacity` 来自系统属性 `microsphere.logging.log4j2.appender.in-memory.max-capacity`，默认 `99999`（`:58-76`）；
  带 `@ConfigurationProperty` 注解。
- `append(LogEvent)`（`:125-131`）：当 `size() >= maxCapacity` 时 `pollFirst()` 淘汰最旧事件，然后加入。
- `getLayout()` 返回 `null`，`ignoreExceptions()` 返回 `false`，`getHandler()` 返回 `null`，`setHandler` 无操作（`:162-215`）。
- `stop()` 清空缓冲事件（`:257-261`）；`transfer(Appender)` 通过 `pollFirst()` 把事件排入另一个 appender（`:278-283`）；
  `findInMemoryAppender()` = `findAppender(NAME)`（`:300-302`）。

### `LogEventComparator`（`LogEventComparator.java:30-66`）

- 单例 `INSTANCE`；`compare` 先比较 `getInstant().getEpochMillisecond()`，再比较
  `getInstant().getNanoOfMillisecond()` 以获得亚毫秒级顺序（`:58-65`）。

### 布局类

- `DelegatingLayout<T>`（`layout/DelegatingLayout.java:33-195`）：持有 `Layout<T> delegate`，转发所有布局方法。
- `SmartFileAppenderLayout<T>`（`layout/SmartFileAppenderLayout.java:46-220`）：构造器通过检查每个 logger 的 appender 构建
  `Map<loggerName, Layout>`（`:69-77`）；`selectAppender` 优先 `RollingFileAppender` 而非 `FileAppender`，排除 `InMemory`
  appender（`appendersMap.remove(NAME)`，`:96`），无 appender 时递归到父 logger（`:98-101`）；回退到 `DEFAULT_LAYOUT`
  （pattern `"%m"`，`:48`）。`getDelegate(event)` 按 `event.getLoggerName()` 解析（`:216-219`）。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 适配器 / 策略 | `Log4j2Logging`、`Log4j2Logger` | 把 Log4j2 适配为项目契约 |
| 工厂方法 | `Log4j2LoggerFactory.createLogger` | 创建后端 logger |
| 单例 | `LogEventComparator.INSTANCE`、`DefaultLoggingLevelsResolver.INSTANCE` | 共享的无状态实例 |
| 比较器 / 策略 | `LogEventComparator` | 为有序集合提供可插拔的事件排序 |
| 装饰器 / 委托 | `DelegatingLayout`、`DelegatingWrapper` | 包装并转发给委托 |
| 有界缓冲 / 淘汰 | `InMemoryAppender` | `ConcurrentSkipListSet` + 最旧优先淘汰 |
| 责任链 | `SmartFileAppenderLayout.selectAppender` | 向上遍历父 logger 查找文件 appender |
| 门面 | `Log4j2Utils` | 简化 appender/级别操作 |

## 工作流

### Appender 附加流程

```mermaid
flowchart TD
    A[addAppenderForAllLoggers appender] --> B[getLoggerContext]
    B --> C[addAppender mutex 同步]
    C --> D{appender.isStarted?}
    D -->|否| E[appender.start]
    D -->|是| F[configuration.addAppender]
    E --> F
    F --> G[对每个 Logger: loggerConfig.addAppender]
    G --> H[loggerContext.updateLoggers]
```

### 事件缓冲、排序与转移

```mermaid
flowchart TD
    A[LogEvent] --> B[InMemoryAppender.append]
    B --> C{size >= maxCapacity?}
    C -->|是| D[pollFirst 淘汰最旧]
    C -->|否| E[加入事件]
    D --> E
    E --> F[按 LogEventComparator 排序的 ConcurrentSkipListSet]
    F --> G[transfer Appender: pollFirst 排入目标]
    F --> H[stop: 清空所有事件]
```

### 智能布局选择

```mermaid
flowchart TD
    A[event.getLoggerName] --> B[查找 delegatingLayouts]
    B --> C{找到?}
    C -->|是| D[使用选中的 Layout]
    C -->|否| E[DEFAULT_LAYOUT %m]
    D --> F[encode / toSerializable]
    E --> F
    subgraph init[构造时的选择]
        G[RollingFileAppender 优先] --> H[FileAppender 回退]
        H --> I[排除 InMemory]
        I --> J[递归到父 logger]
    end
```

## 模块依赖

```mermaid
flowchart LR
    COMMONS[microsphere-logging-commons] --> LOG4J2[microsphere-log4j2]
    MJA[microsphere-java-annotations optional] --> LOG4J2
    MJC[microsphere-java-core optional] --> LOG4J2
    API[log4j-api optional] --> LOG4J2
    CORE[log4j-core optional] --> LOG4J2
    LOG4J2 --> SPI1[META-INF/services/io.microsphere.logging.Logging]
    LOG4J2 --> SPI2[META-INF/services/io.microsphere.logging.LoggerFactory]
```
