# Architecture

## Separation of concerns

Kerynth separates five concerns:

1. **CPU backend** — instruction-set-specific implementation (x86-64, x86-32, AArch64, ARM32).
2. **Platform ABI** — calling convention, symbol naming, object format, loader, and OS services.
3. **Native core** — deterministic logic independent from Minecraft classes.
4. **JVM bridge** — native method boundary between Java and the Assembly core.
5. **Minecraft adapter and presentation** — mod-loader lifecycle, HUD, ClickGUI, configuration, and permitted visual features.

An x86-64 Linux build is not automatically an x86-64 Windows build. Calling conventions, object formats, symbol rules, and linkers differ. Linux and BSD ELF targets also need separate validation against their respective environments.

## Current native ABI

The first implementation targets Linux x86-64 using the System V AMD64 ABI and ELF shared objects. Public native declarations are in core/include/kerynth_core.h; implementations are in core/arch/x86_64/sysv/core.asm.

The core provides unsigned 64-bit arithmetic and an atomic 64-bit module-enabled mask. Module IDs are slots 0–63. The mask is not a module registry and does not load or execute code.

## Current JNI bridge

The Java facade is bridge/java/src/main/java/org/kerynth/core/NativeCore.java. It declares static native methods and loads the shared library by the name kerynth_core.

The matching entry points are in core/bridge/jni/linux_x86_64.asm. JNI passes JNIEnv* and jclass before Java method arguments. The Assembly shims adapt those arguments to the native core's System V functions. The shims use PLT-relative transfers for calls to globally visible core symbols, preserving position-independent shared-library linking.

The standalone Java smoke test proves JVM loading, native calls, unsigned arithmetic behavior, and concurrent module-state updates. This is a JVM interoperability test, not a Minecraft integration test.

## Minecraft integration

Minecraft Java Edition executes on a JVM, but a native library does not automatically receive game lifecycle or render callbacks. A supported loader-facing adapter still needs to be selected and implemented.

The next integration step is a minimal supported mod-loader entry point that calls the native library. It should be version-pinned, auditable, and limited to documented client lifecycle/render APIs. No unsupported injection, anti-cheat bypass, or hidden network behavior is part of the design.

## Module contract principles

The future module interface must define:

- ABI version and compatibility policy.
- Explicit initialization and shutdown.
- Ownership of memory and handles.
- Error reporting without process termination.
- Thread-affinity rules for game/render callbacks.
- Capability declarations and permission boundaries.

Modules must not silently bypass server rules or anti-cheat systems. Visual features should operate only where permitted.
