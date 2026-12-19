# Microsphere Logging — 文档

[English](./README.md)

`io.github.microsphere-projects:microsphere-logging` 是一个统一的抽象层，用于跨多种 Java 日志框架（JUL、Log4j、
Log4j2 和 Logback）进行运行时日志管理。本文档按**分支 / 版本**、再按**指南类型**、最后按**模块**组织。英文为默认语言，
每个文件都有独立命名为 `<file>.zh.md` 的中文对应文件。

---

## 可用版本

每套文档恰好从一个长期维护的分支生成。只有 `release` 和 `release-1.x` 可作为来源。`release-1.x` 在本仓库中不存在，
因此不生成 `1.x` 文档集。

| 版本 / 分支 | 用户指南 | 开发者指南 | 状态 |
|-------------|----------|------------|------|
| **Current**（`release`） | [英文](./current/user-guide/README.md) · [中文](./current/user-guide/README.zh.md) | [英文](./current/developer-guide/README.md) · [中文](./current/developer-guide/README.zh.md) | 维护中的主线 — `0.3.3-SNAPSHOT`（最新标签 `0.3.2`） |
| `1.x`（`release-1.x`） | — | — | 未编写文档 — 该分支在本仓库中不存在 |

## 指南

| 指南 | 涵盖内容 |
|------|----------|
| [用户指南](./current/user-guide/README.zh.md) | 各模块的公开 API、来自测试用例的可运行示例、版本信息和兼容性范围 |
| [开发者指南](./current/developer-guide/README.zh.md) | 架构设计、源码分析、设计模式、Mermaid 流程图以及模块间依赖图 |

## 目录结构

```
docs/
├── README.md                       ← 当前位置（英文）
├── README.zh.md                    ← 中文入口
└── current/                        ← `release` 分支的文档集
    ├── user-guide/
    │   ├── README.md / README.zh.md
    │   └── module-{name}.md / module-{name}.zh.md
    └── developer-guide/
        ├── README.md / README.zh.md
        └── module-{name}.md / module-{name}.zh.md
```

## 整套文档共享的版本信息

| 项目 | 值 |
|------|-----|
| 分析的分支 | `release`（HEAD `4c637ee`，2026-12-05） |
| 工作版本 | `0.3.3-SNAPSHOT`（根 `pom.xml` 中的 `revision` 属性） |
| 最新发布版本 | `0.3.2`（标签日期 2026-12-05） |
| 构建父工程 | `io.github.microsphere-projects:microsphere-build:1.0.3` |
| `microsphere-java` BOM | `0.3.22`（`microsphere-logging-parent/pom.xml`） |
| Java 基线 | 8 |
| CI JDK 矩阵 | 8、11、17、21、25（`.github/workflows/maven-build.yml`） |

本文档中的所有行为描述都可追溯到 `release` 分支中的源文件、测试用例或 POM 行，引用格式为 `File.java:123-128`。
