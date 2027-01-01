# Platform and architecture matrix

The entries below distinguish native implementation from complete Minecraft runtime support.

| Operating system | x86-64 | x86-32 | ARM64 | ARM32 |
| --- | --- | --- | --- | --- |
| Linux | Native core and JNI implemented; CI-tested | Planned | Planned | Feasibility check |
| Windows | Native core and JNI implemented; Windows CI validation | Planned | Feasibility check | Feasibility check |
| macOS | Planned | Not planned | Planned | Not planned |
| FreeBSD | Planned | Feasibility check | Feasibility check | Feasibility check |
| OpenBSD | Planned | Feasibility check | Feasibility check | Feasibility check |
| NetBSD | Planned | Feasibility check | Feasibility check | Feasibility check |

The Fabric 1.21.11 mod build currently packages Linux x86-64 and Windows x86-64 native libraries. Full runtime support is confirmed only after the corresponding OS/JVM test workflow passes and a manual in-game launch is verified.

A target is considered supported only when it has a documented toolchain, a build job or reproducible build procedure, passing tests on the target, and a verified JVM/game integration path for the intended Minecraft versions.
