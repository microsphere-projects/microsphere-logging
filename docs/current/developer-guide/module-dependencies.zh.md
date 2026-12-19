# 模块 `microsphere-logging-dependencies` — 开发者指南

[English](./module-dependencies.md) · [指南索引](./README.zh.md) · [用户指南](../user-guide/module-dependencies.zh.md)

## 架构设计

这个仅含 POM 的模块是面向消费者的 BOM。它继承 `microsphere-logging-parent`（因此也传递继承了上游
`microsphere-java` BOM），并增加 `<dependencyManagement>` 段，把本项目的每个已发布运行时/测试模块固定为
`${revision}`。

## 源码分析

`microsphere-logging-dependencies/pom.xml`：

- `<parent>` = `microsphere-logging-parent:${revision}`，`relativePath ../microsphere-logging-parent/pom.xml`。
- `<dependencyManagement>` 列出六个 artifact，每个 `<version>${revision}</version>`：
  `microsphere-logging-commons`、`microsphere-java-logging`、`microsphere-logback`、`microsphere-log4j2`、
  `microsphere-log4j`、`microsphere-logging-test`。
- `microsphere-logging-examples` 被有意排除（不会发布）。

`microsphere-logging-examples` 模块导入该 BOM（`scope=import`、`type=pom`），然后声明依赖时不写版本 —— 这是 BOM
完整性在 reactor 内的真实验证。

## 设计模式

| 模式 | 位置 | 映射 |
|------|------|------|
| 物料清单（BOM） | `dependencyManagement` | 为消费者发布一致的版本集合 |
| 继承 | 父链 | 复用上游版本对齐 |
| 约定 / 排除 | 省略 examples | 让未发布模块不进入 BOM |

## 工作流

```mermaid
flowchart TD
    A[消费者导入 BOM] --> B[加载 dependencyManagement]
    B --> C[六个模块的版本固定为 revision]
    C --> D[消费者声明模块不带版本]
    D --> E[Maven 从 BOM 解析版本]
    E --> F[一致的依赖图]
```

## 模块依赖

```mermaid
flowchart LR
    PARENT[microsphere-logging-parent] --> BOM[microsphere-logging-dependencies]
    BOM -.manages.-> COMMONS[microsphere-logging-commons]
    BOM -.manages.-> JAVA_LOG[microsphere-java-logging]
    BOM -.manages.-> LOG4J[microsphere-log4j]
    BOM -.manages.-> LOG4J2[microsphere-log4j2]
    BOM -.manages.-> LOGBACK[microsphere-logback]
    BOM -.manages.-> TEST[microsphere-logging-test]
    BOM -.imported by.-> EXAMPLES[microsphere-logging-examples]
```
