# Platform and architecture matrix

The entries below are target intentions, not compatibility claims.

| Operating system | x86-64 | x86-32 | ARM64 | ARM32 |
| --- | --- | --- | --- | --- |
| Linux | Initial target: SysV ELF core | Planned | Planned | Feasibility check |
| Windows | Planned | Planned | Feasibility check | Feasibility check |
| macOS | Planned | Not planned | Planned | Not planned |
| FreeBSD | Planned | Feasibility check | Feasibility check | Feasibility check |
| OpenBSD | Planned | Feasibility check | Feasibility check | Feasibility check |
| NetBSD | Planned | Feasibility check | Feasibility check | Feasibility check |

A target is considered supported only when it has a documented toolchain, a build job or reproducible build procedure, passing tests on the target, and a verified JVM/game integration path for the intended Minecraft versions.
