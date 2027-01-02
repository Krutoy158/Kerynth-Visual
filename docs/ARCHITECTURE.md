# Architecture

## Separation of concerns

Kerynth separates five concerns:

1. **CPU backend** — instruction-set-specific implementation (x86-64, x86-32, AArch64, ARM32).
2. **Platform ABI** — calling convention, symbol naming, object format, loader, and OS services.
3. **Native core** — deterministic logic independent from Minecraft classes.
4. **JVM bridge** — native method boundary between Java and the Assembly core.
5. **Minecraft adapter and presentation** — mod-loader lifecycle, input events, HUD, ClickGUI, configuration, and permitted visual features.

An x86-64 Linux build is not automatically an x86-64 Windows build. Calling conventions, object formats, symbol rules, and linkers differ. Linux uses ELF/System V AMD64; Windows uses PE32+/Microsoft x64 ABI. See the separate ABI specifications.

## Linux native ABI

The Linux implementation targets x86-64 System V and ELF shared objects. Public native declarations are in `core/include/kerynth_core.h`; implementation is in `core/arch/x86_64/sysv/core.asm`. JNI entry points are in `core/bridge/jni/linux_x86_64.asm` and use PLT-relative calls for position-independent shared-library linking.

## Windows native ABI

The Windows implementation targets x86-64 Microsoft ABI and PE32+ DLLs. The native core is in `core/arch/x86_64/win64/core.asm`; JNI entry points are in `core/bridge/jni/win64.asm`. The export definition is maintained in `core/bridge/jni/win64/kerynth_core.def`. The Windows ABI and JNI register mapping are described in `docs/WINDOWS-ABI.md`.

## Shared core behavior

Both native implementations expose the same ABI version, feature flags, unsigned 64-bit arithmetic, atomic 64-module registration mask, atomic 64-module enabled mask, 64-entry logical keybind table, a bounded event queue, and a 65,536-code input state engine. Module IDs are 0–63. Key code zero means unbound; key codes are opaque 16-bit values interpreted by platform input adapters. Duplicate bindings are permitted and lookup returns the lowest matching module ID.

The state mask uses atomic bit operations. Keybind writes use aligned 32-bit exchanges. Keybind search is a 64-entry linear scan and belongs on input events, not a per-frame hot loop.

The event queue has 256 fixed slots and stores each event as a packed 64-bit value: type in bits 63–48, code in bits 47–32, and payload in bits 31–0. Type zero is reserved for the empty-pop sentinel. Producers and consumers serialize short queue mutations through a native spin lock; the queue preserves FIFO order and rejects new events when full while incrementing a dropped-event counter. The queue does not allocate memory and does not call Minecraft APIs.

The input state engine tracks key codes 1–65,535 using three fixed bitsets of 1,024 64-bit words each: currently down, pressed since last consume, and released since last consume. `lock bts` and `lock btr` make state transitions and edge consumption atomic. Redundant down/up notifications do not create duplicate edges. Key code zero is reserved as unbound. State reset clears each word through atomic exchanges.

The Assembly registry owns module IDs, registration state, enabled-state bits, and logical keybinds. It does not load arbitrary code. Java retains module objects and invokes lifecycle, tick, and HUD callbacks because those callbacks consume Minecraft/Fabric JVM objects.

## JVM bridge

The Java facade is `bridge/java/src/main/java/org/kerynth/core/NativeCore.java`. It declares static native methods and loads the native library from an explicit path when the Fabric bootstrap supplies one, otherwise through the normal JVM library path.

The standalone Java smoke test verifies native loading, unsigned arithmetic, concurrent module-state updates, keybind lookup, event FIFO order, wraparound, overflow accounting, concurrent event producers, and concurrent input transitions. Linux and Windows use separate Assembly shims matching their platform ABIs.

## Minecraft integration

The first game integration target is Fabric for Minecraft 1.21.11 / Java 21. The client entry point loads the native runtime, checks ABI compatibility, registers J and Right Shift key mappings, and dispatches through the module manager.

## Client module manager

The client-side Java module contract is in `src/client/java/org/kerynth/fabric/module/KerynthModule.java`. Implementations have a fixed ID, name, and lifecycle callbacks:

- Initialize.
- Enable and disable.
- Native event dispatch.
- Client tick.
- HUD render.
- Shutdown.

The manager keeps only Minecraft-facing module instances in Java. Registration, enabled-state bits, and keybind storage/lookup are owned by the Assembly core. Fabric key mappings supply logical key values, update the Assembly input state on press/release transitions, and post both records to the native queue; the module manager drains the queue on the client thread and dispatches callbacks to registered module objects. A module that throws during tick or HUD rendering is disabled and logged.

Module settings are stored in `config/kerynth/modules.properties`. The file uses Java Properties and is saved through a temporary file followed by an atomic replace where the filesystem supports it. Enabled state is not overwritten during normal client shutdown, so user preferences survive restarts.

## ClickGUI

The first GUI is `src/client/java/org/kerynth/fabric/gui/ClickGuiScreen.java`. It displays registered module buttons with ON/OFF state, routes button activation through the module manager, and does not pause the game. Right Shift opens it. The current implementation has one module, Native Status HUD.

The GUI is intentionally small. Search, categories, settings panels, keybind editing, profile controls, and draggable HUD positioning are not implemented.

## Module contract principles

The future module ABI must define:

- ABI version and compatibility policy.
- Explicit initialization and shutdown.
- Ownership of memory and handles.
- Error reporting without process termination.
- Thread-affinity rules for game/render callbacks.
- Capability declarations and permission boundaries.
