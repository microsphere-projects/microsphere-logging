# 模块 `microsphere-logging-parent` — 开发者指南

[English](./module-parent.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-parent.zh.md)

## 架构设计

这是一个仅含 POM 的聚合层，位于根聚合器（`microsphere-logging`）与所有功能模块之间。它只有一个职责：导入上游
`microsphere-java-dependencies` BOM，使所有后代共享相同的第三方和 microsphere-java 版本。它不含源文件。

## 源码分析

`microsphere-logging-parent/pom.xml`：

- `<parent>` = `microsphere-logging:${revision}`，`relativePath ../pom.xml`。
- `<properties>` 声明 `microsphere-java.version = 0.3.22`。
- `<dependencyManagement>` 以 `pom/import` 方式导入
  `io.github.microsphere-projects:microsphere-java-dependencies:${microsphere-java.version}`。

由于导入位于 `dependencyManagement` 中，它只约束版本而不向子模块添加依赖 —— 每个子模块按需选择（例如 commons/
后端中标记为 `optional` 的 `microsphere-java-core`）。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 父 POM / 继承 | 模块层级 | 通过 Maven 继承共享配置 |
| BOM 导入 | `dependencyManagement` import | 集中式版本对齐（物料清单） |
| 属性间接 | `microsphere-java.version` | 升级上游技术栈的唯一旋钮 |

## 工作流

```mermaid
flowchart TD
    A[子模块构建] --> B[继承 microsphere-logging-parent]
    B --> C[读取 microsphere-java.version = 0.3.22]
    C --> D[导入 microsphere-java-dependencies BOM]
    D --> E[解析 microsphere-java-core / annotations / test 与第三方库的版本]
    E --> F[以对齐的版本编译子模块]
```

## 模块依赖

```mermaid
flowchart LR
    ROOT[microsphere-logging 根 pom] --> PARENT[microsphere-logging-parent]
    BOM[microsphere-java-dependencies 0.3.22] -.import.-> PARENT
    PARENT --> COMMONS[microsphere-logging-commons]
    PARENT --> JAVA_LOG[microsphere-java-logging]
    PARENT --> LOG4J[microsphere-log4j]
    PARENT --> LOG4J2[microsphere-log4j2]
    PARENT --> LOGBACK[microsphere-logback]
    PARENT --> TEST[microsphere-logging-test]
    PARENT --> EXAMPLES[microsphere-logging-examples]
    PARENT --> DEPS[microsphere-logging-dependencies]
```
