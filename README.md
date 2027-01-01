# Kerynth Visual

**An open-source Minecraft Java Edition visual-client project with an Assembly-first native core.**

Kerynth is intended to be free software: no paid modules, subscriptions, telemetry, or hidden client-side services. The project is designed around inspectable source code and replaceable platform backends.

> **Development status: early development.** The repository contains Linux and Windows x86-64 native cores, Java JNI bridges, and an initial Fabric 1.21.11 client entry point. The mod displays a diagnostic HUD element and toggles it with a key mapping. It is not yet a feature-complete visual client: there is no ClickGUI, profile system, or gameplay visual module suite.

## Current implementation

| Area | State |
| --- | --- |
| Linux x86-64 System V native core | Implemented; native/JNI CI passes |
| Windows x86-64 Microsoft ABI native core | Implemented; Windows runtime CI in progress |
| Java-to-Assembly JNI bridges | Linux tested; Windows runner validates independently |
| Module state and keybind storage | 64 atomic module slots and 64 logical keybind slots |
| Fabric integration | Client entry point, diagnostic HUD, and client-side module lifecycle manager for Minecraft 1.21.11 |
| Native library packaging | Linux `.so` and Windows `.dll` staged into the Fabric JAR |
| Native core tests | Arithmetic, invalid arguments, concurrency, and keybind lookup |
| Minecraft integration tests | Build-time compile only; in-game launch still needs manual verification |
| ClickGUI, profiles, visual module suite | Not implemented |
| Flatpak and native packages | Planned after a standalone application/launcher entry point exists |
| macOS, BSD, x86-32, ARM64, ARM32 | Planned; not yet implemented or verified |

## Build the Linux native core

Requirements: NASM, GNU binutils, Make, Python 3.9+, and JDK 17+.

```sh
make
make test
make check-exports
```

Output: `build/linux-x86_64/libkerynth_core.so`.

## Build the Windows native core from Linux

A MinGW-w64 x86-64 linker is additionally required.

```sh
make windows-native
make check-windows
```

Output: `build/windows-x86_64/kerynth_core.dll`.

To build both native targets:

```sh
make all-platforms
```

The Windows JNI bridge uses the Microsoft x64 ABI and is documented in [the Windows ABI notes](docs/WINDOWS-ABI.md).

## Build the Fabric mod

The current Fabric development target is Minecraft **1.21.11** with **Java 21**. The Gradle build cross-compiles the Linux and Windows x86-64 native libraries and stages them into the mod JAR.

```sh
gradle build
```

The artifact is written to `build/libs/`. The current build host must be Linux x86-64 with NASM, GNU binutils, MinGW-w64 x86-64 binutils, Make, and JDK 21.

The mod extracts the matching native library into the game directory on first load. Current supported native runtime targets are Linux x86-64 and Windows x86-64. Other operating systems and CPU architectures fail with an explicit unsupported-platform message instead of attempting to load an incompatible binary.

## Native core API

The current core exposes:

- ABI version and feature flags.
- Unsigned 64-bit addition, subtraction, multiplication, and comparison.
- Atomic enable/disable of 64 module slots.
- Individual module-state reads and a complete 64-bit state snapshot.
- Atomic reset of all module enabled states.
- Atomic assignment of one 16-bit logical key code to each module slot.
- Keybind lookup; if multiple modules share a key code, the lowest module ID is returned.

Logical key codes are platform-neutral values supplied by an input adapter. Zero means unbound. The core does not map raw keyboard events or dispatch module actions itself.

The module state and keybind tables are primitives, not a module loader or registry. They do not load arbitrary code or interact with Minecraft internals.

## Minecraft integration boundary

The Fabric entry point loads the native library, verifies the native ABI and required features, registers a client key mapping, and renders a diagnostic status string. This is a small end-to-end proof of the Java-to-Assembly call path. In-game verification still needs to be performed on a real Minecraft installation.

Visual modules must only be used in single-player, development environments, or multiplayer environments where the server rules explicitly permit them. The project does not implement anti-cheat bypasses or hidden server-side behavior.

## Platform strategy

Linux will use Flatpak as the preferred distribution route after a standalone application/launcher entry point exists. Optional native packages such as .deb, .rpm, Arch packages, and Gentoo ebuilds can be added as convenience formats. BSD and macOS need their own tested build and packaging paths; Flatpak does not cover those operating systems.

See [the architecture notes](docs/ARCHITECTURE.md), [the platform matrix](docs/PLATFORM-MATRIX.md), and [the roadmap](ROADMAP.md).

## License

Kerynth Visual is licensed under GNU GPL-3.0-or-later. See LICENSE.
