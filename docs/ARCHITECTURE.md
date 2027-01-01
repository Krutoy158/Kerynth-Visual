# Architecture

## Separation of concerns

Kerynth separates five concerns that must not be conflated:

1. **CPU backend** — instruction set and register-level implementation (x86-64, x86-32, AArch64, ARM32).
2. **Platform ABI** — calling convention, symbol naming, object format, loader, and OS services.
3. **Native core** — deterministic logic that does not depend on Minecraft classes.
4. **Minecraft/JVM bridge** — the explicitly selected integration point between the JVM game lifecycle and native code.
5. **Presentation/modules** — HUD, ClickGUI, configuration, and permitted visual features.

An x86-64 build for Linux is not automatically a Windows x86-64 build. The calling conventions, object formats, symbol rules, and linkers differ. Likewise, ELF targets on Linux and BSD still need validation against their respective platform environments.

## Current native ABI

The first implementation targets Linux x86-64 using the System V AMD64 calling convention and ELF shared objects. Function arguments are passed in the standard integer argument registers and integer results are returned in `RAX`/`EAX` as appropriate.

The public declarations are in `core/include/kerynth_core.h`. The implementation is in `core/arch/x86_64/sysv/core.asm`. In addition to arithmetic primitives, the initial core provides an atomic 64-bit module-enabled mask. Module IDs are slots from 0 through 63; this mask is not yet a module registry and does not load or execute module code.

## Why the JVM bridge is a separate milestone

Minecraft Java Edition executes Java bytecode on a JVM. Exporting a native shared library is not sufficient to add a HUD or subscribe to game render events. Kerynth needs a deliberate bridge that can be loaded by the supported game/mod-loader environment and can communicate through a stable native ABI.

Two broad approaches require evaluation:

- A small loader-facing Java adapter that delegates core logic to the native library.
- A native JVMTI agent, if the required lifecycle and rendering integration can be implemented reliably without depending on unsupported internals.

No approach is selected yet. The project will not claim a working in-game integration until a proof of concept launches, loads, renders, and shuts down correctly.

## Module contract principles

The future module interface should define:

- ABI version and compatibility policy.
- Explicit initialization and shutdown.
- Ownership of memory and handles.
- Error reporting without process termination.
- Thread-affinity rules for game/render callbacks.
- Capability declarations and permission boundaries.

Modules must not silently bypass server rules or anti-cheat systems. Visual features should operate only where permitted by the environment.
