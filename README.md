# Kerynth Visual

**An open-source Minecraft Java Edition visual-client project with an Assembly-first native core.**

Kerynth is intended to be free software: no paid modules, subscriptions, telemetry, or hidden client-side services. The project is designed around inspectable source code and replaceable platform backends.

> **Development status: early development.** The repository currently contains a small x86-64 System V native core. It is not yet a Minecraft mod, a launcher, or a playable client. Minecraft integration, the graphical interface, and the remaining platform targets are not implemented.

## Current implementation

| Area | State |
| --- | --- |
| x86-64 System V assembly core | Arithmetic and module-state API implemented |
| Linux x86-64 shared-library build | Makefile target implemented |
| Native-core tests | Python `ctypes` tests implemented |
| Continuous integration | Linux x86-64 build and test workflow |
| Minecraft/JVM integration | Not implemented |
| HUD, visual modules, ClickGUI | Not implemented |
| Flatpak and native packages | Packaging design only; no installable client yet |
| Windows, macOS, BSD, x86-32, ARM64, ARM32 | Planned; not yet implemented or verified |

## Design goals

- Keep the project source-first and Assembly-first.
- Separate CPU architecture, operating-system ABI, Minecraft integration, and UI concerns.
- Keep the native core independent of Minecraft internals wherever possible.
- Make platform support explicit and test each target instead of claiming compatibility by analogy.
- Keep the client useful without telemetry, accounts, paid features, or remote services.
- Keep visual features restricted to single-player, development environments, or multiplayer environments where the server rules explicitly permit them.

## Build the current native core

Current configured build target: **Linux x86-64, System V ABI, ELF shared library**. A target is considered verified after its native build and tests pass in CI.

Requirements:

- NASM
- GNU `ld` from binutils
- GNU Make
- Python 3.9 or newer for the test runner

Build and run tests:

```sh
make
make test
make check-exports
```

The shared library is written to:

```text
build/linux-x86_64/libkerynth_core.so
```

Clean generated files:

```sh
make clean
```

The implementation is written in NASM syntax. The Python test file is test infrastructure only; it is not part of the native runtime.

## Native core API

The initial ABI exposes deterministic unsigned 64-bit arithmetic and a thread-safe module-enabled state mask:

- `kerynth_core_abi_version()` returns the core ABI version.
- `kerynth_core_feature_flags()` reports implemented core feature groups.
- `kerynth_core_add_u64()` and `kerynth_core_sub_u64()` use modulo-2^64 arithmetic.
- `kerynth_core_mul_u64()` returns the low 64 bits of the product.
- `kerynth_core_compare_u64()` returns `-1`, `0`, or `1` for unsigned less-than, equal, or greater-than.
- `kerynth_core_module_set_enabled()` atomically enables or disables one of 64 module slots.
- `kerynth_core_module_get_enabled()` reads one module slot.
- `kerynth_core_module_get_enabled_mask()` reads the complete 64-bit state mask.
- `kerynth_core_module_reset()` atomically clears the mask.

The module mask is a state primitive, not a module loader or registry. Module code loading, lifecycle callbacks, and UI integration are not implemented yet.

The C header under `core/include/` describes the calling contract for future JVM adapters and external test tools. The exact register contract and semantics are documented in [the native ABI specification](docs/NATIVE-ABI.md). The core itself does not require a C runtime.

## Minecraft integration boundary

Minecraft Java Edition runs on the Java Virtual Machine. A native Assembly library alone does not automatically become a Minecraft client: it still needs a supported integration point for loading into the game and receiving safe lifecycle/render callbacks. The project will choose and document that bridge before implementing HUD or visual modules. No unsupported injection, anti-cheat bypass, or hidden server-side behavior is part of the design.

## Platform strategy

Linux will use Flatpak as the preferred distribution route once there is a real application entry point. Optional native packages such as `.deb`, `.rpm`, Arch packages, and Gentoo ebuilds can be added as convenience formats. BSD and macOS need their own tested build and packaging paths; Flatpak does not cover those operating systems.

A CPU architecture is not the same thing as an operating-system target. Each supported combination needs a matching object format, ABI, linker setup, and runtime environment. See [the architecture notes](docs/ARCHITECTURE.md), [the platform matrix](docs/PLATFORM-MATRIX.md), and [the roadmap](ROADMAP.md).

## License

Kerynth Visual is licensed under **GNU GPL-3.0-or-later**. See [LICENSE](LICENSE).
