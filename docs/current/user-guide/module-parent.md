# Module `microsphere-logging-parent` — User Guide

[中文版](./module-parent.zh.md) · [Guide index](./README.md) · [Developer Guide](../developer-guide/module-parent.md)

## Overview

`microsphere-logging-parent` is a POM-only module (`<packaging>pom</packaging>`). It centralizes the version of the
upstream `microsphere-java` BOM for all child modules. It has no Java API or runtime classes; its "user" is the Maven
build.

```xml
<groupId>io.github.microsphere-projects</groupId>
<artifactId>microsphere-logging-parent</artifactId>
<version>0.3.3-SNAPSHOT</version>
<packaging>pom</packaging>
```

## API Reference

This module exposes no Java API. Its configuration surface is:

### Property: `microsphere-java.version`

- Value in `release`: `0.3.22`
- Used to import `io.github.microsphere-projects:microsphere-java-dependencies:0.3.22` as a BOM in `<dependencyManagement>`.

### Inherited dependency management

All `microsphere-java-*` artifacts (`microsphere-java-core`, `microsphere-java-annotations`, `microsphere-java-test`, …)
and the third-party logging libraries (SLF4J, Logback, Log4j, Log4j2, commons-logging, JUnit) receive their versions
from the imported BOM, so child modules omit explicit versions.

## Code Examples

Typical usage — declare the parent for a child POM:

```xml
<parent>
  <groupId>io.github.microsphere-projects</groupId>
  <artifactId>microsphere-logging-parent</artifactId>
  <version>${revision}</version>
  <relativePath>../microsphere-logging-parent/pom.xml</relativePath>
</parent>
```

Override the upstream BOM version on the command line when needed:

```bash
mvn -Dmicrosphere-java.version=0.3.22 test
```

## Version Information

- Current version: `0.3.3-SNAPSHOT` (`revision` in root `pom.xml`, `release` HEAD `4c637ee`, 2026-12-05)
- Latest published version: `0.3.2` (2026-12-05)
- Changelog summary: the 0.3.x line bumped `microsphere-java.version` to 0.3.x (current `0.3.22`); 0.3.2 is the latest
  published patch.

## Compatibility

| Java Version | Supported | Notes |
|--------------|-----------|-------|
| 8 | Yes | Inherited from `microsphere-build` |
| 11, 17, 21, 25 | Yes | Verified in CI |

| Item | Version |
|------|---------|
| Grandparent build POM | `microsphere-build:1.0.3` |
| Imported BOM | `microsphere-java-dependencies:0.3.22` |
