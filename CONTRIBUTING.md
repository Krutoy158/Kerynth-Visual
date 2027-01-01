# Contributing

Kerynth is an Assembly-first open-source project. Contributions should keep the native core small, auditable, and independent from platform-specific code where possible.

## Before opening a pull request

1. Read `README.md`, `docs/ARCHITECTURE.md`, and `ROADMAP.md`.
2. Keep implementation claims aligned with what has actually been built and tested.
3. Add or update tests for observable behavior.
4. Run `make native-test` for the NASM-native test runner, `make python-test` for the independent ctypes cross-checks, and `make test` for the complete native/JNI validation suite when the required tools are available.
5. Do not add telemetry, hidden network behavior, anti-cheat bypasses, or paid-only functionality.

## Assembly conventions

- Use NASM syntax for NASM backends.
- Keep architecture-specific code under `core/arch/<architecture>/<abi>/`.
- Keep platform-specific system calls and loader details out of architecture-neutral interfaces.
- Document register inputs, outputs, clobbers, and return semantics in the API contract, not as long comments in the assembly source.
- Avoid relying on undocumented game internals.

## Scope

Large platform additions should include a build path and a test that runs on the target platform or a clearly marked cross-compilation check. A file existing in the tree does not establish platform support.
