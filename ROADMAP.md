# Roadmap

This roadmap describes intended work, not existing capabilities. A milestone is complete only after its implementation and tests are merged.

## Milestone 0 — repository foundation

- [x] Define project scope and current implementation status.
- [x] Add an Assembly-first native-core API.
- [x] Add an atomic 64-slot module-enabled state mask.
- [x] Add a Linux x86-64 System V build.
- [x] Add native-core tests and CI.
- [ ] Add release/versioning policy.

## Milestone 1 — native core hardening

- [x] Add ABI version checks and structured status returns for invalid module arguments.
- [x] Add deterministic property-style tests for arithmetic edge cases.
- [x] Add symbol/export inspection to CI.
- [ ] Define full module ABI and ownership/lifetime rules.
- [ ] Add reproducible build metadata.

## Milestone 2 — JVM integration research

- [ ] Compare a supported mod-loader bridge with a native JVMTI-agent approach.
- [ ] Select the least fragile integration point for the intended Minecraft versions.
- [ ] Document the exact Java/JVM requirements.
- [ ] Build a minimal launch-and-load proof of concept before implementing visuals.

## Milestone 3 — first in-game vertical slice

- [ ] Load Kerynth in a supported Minecraft test environment.
- [ ] Display one harmless diagnostic HUD element.
- [ ] Add runtime enable/disable and clean shutdown.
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
- [ ] x86-32 and ARM32 feasibility checks against currently supported JVMs and Minecraft versions.

## Milestone 6 — packaging

- [ ] Flatpak manifest after the client has a runnable entry point.
- [ ] Debian package.
- [ ] RPM package.
- [ ] Arch package/PKGBUILD.
- [ ] Gentoo ebuild.
- [ ] Native BSD packages and macOS/Windows installers.
