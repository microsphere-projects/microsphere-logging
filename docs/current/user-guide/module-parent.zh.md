# 模块 `microsphere-logging-parent` — 用户指南

[English](./module-parent.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-parent.zh.md)

## 概述

`microsphere-logging-parent` 是一个仅含 POM 的模块（`<packaging>pom</packaging>`）。它统一管理上游
`microsphere-java` BOM 的版本，供所有子模块使用。它没有 Java API 或运行时类；它的"用户"是 Maven 构建本身。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-parent</artifactId>
<version>0.3.3-SNAPSHOT</version>
<packaging>pom</packaging>
```

## API 参考

本模块不暴露 Java API。其配置面包括：

### 属性：`microsphere-java.version`

- `release` 分支中的值：`0.3.22`
- 用于在 `<dependencyManagement>` 中导入
  `io.github.microsphere-projects:microsphere-java-dependencies:0.3.22` 作为 BOM。

### 继承的依赖管理

所有 `microsphere-java-*` artifact（`microsphere-java-core`、`microsphere-java-annotations`、`microsphere-java-test` 等）
以及第三方日志库（SLF4J、Logback、Log4j、Log4j2、commons-logging、JUnit）都从导入的 BOM 获取版本，因此子模块无需
显式指定版本。

## 代码示例

典型用法 — 子模块声明父工程：

```xml
<parent>
  <groupId>io.github.microsphere-projects</groupId>
  <artifactId>microsphere-logging-parent</artifactId>
  <version>${revision}</version>
  <relativePath>../microsphere-logging-parent/pom.xml</relativePath>
</parent>
```

需要时可在命令行覆盖上游 BOM 版本：

```bash
mvn -Dmicrosphere-java.version=0.3.22 test
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 变更摘要：0.3.x 系列将 `microsphere-java.version` 升级到 0.3.x（当前 `0.3.22`）；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | 继承自 `microsphere-build` |
| 11、17、21、25 | 是 | CI 已验证 |

| 项目 | 版本 |
|------|------|
| 祖父构建 POM | `microsphere-build:1.0.3` |
| 导入的 BOM | `microsphere-java-dependencies:0.3.22` |
