import ctypes
import pathlib
import random
import sys


MASK64 = (1 << 64) - 1


def load_library(path: pathlib.Path) -> ctypes.CDLL:
    if not path.is_file():
        raise FileNotFoundError(f"Native library not found: {path}")
    library = ctypes.CDLL(str(path))
    library.kerynth_core_abi_version.restype = ctypes.c_uint32
    library.kerynth_core_feature_flags.restype = ctypes.c_uint32
    library.kerynth_core_add_u64.argtypes = (ctypes.c_uint64, ctypes.c_uint64)
    library.kerynth_core_add_u64.restype = ctypes.c_uint64
    library.kerynth_core_sub_u64.argtypes = (ctypes.c_uint64, ctypes.c_uint64)
    library.kerynth_core_sub_u64.restype = ctypes.c_uint64
    library.kerynth_core_mul_u64.argtypes = (ctypes.c_uint64, ctypes.c_uint64)
    library.kerynth_core_mul_u64.restype = ctypes.c_uint64
    library.kerynth_core_compare_u64.argtypes = (ctypes.c_uint64, ctypes.c_uint64)
    library.kerynth_core_compare_u64.restype = ctypes.c_int32
    return library


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: python3 tests/test_core.py <path-to-shared-library>")

    core = load_library(pathlib.Path(sys.argv[1]))

    assert core.kerynth_core_abi_version() == 0x00010000
    assert core.kerynth_core_feature_flags() == 0x00000001
    assert core.kerynth_core_add_u64(2, 3) == 5
    assert core.kerynth_core_add_u64(MASK64, 1) == 0
    assert core.kerynth_core_sub_u64(7, 2) == 5
    assert core.kerynth_core_sub_u64(0, 1) == MASK64
    assert core.kerynth_core_mul_u64(6, 7) == 42
    assert core.kerynth_core_mul_u64(MASK64, 2) == MASK64 - 1
    assert core.kerynth_core_compare_u64(1, 2) == -1
    assert core.kerynth_core_compare_u64(2, 2) == 0
    assert core.kerynth_core_compare_u64(3, 2) == 1
    assert core.kerynth_core_compare_u64(0, MASK64) == -1
    assert core.kerynth_core_compare_u64(MASK64, 0) == 1

    generator = random.Random(0x4B455259)
    for _ in range(2048):
        left = generator.getrandbits(64)
        right = generator.getrandbits(64)
        expected_compare = (left > right) - (left < right)
        assert core.kerynth_core_add_u64(left, right) == (left + right) & MASK64
        assert core.kerynth_core_sub_u64(left, right) == (left - right) & MASK64
        assert core.kerynth_core_mul_u64(left, right) == (left * right) & MASK64
        assert core.kerynth_core_compare_u64(left, right) == expected_compare

    print("Kerynth native core tests passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
