# Windows x86-64 ABI

This document describes the Windows x64 backend. The Windows backend is separate from the Linux System V implementation; the two object formats and calling conventions are not interchangeable.

## Calling convention

The backend uses the Microsoft x64 ABI:

| Purpose | Register |
| --- | --- |
| First integer/pointer argument | RCX |
| Second integer/pointer argument | RDX |
| Third integer/pointer argument | R8 |
| Fourth integer/pointer argument | R9 |
| Integer return value | RAX / EAX |
| Volatile general registers | RAX, RCX, RDX, R8–R11 |
| Nonvolatile general registers | RBX, RBP, RDI, RSI, R12–R15 |

Callers reserve 32 bytes of shadow space for callees. The JNI module-state query wrapper reserves shadow space and aligned local storage before calling the native core. The core itself does not call system APIs or use the C runtime.

## Object and library format

- NASM output format: `win64` (COFF x86-64).
- Linker: MinGW-w64 x86-64 GNU linker.
- Output: PE32+ dynamic-link library (`kerynth_core.dll`).
- Exports: declared explicitly in `core/bridge/jni/win64/kerynth_core.def`.

## JNI argument mapping

For static native methods, JNI supplies `JNIEnv*` in RCX and `jclass` in RDX. Java arguments follow in R8/R9 and then stack slots.

The JNI shims translate those arguments to the core's Microsoft x64 ABI. The methods and semantics are identical to the Linux bridge. The Windows test workflow loads the DLL in a Windows JVM and runs the shared Java smoke tests.

## Current scope

This backend targets Windows x86-64 only. It does not imply support for Windows x86-32 or ARM64. A Windows target is considered verified only after its DLL build, exported-symbol check, and Java runtime tests pass on Windows CI.
