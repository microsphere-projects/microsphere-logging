# Module `microsphere-logging-dependencies` — Developer Guide

[中文版](./module-dependencies.zh.md) · [Guide index](./README.md) · [User Guide](../user-guide/module-dependencies.md)

## Architecture Design

This POM-only module is the consumer-facing BOM. It inherits the `microsphere-logging-parent` (and therefore the
upstream `microsphere-java` BOM transitively) and adds a `<dependencyManagement>` section that pins every published
runtime/test module of this project to `${revision}`.

## Source Code Analysis

`microsphere-logging-dependencies/pom.xml`:

- `<parent>` = `microsphere-logging-parent:${revision}`, `relativePath ../microsphere-logging-parent/pom.xml`.
- `<dependencyManagement>` lists six artifacts, each `<version>${revision}</version>`:
  `microsphere-logging-commons`, `microsphere-java-logging`, `microsphere-logback`, `microsphere-log4j2`,
  `microsphere-log4j`, `microsphere-logging-test`.
- `microsphere-logging-examples` is deliberately excluded (not published).

The `microsphere-logging-examples` module imports this BOM (with `scope=import`, `type=pom`) and then declares
dependencies without explicit versions — a real in-reactor verification that the BOM is complete.

## Design Patterns

| Pattern | Where | Mapping |
|---------|-------|---------|
| Bill of Materials (BOM) | `dependencyManagement` | Publish a coherent version set for consumers |
| Inheritance | parent chain | Reuse upstream version alignment |
| Convention / Exclusion | omit examples | Keep unpublished modules out of the BOM |

## Workflow

```mermaid
flowchart TD
    A[Consumer imports BOM] --> B[dependencyManagement loaded]
    B --> C[versions pinned to revision for 6 modules]
    C --> D[consumer declares module without version]
    D --> E[Maven resolves version from BOM]
    E --> F[consistent dependency graph]
```

## Module Dependencies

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
