# Microsphere Logging — Documentation

[中文版](./README.zh.md)

`io.github.microsphere-projects:microsphere-logging` is a unified abstraction layer for runtime logging
management across multiple Java logging frameworks (JUL, Log4j, Log4j2 and Logback). These documents are
organized by **branch / version**, then by **guide type**, then by **module**. English is the default language;
each file has an independent Chinese counterpart named `<file>.zh.md`.

---

## Available Versions

Each document set is generated from exactly one long-lived branch. Only `release` and `release-1.x` are eligible
sources. `release-1.x` does not exist in this repository, so no `1.x` document set is produced.

| Version / Branch | User Guide | Developer Guide | Status |
|------------------|------------|-----------------|--------|
| **Current** (`release`) | [English](./current/user-guide/README.md) · [中文](./current/user-guide/README.zh.md) | [English](./current/developer-guide/README.md) · [中文](./current/developer-guide/README.zh.md) | Maintained line — `0.3.3-SNAPSHOT` (latest tag `0.3.2`) |
| `1.x` (`release-1.x`) | — | — | Not documented — the branch does not exist in this repository |

## Guides

| Guide | What it covers |
|-------|----------------|
| [User Guide](./current/user-guide/README.md) | Per-module public APIs, runnable examples sourced from the test cases, version information and compatibility ranges |
| [Developer Guide](./current/developer-guide/README.md) | Architecture design, source-code analysis, design patterns, Mermaid workflow diagrams and inter-module dependency diagrams |

## Layout

```
docs/
├── README.md                       ← you are here (English)
├── README.zh.md                    ← Chinese entry point
└── current/                        ← document set for the `release` branch
    ├── user-guide/
    │   ├── README.md / README.zh.md
    │   └── module-{name}.md / module-{name}.zh.md
    └── developer-guide/
        ├── README.md / README.zh.md
        └── module-{name}.md / module-{name}.zh.md
```

## Version facts shared across the whole documentation set

| Item | Value |
|------|-------|
| Branch analyzed | `release` (HEAD `4c637ee`, 2026-12-05) |
| Working version | `0.3.3-SNAPSHOT` (`revision` property in root `pom.xml`) |
| Latest published version | `0.3.2` (tag dated 2026-12-05) |
| Build parent | `io.github.microsphere-projects:microsphere-build:1.0.3` |
| `microsphere-java` BOM | `0.3.22` (`microsphere-logging-parent/pom.xml`) |
| Java baseline | 8 |
| CI JDK matrix | 8, 11, 17, 21, 25 (`.github/workflows/maven-build.yml`) |

Every behavioral statement in these documents is traceable to a source file, a test case or a POM line in the
`release` branch, cited in the form `File.java:123-128`.
