# Kerynth Visual

**An open-source Minecraft Java Edition visual-client project with an Assembly-first native core.**

Kerynth is intended to be free software: no paid modules, subscriptions, telemetry, or hidden client-side services. The project is designed around inspectable source code and replaceable platform backends.

> **Development status: early development.** The repository contains a Linux x86-64 System V native core and a tested JNI bridge to Java. It is not yet a Minecraft mod, launcher, or playable client. No game loader, HUD, or ClickGUI is implemented.

## Current implementation

| Area | State |
| --- | --- |
| x86-64 System V assembly core | Arithmetic, atomic module-state mask, and module keybind storage |
| Linux x86-64 shared library | Build target implemented |
| Java-to-Assembly JNI bridge | Implemented and CI-tested |
| Native core tests | Python ctypes tests with deterministic randomized and concurrency coverage |
| JNI integration tests | Java 17 smoke tests, including concurrent module-state and keybind updates |
| Continuous integration | Linux x86-64 build, native tests, Java tests, symbol inspection |
| Minecraft mod-loader integration | Not implemented |
| HUD, visual modules, ClickGUI | Not implemented |
| Flatpak and native packages | Packaging design only; no installable client yet |
| Windows, macOS, BSD, x86-32, ARM64, ARM32 | Planned; not yet implemented or verified |

## Build the current native core and JNI bridge

Current configured target: **Linux x86-64, System V ABI, ELF shared library**.

Requirements:

- NASM
- GNU ld and nm from binutils
- GNU Make
- Python 3.9 or newer
- JDK 17 or newer

Build: run `make`.

Run native and Java/JNI tests: run `make test`.

Run only the exported-symbol check: run `make check-exports`.

The shared library is written to:

`build/linux-x86_64/libkerynth_core.so`

Clean generated files: run `make clean`.

The native core and JNI entry points are written in NASM syntax. The Java class is a thin declaration/loading facade required for JVM native method binding. Python and Java test code are test infrastructure, not the native runtime.

## Native core API

The current native ABI provides:

- ABI version and feature flags.
- Unsigned 64-bit addition, subtraction, multiplication, and comparison.
- Atomic enable/disable of 64 module slots.
- Individual module-state reads and a complete 64-bit state snapshot.
- Atomic reset of all module enabled states.
- Atomic assignment of one 16-bit logical key code to each module slot.
- Keybind lookup; if multiple modules share a key code, the lowest module ID is returned.

Logical key codes are platform-neutral values supplied by a future input adapter. Zero means unbound. The core does not yet map physical keyboard events or dispatch module actions.

The module state and keybind tables are primitives, not a module loader or registry. They do not load code, call lifecycle hooks, or interact with Minecraft.

## JVM bridge

The Java facade is located at `bridge/java/src/main/java/org/kerynth/core/NativeCore.java`. It declares static native methods. The matching JNI entry points live in `core/bridge/jni/linux_x86_64.asm`. They translate the JNI calling convention into the native core ABI; there is no C implementation in this bridge.

This proves the native library can be loaded by a JVM and called from Java. It does **not** yet integrate with Minecraft. A supported mod-loader adapter and game lifecycle/render callbacks remain separate work.

## Minecraft integration boundary

Minecraft Java Edition runs on the JVM. A native library alone does not become a Minecraft client: it needs a supported integration point for loading into the game and receiving lifecycle/render callbacks. The project will add that adapter before implementing HUD or visual modules. No anti-cheat bypass or hidden server-side behavior is part of the design.

## Platform strategy

Linux will use Flatpak as the preferred distribution route once there is a real application entry point. Optional native packages such as .deb, .rpm, Arch packages, and Gentoo ebuilds can be added as convenience formats. BSD and macOS need their own tested build and packaging paths; Flatpak does not cover those operating systems.

A CPU architecture is not the same thing as an operating-system target. Each supported combination needs a matching object format, ABI, linker setup, and runtime environment. See the architecture notes, platform matrix, and roadmap in docs/.

## License

Kerynth Visual is licensed under GNU GPL-3.0-or-later. See LICENSE.
