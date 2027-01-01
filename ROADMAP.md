# Roadmap

A milestone is complete only after its implementation and tests are merged.

## Milestone 0 — repository foundation

- [x] Define project scope and status.
- [x] Add Assembly-first native core.
- [x] Add atomic 64-slot module-state mask.
- [x] Add atomic 64-slot logical keybind storage and lookup.
- [x] Add Linux x86-64 System V core and JNI bridge.
- [x] Add Windows x86-64 Microsoft ABI core and JNI bridge.
- [x] Add native-core tests and Linux CI.
- [x] Add JVM-to-Assembly JNI smoke tests.
- [ ] Complete Windows Java runtime test and export-validation pipeline.

## Milestone 1 — native core hardening

- [x] Add ABI version and status reporting for invalid module arguments.
- [x] Add deterministic randomized arithmetic tests.
- [x] Add concurrency tests for module state and keybind storage.
- [x] Add exported-symbol inspection for Linux.
- [ ] Confirm Windows runtime tests remain green on each change.
- [ ] Define full module ABI and ownership/lifetime rules.
- [ ] Add reproducible build metadata.

## Milestone 2 — Minecraft integration

- [x] Add Fabric 1.21.11 client entry point.
- [x] Add native library extraction and ABI/feature checks.
- [x] Add a diagnostic HUD element.
- [x] Add a key mapping to toggle the diagnostic HUD module state.
- [ ] Verify packaged Linux and Windows JARs in real Minecraft installations.
- [ ] Connect configurable Fabric key mappings to the native logical keybind table.
- [x] Add clean startup/shutdown handling.

## Milestone 3 — first in-game vertical slice

- [x] Compile the Fabric mod for Minecraft 1.21.11 / Java 21 in CI.
- [ ] Verify the diagnostic HUD in a real Minecraft client.
- [x] Add runtime module lifecycle callbacks.

## Milestone 4 — user-facing client

- [ ] HUD configuration.
- [ ] ClickGUI and keybind management.
- [ ] Profile import/export.
- [ ] Explicitly permitted visual modules.
- [ ] Performance measurements on low-end hardware.

## Milestone 5 — platform expansion

- [ ] Linux ARM64.
- [x] Windows x86-64 native backend.
- [ ] macOS ARM64 and x86-64.
- [ ] FreeBSD x86-64.
- [ ] OpenBSD and NetBSD targets.
- [ ] x86-32 and ARM32 feasibility checks against supported JVMs and Minecraft versions.

## Milestone 6 — packaging

- [ ] Flatpak manifest after a runnable client entry point exists.
- [ ] Debian package.
- [ ] RPM package.
- [ ] Arch package/PKGBUILD.
- [ ] Gentoo ebuild.
- [ ] Native BSD packages and macOS/Windows installers.
