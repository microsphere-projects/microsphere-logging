# 模块 `microsphere-logging-examples` — 用户指南

[English](./module-examples.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-examples.zh.md)

## 概述

`microsphere-logging-examples` 是一个可运行的演示模块。它不会被发布（`central-publishing-maven-plugin` 配置了
`<skipPublishing>true</skipPublishing>`）。它引入**所有**后端（JUL、Log4j、Log4j2、Logback）以及 `microsphere-java-core`，
使 SPI 加载器在运行时能够解析到真实的 `Logging` 实现。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-examples</artifactId>
<version>0.3.3-SNAPSHOT</version>
```

## API 参考

### 类：`io.microsphere.logging.examples.LoggingExample`

源码：`microsphere-logging-examples/src/main/java/io/microsphere/logging/examples/LoggingExample.java`。

| 成员 | 描述 |
|------|------|
| `private static final Logger logger` | `LoggerFactory.getLogger(LoggingExample.class)` |
| `public static void main(String[] args)` | 通过 `LoggingUtils.load()` 加载优先级最高的 `Logging`，并打印其名称和 logger 名称 |

`main` 执行两个操作：

1. `Logging logging = load();` — 通过 SPI 解析优先级最高的 `Logging`。
2. `logger.info(...)` 调用打印框架名称（`logging.getName()`）和所有 logger 名称（`logging.getLoggerNames()`）。

除 `main` 入口外没有公开的实例 API；本模块是以示例形式进行说明，而非一个库。

## 代码示例

`LoggingExample.java` 的完整源码（即示例本身）：

```java
import io.microsphere.logging.Logger;
import io.microsphere.logging.Logging;
import static io.microsphere.logging.LoggerFactory.getLogger;
import static io.microsphere.logging.LoggingUtils.load;

public class LoggingExample {
    private static final Logger logger = getLogger(LoggingExample.class);

    public static void main(String[] args) {
        // 加载优先级最高的 Logging 实例
        Logging logging = load();
        logger.info("The name of Logging : {}", logging.getName());

        // 所有 logger 名称
        logger.info("All logger names of Logging : {}", logging.getLoggerNames());
    }
}
```

在 `release` 分支上运行：

```bash
mvn -pl microsphere-logging-examples -am package
mvn -pl microsphere-logging-examples exec:java \
  -Dexec.mainClass=io.microsphere.logging.examples.LoggingExample
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）— 注意本模块设置 `skipPublishing=true`，不会发布
- 起始版本：`1.0.0`
- 变更摘要：0.3.x 与 `microsphere-java` 0.3.x 对齐并更新文档；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | 继承项目基线 |
| 11 | 是 | CI 已验证 |
| 17 | 是 | CI 已验证 |
| 21 | 是 | CI 已验证 |
| 25 | 是 | CI 已验证 |

| 依赖 | 版本 / 范围 | 作用域 |
|------|-------------|--------|
| `microsphere-logging-dependencies` BOM | `${revision}` | import |
| `microsphere-java-core`、`microsphere-java-logging`、`microsphere-logback`、`microsphere-log4j`、`microsphere-log4j2` | `${revision}`（BOM 管理） | compile |
| `logback-classic`、`log4j`、`log4j-core` | BOM 管理 | compile |
