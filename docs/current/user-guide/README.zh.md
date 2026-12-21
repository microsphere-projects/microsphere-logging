# 用户指南 — `current`（`release` 分支）

[English](./README.md) · [全部文档](../../README.zh.md) · [开发者指南](../developer-guide/README.zh.md)

本文档集对应 `0.3.3-SNAPSHOT` 版本，从 `release` 分支生成。每个 Maven 模块都有一个独立文件，涵盖其**公开 API**、
**可运行的代码示例**（取自该分支的测试用例）、**版本信息**和**兼容性范围**。

## 模块

| 模块 | Artifact | 用户指南 |
|------|----------|----------|
| Commons（核心 API） | `microsphere-logging-commons` | [module-commons.zh.md](./module-commons.zh.md) · [EN](./module-commons.md) |
| Java Logging (JUL) | `microsphere-java-logging` | [module-java-logging.zh.md](./module-java-logging.zh.md) · [EN](./module-java-logging.md) |
| Log4j (1.x) | `microsphere-log4j` | [module-log4j.zh.md](./module-log4j.zh.md) · [EN](./module-log4j.md) |
| Log4j2 | `microsphere-log4j2` | [module-log4j2.zh.md](./module-log4j2.zh.md) · [EN](./module-log4j2.md) |
| Logback | `microsphere-logback` | [module-logback.zh.md](./module-logback.zh.md) · [EN](./module-logback.md) |
| 测试支持 | `microsphere-logging-test` | [module-logging-test.zh.md](./module-logging-test.zh.md) · [EN](./module-logging-test.md) |
| 示例 | `microsphere-logging-examples` | [module-examples.zh.md](./module-examples.zh.md) · [EN](./module-examples.md) |
| Parent POM | `microsphere-logging-parent` | [module-parent.zh.md](./module-parent.zh.md) · [EN](./module-parent.md) |
| 依赖 BOM | `microsphere-logging-dependencies` | [module-dependencies.zh.md](./module-dependencies.zh.md) · [EN](./module-dependencies.md) |

## 快速开始

导入 BOM，添加一个后端模块，然后通过 SPI 加载当前生效的 `Logging` 实例：

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.microsphere-projects</groupId>
      <artifactId>microsphere-logging-dependencies</artifactId>
      <version>0.3.2</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

```java
import io.microsphere.logging.Logging;
import static io.microsphere.logging.LoggingUtils.load;

Logging logging = load();                       // 通过 SPI 加载优先级最高的 Logging
System.out.println(logging.getName());          // 例如 "Java Logging"
logging.setLoggerLevel("io.microsphere", "DEBUG");
```

## 通用版本信息

| 项目 | 值 |
|------|-----|
| 当前版本 | `0.3.3-SNAPSHOT` |
| 最新发布版本 | `0.3.2`（2026-12-05） |
| Java 基线 | 8 |
| 已测试的 JDK | 8、11、17、21、25 |
| `microsphere-java` BOM | `0.3.22` |
