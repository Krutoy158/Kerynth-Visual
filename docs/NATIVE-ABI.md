# Native ABI — Linux x86-64 System V

This document describes the implemented Linux x86-64 ABI. It does not define future Windows, macOS, BSD, x86-32, or ARM interfaces.

## Calling convention

The core follows System V AMD64:

| Purpose | Register |
| --- | --- |
| First integer/pointer argument | RDI |
| Second integer/pointer argument | RSI |
| Third integer/pointer argument | RDX |
| Fourth integer/pointer argument | RCX |
| Integer return value | RAX / EAX |
| Caller-saved general registers | RAX, RCX, RDX, RSI, RDI, R8–R11 |
| Callee-saved general registers | RBX, RBP, R12–R15 |

## Core functions

| Function | Inputs | Result |
| --- | --- | --- |
| kerynth_core_abi_version | None | 0x00010000 |
| kerynth_core_feature_flags | None | Bits 0–2 set |
| kerynth_core_add_u64 | RDI, RSI | Low 64 bits of sum |
| kerynth_core_sub_u64 | RDI, RSI | Difference modulo 2^64 |
| kerynth_core_mul_u64 | RDI, RSI | Low 64 bits of product |
| kerynth_core_compare_u64 | RDI, RSI | Unsigned comparison: -1, 0, 1 |
| kerynth_core_module_set_enabled | ID in EDI, state in ESI | 0 success, -1 invalid ID |
| kerynth_core_module_get_enabled | ID in EDI, output pointer in RSI | 0 success, -1 invalid input |
| kerynth_core_module_get_enabled_mask | None | 64-bit state snapshot |
| kerynth_core_module_reset | None | Atomically clears all slots |
| kerynth_core_module_set_keybind | ID in EDI, key code in ESI | 0 success, -1 invalid ID or key code |
| kerynth_core_module_get_keybind | ID in EDI | Key code, or -1 for invalid ID |
| kerynth_core_module_find_keybind | Key code in EDI | Lowest matching module ID, or -1 |

Module IDs are 0–63. Any nonzero enabled value means enabled. Logical key codes are opaque 16-bit values; zero is reserved for unbound. Duplicate key codes are allowed and lookup returns the lowest module ID. Keybind writes use aligned atomic 32-bit exchanges.

## JNI bridge

JNI static native functions receive JNIEnv* in RDI, jclass in RSI, then their Java arguments in the next ABI argument registers.

The implemented adapter exposes the following Java methods:

| Java method | Arguments after JNIEnv* and jclass | Return |
| --- | --- | --- |
| abiVersion() | None | int |
| featureFlags() | None | int |
| addU64(long, long) | RDX, RCX | long |
| subU64(long, long) | RDX, RCX | long |
| mulU64(long, long) | RDX, RCX | long |
| compareU64(long, long) | RDX, RCX | int |
| moduleSetEnabled(int, boolean) | EDX, ECX | int |
| moduleIsEnabled(int) | EDX | boolean |
| moduleEnabledMask() | None | long |
| resetModules() | None | void |
| moduleSetKeybind(int, int) | EDX, ECX | int |
| moduleGetKeybind(int) | EDX | int |
| moduleFindByKeybind(int) | EDX | int |

The Java facade and Assembly JNI shims are integration infrastructure. They do not yet provide a Minecraft mod-loader entry point or game callbacks.

## Compatibility

The ABI version is independent of the product version. Changes breaking function signatures, register contracts, or semantics require an ABI version change. Optional functions and feature groups must be discoverable through feature flags or a future capability-query API.
