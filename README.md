# Kerynth Visual

**An open-source Minecraft Java Edition visual-client project with an Assembly-first native core.**

Kerynth is intended to be free software: no paid modules, subscriptions, telemetry, or hidden client-side services. The project is designed around inspectable source code and replaceable platform backends.

> **Development status: early development.** The repository contains Linux and Windows x86-64 native cores, Java JNI bridges, and a Fabric 1.21.11 client entry point. The first module manager, persistent module configuration, and a basic ClickGUI are implemented. This is not yet a feature-complete visual client: profiles and gameplay visual modules are not implemented, and an in-game launch still requires manual verification.

## Current implementation

| Area | State |
| --- | --- |
| Linux x86-64 System V native core | Implemented; native/JNI CI coverage |
| Windows x86-64 Microsoft ABI native core | Implemented; DLL build/export and Windows JVM JNI CI coverage |
| Java-to-Assembly JNI bridges | Implemented for Linux and Windows x86-64 |
| Module state and keybind storage | 64-slot native module registry, atomic enabled-state mask, and 64 logical keybind slots |
| Native event engine | 256-entry thread-safe FIFO ring queue with overflow accounting and JNI access |
| Native input state engine | 65,535 key codes tracked through down/pressed/released bitsets and atomic transitions |
| Fabric integration | Client entry point, diagnostic HUD, module lifecycle manager, and ClickGUI for Minecraft 1.21.11 |
| Module settings | Enabled state and logical keybind persisted to config |
| Native library packaging | Linux `.so` and Windows `.dll` staged into the Fabric JAR |
| Native core tests | Python ctypes tests for arithmetic, invalid arguments, concurrency, and keybind lookup |
| JNI integration tests | Java 17 tests on Linux and Windows |
| Config persistence tests | Defaults, validation, malformed values, keybinds, and reload |
| Fabric CI | Java 21 mod build and JAR inspection; manual in-game verification still needed |
| Profiles and gameplay visual modules | Not implemented |
| Flatpak and native packages | Planned after a standalone runnable app/launcher entry point exists |
| macOS, BSD, x86-32, ARM64, ARM32 | Planned; not yet implemented or verified |

## Build the Linux native core

Requirements: NASM, GNU binutils, Make, Python 3.9+, and JDK 17+.

```sh
make
make native-test
make python-test
make java-test
make java-config-test
make test
make check-exports
```

Output: `build/linux-x86_64/libkerynth_core.so`.

The native core is Assembly. Python is used only as an independent ABI test driver, while Java tests exercise the JNI boundary.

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

The mod extracts the matching native library into the game directory on first load. Current native runtime targets are Linux x86-64 and Windows x86-64. Other operating systems and CPU architectures fail with an explicit unsupported-platform message instead of attempting to load an incompatible binary.

## Native core API

The current core exposes:

- ABI version and feature flags.
- Unsigned 64-bit addition, subtraction, multiplication, and comparison.
- Atomic enable/disable of 64 module slots.
- Individual module-state reads and a complete 64-bit state snapshot.
- Reset the enabled-state and registration masks and clear all 64 keybind slots.
- Atomic module registration/unregistration, registration queries, and a 64-bit registered-module snapshot. Unregistering clears the module's enabled bit and keybind.
- A bounded 256-entry native event queue with FIFO order, multi-thread-safe push/pop, and a dropped-event counter.
- A native input state engine for key codes 1–65,535, with separate down, pressed-edge, and released-edge bitsets. Key transitions and edge consumption are atomic.
- Atomic assignment of one 16-bit logical key code to each module slot.
- Keybind lookup; if multiple modules share a key code, the lowest module ID is returned.

Logical key codes are platform-neutral values supplied by an input adapter. Zero means unbound. The input state engine accepts codes 1–65,535; key-down/key-up return 1 for a state transition, 0 for no transition, and -1 for an invalid code. Pressed/released edge queries consume their bit exactly once. Events use a packed 64-bit value: 16-bit type, 16-bit code, and 32-bit payload. Event type zero is reserved as the empty sentinel; type and code values above 16 bits are rejected. A full queue rejects the new event and increments the dropped-event counter. The current Minecraft adapter posts key-down events and observed key-up transitions for the HUD mapping; the module manager drains a bounded snapshot and dispatches callbacks on the client thread.

The Assembly core owns module IDs, registration state, enabled-state bits, logical keybinds, the bounded native event queue, and all keyboard state bitsets. It does not load arbitrary code. Java retains only Minecraft-facing module objects and invokes their lifecycle, tick, and HUD callbacks because those callbacks use Minecraft/Fabric JVM types.

## Client modules and configuration

The Fabric client currently registers the Native Status HUD module. The module manager provides:

- Native-backed module registration with unique IDs from 0 to 63.
- Initialization, enable, disable, tick, HUD-render, and shutdown callbacks.
- Runtime enable/disable and toggle operations backed by the native state mask.
- A 64-slot native keybind lookup table.
- Failure isolation: a module that throws during tick/render is disabled rather than repeatedly invoked.
- Persistent enabled state and logical keybind configuration.

Settings are stored at:

`config/kerynth/modules.properties`

The J key mapping is registered with Minecraft's Controls system. The module manager synchronizes its current logical key code with the native keybind table.

## ClickGUI

Press **Right Shift** to open the current ClickGUI. It lists registered modules, shows their ON/OFF state, and lets the user toggle them. Changes go through the module manager and are persisted. The screen does not pause the game.

Press **J** to toggle the Native Status HUD directly. Its key mapping is available in Minecraft's Controls menu.

The current GUI is intentionally minimal. A keybind editor, searchable module list, settings panels, draggable HUD layout, and profiles remain future work.

## Minecraft integration boundary

The Fabric entry point loads the native library, verifies the native ABI and required features, registers client key mappings, and dispatches module callbacks through the module manager. This is an end-to-end Java-to-Assembly client integration slice, but in-game behavior still needs verification on a real Minecraft installation.

Visual modules must only be used in single-player, development environments, or multiplayer environments where the server rules explicitly permit them. The project does not implement anti-cheat bypasses or hidden server-side behavior.

## Platform strategy

Linux will use Flatpak as the preferred distribution route after a standalone application/launcher entry point exists. Optional native packages such as `.deb`, `.rpm`, Arch packages, and Gentoo ebuilds can be added as convenience formats. BSD and macOS need their own tested build and packaging paths; Flatpak does not cover those operating systems.

See [the architecture notes](docs/ARCHITECTURE.md), [the platform matrix](docs/PLATFORM-MATRIX.md), and [the roadmap](ROADMAP.md).

## License

Kerynth Visual is licensed under **GNU GPL-3.0-or-later**. See [LICENSE](LICENSE).
