# Module `microsphere-logging-parent` — Developer Guide

[中文版](./module-parent.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-parent.md)

## Architecture Design

A POM-only aggregator layer sitting between the root aggregator (`microsphere-logging`) and all functional modules. It
owns exactly one responsibility: importing the upstream `microsphere-java-dependencies` BOM so every descendant shares
the same third-party and microsphere-java versions. It contains no source files.

## Source Code Analysis

`microsphere-logging-parent/pom.xml`:

- `<parent>` = `microsphere-logging:${revision}` with `relativePath ../pom.xml`.
- `<properties>` declares `microsphere-java.version = 0.3.22`.
- `<dependencyManagement>` imports `io.github.microsphere-projects:microsphere-java-dependencies:${microsphere-java.version}` as `pom/import`.

Because the import is in `dependencyManagement`, it constrains versions but does not add dependencies to children — each
child opts in (e.g. `microsphere-java-core` marked `optional` in commons/backends).

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Parent POM / Inheritance | module hierarchy | Shared configuration via Maven inheritance |
| BOM import | `dependencyManagement` import | Centralized version alignment (Bill of Materials) |
| Property indirection | `microsphere-java.version` | Single knob to upgrade the upstream stack |

## Workflow

```mermaid
flowchart TD
    A[Child module build] --> B[inherit microsphere-logging-parent]
    B --> C[read microsphere-java.version = 0.3.22]
    C --> D[import microsphere-java-dependencies BOM]
    D --> E[resolve versions for microsphere-java-core / annotations / test and 3rd-party libs]
    E --> F[compile child with aligned versions]
```

## Module Dependencies

```mermaid
flowchart LR
    ROOT[microsphere-logging root pom] --> PARENT[microsphere-logging-parent]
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
