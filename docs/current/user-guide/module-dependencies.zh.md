# 模块 `microsphere-logging-dependencies` — 用户指南

[English](./module-dependencies.md) · [指南索引](./README.zh.md) · [开发者指南](../developer-guide/module-dependencies.zh.md)

## 概述

`microsphere-logging-dependencies` 是本项目的 **BOM**（物料清单，`<packaging>pom</packaging>`）。它为每个已发布的
运行时/测试模块声明 `${revision}`，使下游应用可以导入一致的版本而无需重复指定。

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-dependencies</artifactId>
<version>0.3.3-SNAPSHOT</version>
<packaging>pom</packaging>
```

## API 参考

无 Java API。BOM 的 `<dependencyManagement>` 将以下 artifact 固定为 `${revision}`（`0.3.3-SNAPSHOT`）：

| Artifact |
|----------|
| `microsphere-logging-commons` |
| `microsphere-java-logging` |
| `microsphere-logback` |
| `microsphere-log4j2` |
| `microsphere-log4j` |
| `microsphere-logging-test` |

注意：`microsphere-logging-examples` 有意**不在** BOM 中（它不会被发布）。

## 代码示例

导入 BOM，然后声明模块时无需指定版本：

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

<dependencies>
  <!-- 版本由 BOM 解析 -->
  <dependency>
    <groupId>io.github.microsphere-projects</groupId>
    <artifactId>microsphere-logback</artifactId>
  </dependency>
  <dependency>
    <groupId>io.github.microsphere-projects</groupId>
    <artifactId>microsphere-logging-test</artifactId>
    <scope>test</scope>
  </dependency>
</dependencies>
```

## 版本信息

- 当前版本：`0.3.3-SNAPSHOT`（根 `pom.xml` 的 `revision`，`release` HEAD `4c637ee`，2026-12-05）
- 最新发布版本：`0.3.2`（2026-12-05）
- 变更摘要：0.3.x 使管理的版本与项目 revision 对齐；0.3.2 是最新发布的补丁版本。

## 兼容性

| Java 版本 | 支持 | 说明 |
|-----------|------|------|
| 8 | 是 | 继承基线 |
| 11、17、21、25 | 是 | CI 已验证 |

| 项目 | 版本 |
|------|------|
| 父工程 | `microsphere-logging-parent:${revision}` |
| 管理的模块 | `${revision}` = `0.3.3-SNAPSHOT` |
