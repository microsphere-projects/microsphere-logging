# Module `microsphere-logging-dependencies` — User Guide

[中文版](./module-dependencies.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-dependencies.md)

## Overview

`microsphere-logging-dependencies` is the **BOM** (Bill of Materials) for the project (`<packaging>pom</packaging>`). It
declares `${revision}` for every published runtime/test module so downstream applications can import consistent
versions without repeating them.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-dependencies</artifactId>
<version>0.3.3-SNAPSHOT</version>
<packaging>pom</packaging>
```

## API Reference

No Java API. The BOM's `<dependencyManagement>` pins these artifacts to `${revision}` (`0.3.3-SNAPSHOT`):

| Artifact |
|----------|
| `microsphere-logging-commons` |
| `microsphere-java-logging` |
| `microsphere-logback` |
| `microsphere-log4j2` |
| `microsphere-log4j` |
| `microsphere-logging-test` |

Note: `microsphere-logging-examples` is intentionally **not** in the BOM (it is not published).

## Code Examples

Import the BOM and then declare modules without versions:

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
  <!-- version resolved from the BOM -->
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

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Changelog summary: 0.3.x aligned the managed versions with the project revision; 0.3.2 is the latest published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Inherited baseline |
| 11, 17, 21, 25 | Yes | Verified in CI |

| Item | Version |
|------|---------|
| Parent | `microsphere-logging-parent:${revision}` |
| Managed modules | `${revision}` = `0.3.3-SNAPSHOT` |
