# Module lifecycle

The client-side module manager owns registered modules for one Minecraft client session. Module IDs are stable integers in the range 0–63 and map to the native core's 64-bit enabled-state mask.

## Callback order

A module is registered in this order:

1. Validate its ID and reject duplicate registrations.
2. Ensure its native enabled bit is clear.
3. Call `onInitialize()`.
4. Add the module to the manager only after successful initialization.

If initialization fails, the manager calls `onShutdown()` as best-effort cleanup and preserves the original exception. A failed module is not added to the registry.

Enabling a module sets its native state before calling `onEnable()`. If enabling fails, the manager clears the native state, calls `onDisable()` as best-effort rollback, and rethrows the original failure. Disabling clears the native state before calling `onDisable()`, so a failing disable callback cannot leave the module marked as enabled.

## Runtime callbacks

The Fabric client tick callback invokes `onClientTick()` for enabled modules. The HUD callback invokes `onHudRender()` for enabled modules. A module that throws a `RuntimeException` in either callback is logged and disabled so that one faulty module does not repeatedly break the client callback.

Module callbacks run on the Minecraft client thread. Implementations must not block that thread with file, network, or long-running computation. Background work must return results to the client thread before touching Minecraft client or rendering objects.

## Shutdown

On client stopping, the manager disables enabled modules and calls `onShutdown()` for every registered module. Shutdown is idempotent. Once shut down, the manager rejects registration, state changes, ticking, and rendering.

## Current limitations

- Modules are registered statically by the client entry point.
- There is no dynamic module discovery or external plugin loading.
- There is no settings schema or profile persistence.
- Native keybind storage exists, but configurable Fabric key mappings are not yet connected to it.
- Module lifecycle callbacks are Java-side; the native core stores state and keybind primitives only.
