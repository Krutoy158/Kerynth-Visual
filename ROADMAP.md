# Roadmap

A milestone is complete only after its implementation and tests are merged.

## Milestone 0 — repository foundation

- [x] Define project scope and status.
- [x] Add Assembly-first native core.
- [x] Add atomic 64-slot module-state mask.
- [x] Add atomic 64-slot logical keybind storage and lookup.
- [x] Add Linux x86-64 System V core and JNI bridge.
- [x] Add Windows x86-64 Microsoft ABI core and JNI bridge.
- [x] Add a bounded 256-entry Assembly event queue with Linux and Windows JNI entry points.
- [x] Add an Assembly input state engine for down/pressed/released transitions and JNI access.
- [x] Add native ABI tests and Linux CI.
- [x] Add JVM-to-Assembly JNI smoke tests.
- [x] Add Windows DLL export and Windows JVM JNI tests.

## Milestone 1 — native core hardening

- [x] Add ABI version and status reporting for invalid module arguments.
- [x] Add deterministic randomized arithmetic tests.
- [x] Add concurrency tests for module state and keybind storage.
- [x] Add exported-symbol inspection for Linux and Windows.
- [x] Verify Linux and Windows x86-64 JNI loading in CI.
- [ ] Define a versioned third-party native module ABI and ownership/lifetime rules.
- [ ] Add reproducible build metadata.

## Milestone 2 — Minecraft integration

- [x] Add Fabric 1.21.11 client entry point.
- [x] Add native library extraction and ABI/feature checks.
- [x] Add a diagnostic HUD element.
- [x] Add a client key mapping to toggle the HUD module.
- [x] Route key-down and key-up transitions through the native FIFO queue before Java module dispatch.
- [x] Add client module lifecycle, tick, render, and shutdown callbacks.
- [x] Persist module enabled state and keybind configuration.
- [x] Add a minimal ClickGUI module list with runtime toggles.
- [x] Compile the Fabric mod and inspect packaged native libraries in CI.
- [ ] Verify packaged Linux and Windows JARs in real Minecraft installations.

## Milestone 3 — first in-game vertical slice

- [x] Compile the Fabric mod for Minecraft 1.21.11 / Java 21 in CI.
- [x] Include Linux and Windows x86-64 native libraries in the mod JAR.
- [ ] Verify the diagnostic HUD, ClickGUI, and keybind behavior in a real Minecraft client.

## Milestone 4 — user-facing client

- [ ] Searchable module list and module categories.
- [ ] Keybind editor in ClickGUI.
- [ ] Settings panels and configuration validation.
- [ ] Profile import/export.
- [ ] Additional permitted visual modules.
- [ ] Draggable HUD positioning and customization.
- [ ] Performance measurements on low-end hardware.

## Milestone 5 — platform expansion

- [ ] Linux ARM64.
- [x] Windows x86-64 native backend and JVM bridge.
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
