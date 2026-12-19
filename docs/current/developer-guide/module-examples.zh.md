# 模块 `microsphere-logging-examples` — 开发者指南

[English](./module-examples.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-examples.zh.md)

## 架构设计

这是一个单类的演示模块，没有库分层。它在 reactor 中的作用是提供一个可运行的集成点：所有后端同时在类路径上，
从而可以端到端观察 `LoggingUtils.load()` 执行的 SPI 解析。发布被禁用
（`central-publishing-maven-plugin` → `<skipPublishing>true</skipPublishing>`）。

## 源码分析

### `LoggingExample`（`LoggingExample.java:33-45`）

- `private static final Logger logger = getLogger(LoggingExample.class)`（`:35`）—— 从 `microsphere-java-core` 获取项目的 `Logger`。
- `main(String[])`（`:37-44`）：
  - `Logging logging = load();`（`:39`）—— 触发 SPI 发现；类路径上优先级最高的 `Logging` 胜出。
  - 两个带 `{}` 占位符的 `logger.info(...)` 调用（`:40`、`:43`）打印解析出的框架名称和所有 logger 名称。

没有分支、状态或错误处理；教学价值在于类路径/依赖接线和 SPI 调用路径。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 服务定位器 | `LoggingUtils.load()` | 运行时解析当前后端 |
| 静态 logger | `private static final Logger` | 标准日志惯用法 |
| 演示 / 样例模式 | 整个模块 | 用可运行示例把所有模块串起来 |

## 工作流

```mermaid
flowchart TD
    A[main] --> B[通过 LoggingUtils load]
    B --> C[ServiceLoader 扫描所有后端 SPI 文件]
    C --> D[JavaLogging +10 / Logback 0 / Log4j -3 / Log4j2 -5]
    D --> E[选择优先级最高者]
    E --> F[logger.info 打印名称和 logger 名称]
```

## 模块依赖

```mermaid
flowchart LR
    BOM[microsphere-logging-dependencies import] --> EX[microsphere-logging-examples]
    JC[microsphere-java-core] --> EX
    JL[microsphere-java-logging] --> EX
    LB[microsphere-logback] --> EX
    L4J[microsphere-log4j] --> EX
    L4J2[microsphere-log4j2] --> EX
    LIBS[logback-classic / log4j / log4j-core] --> EX
    EX --> MAIN[LoggingExample.main]
```
