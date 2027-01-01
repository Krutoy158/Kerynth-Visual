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

All current functions use only caller-saved registers. They do not allocate memory, access global mutable state, make system calls, or modify the stack.

## Exported functions

| Function | Inputs | Result |
| --- | --- | --- |
| `kerynth_core_abi_version` | None | `0x00010000` in `EAX` |
| `kerynth_core_feature_flags` | None | Bit 0 set for unsigned 64-bit integer operations |
| `kerynth_core_add_u64` | `RDI`, `RSI` | `(left + right) mod 2^64` in `RAX` |
| `kerynth_core_sub_u64` | `RDI`, `RSI` | `(left - right) mod 2^64` in `RAX` |
| `kerynth_core_mul_u64` | `RDI`, `RSI` | Low 64 bits of the unsigned product in `RAX` |
| `kerynth_core_compare_u64` | `RDI`, `RSI` | `-1`, `0`, or `1` in `EAX`, using unsigned comparison |

No function reports errors because these operations have no invalid input domain. Future APIs that can fail must return explicit status values and must not terminate the host process.

## Compatibility

The ABI version is independent of the product version. Changes that break function signatures, register contracts, or semantics require an ABI version change. New optional functions or feature groups must be discoverable through the feature flags or a future capability-query API.
