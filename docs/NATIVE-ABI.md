# Native core ABI — Linux x86-64 System V

This document describes the first native ABI implementation. It does not define the future Windows, macOS, BSD, x86-32, or ARM interfaces.

## Calling convention

The implementation follows the System V AMD64 ABI:

| Purpose | Register |
| --- | --- |
| First integer/pointer argument | `RDI` |
| Second integer/pointer argument | `RSI` |
| Integer return value | `RAX` / `EAX` |
| Caller-saved general registers | `RAX`, `RCX`, `RDX`, `RSI`, `RDI`, `R8`–`R11` |
| Callee-saved general registers | `RBX`, `RBP`, `R12`–`R15` |

All current functions use only caller-saved registers. They do not allocate memory, access system services, or modify the stack. The module-state functions operate on one aligned 64-bit word in the native library's BSS segment.

## Exported functions

| Function | Inputs | Result |
| --- | --- | --- |
| `kerynth_core_abi_version` | None | `0x00010000` in `EAX` |
| `kerynth_core_feature_flags` | None | Bits 0 and 1 set |
| `kerynth_core_add_u64` | `RDI`, `RSI` | `(left + right) mod 2^64` in `RAX` |
| `kerynth_core_sub_u64` | `RDI`, `RSI` | `(left - right) mod 2^64` in `RAX` |
| `kerynth_core_mul_u64` | `RDI`, `RSI` | Low 64 bits of the unsigned product in `RAX` |
| `kerynth_core_compare_u64` | `RDI`, `RSI` | `-1`, `0`, or `1` in `EAX`, using unsigned comparison |
| `kerynth_core_module_set_enabled` | Module ID in `EDI`, enabled value in `ESI` | Status in `EAX`; atomically sets or clears one bit |
| `kerynth_core_module_get_enabled` | Module ID in `EDI`, output pointer in `RSI` | Status in `EAX`; writes 0 or 1 to the output |
| `kerynth_core_module_get_enabled_mask` | None | Current 64-bit mask in `RAX` |
| `kerynth_core_module_reset` | None | Atomically clears the mask |

Module IDs are limited to 0–63. Any nonzero enabled value means enabled. Status values are `0` for success and `-1` for an invalid module ID or null output pointer.

Set/clear operations use locked bit-test instructions. Reset uses an atomic exchange. The full mask is read as one aligned 64-bit value. Individual reads are snapshots and may observe either side of a concurrent update.

The module mask is not a module registry: it does not load modules, allocate module records, call lifecycle functions, or interact with Minecraft.

## Compatibility

The ABI version is independent of the product version. Changes that break function signatures, register contracts, or semantics require an ABI version change. New optional functions or feature groups must be discoverable through the feature flags or a future capability-query API.
