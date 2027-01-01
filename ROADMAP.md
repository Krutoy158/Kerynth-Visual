# Roadmap

A milestone is complete only after its implementation and tests are merged.

## Milestone 0 — repository foundation

- [x] Define project scope and status.
- [x] Add Assembly-first native core.
- [x] Add atomic 64-slot module-state mask.
- [x] Add atomic 64-slot logical keybind storage and lookup.
- [x] Add Linux x86-64 System V build.
- [x] Add native-core tests and CI.
- [x] Add JVM-to-Assembly JNI bridge with standalone Java tests.

## Milestone 1 — native core hardening

- [x] Add ABI version and status reporting for invalid module arguments.
- [x] Add deterministic randomized arithmetic tests.
- [x] Add concurrency tests for module state and keybind storage.
- [x] Add exported-symbol inspection to CI.
- [x] Verify JNI library loading and calls from Java 17.
- [ ] Define full module ABI and ownership/lifetime rules.
- [ ] Add reproducible build metadata.

## Milestone 2 — Minecraft integration

- [ ] Select a supported mod loader and exact Minecraft version range.
- [ ] Add a loader-facing entry point.
- [ ] Load the native library through the supported client lifecycle.
- [ ] Connect platform keyboard events to logical key codes.
- [ ] Add clean startup/shutdown handling.
- [ ] Verify the first in-game diagnostic callback.

## Milestone 3 — first in-game vertical slice

- [ ] Display one harmless diagnostic HUD element.
- [ ] Add runtime enable/disable through the native module-state API.
- [ ] Add integration tests for the supported game version.

## Milestone 4 — user-facing client

- [ ] HUD configuration.
- [ ] ClickGUI and keybind management.
- [ ] Profile import/export.
- [ ] Explicitly permitted visual modules.
- [ ] Performance measurements on low-end hardware.

## Milestone 5 — platform expansion

- [ ] Linux ARM64.
- [ ] Windows x86-64.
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
