import ctypes
import pathlib
import random
import sys
import threading


MASK64 = (1 << 64) - 1
MODULE_COUNT = 64
MAX_KEYCODE = 0xFFFF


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
    library.kerynth_core_module_set_enabled.argtypes = (ctypes.c_uint32, ctypes.c_uint32)
    library.kerynth_core_module_set_enabled.restype = ctypes.c_int32
    library.kerynth_core_module_get_enabled.argtypes = (ctypes.c_uint32, ctypes.POINTER(ctypes.c_uint32))
    library.kerynth_core_module_get_enabled.restype = ctypes.c_int32
    library.kerynth_core_module_get_enabled_mask.restype = ctypes.c_uint64
    library.kerynth_core_module_reset.restype = None
    library.kerynth_core_module_set_keybind.argtypes = (ctypes.c_uint32, ctypes.c_uint32)
    library.kerynth_core_module_set_keybind.restype = ctypes.c_int32
    library.kerynth_core_module_get_keybind.argtypes = (ctypes.c_uint32,)
    library.kerynth_core_module_get_keybind.restype = ctypes.c_int32
    library.kerynth_core_module_find_keybind.argtypes = (ctypes.c_uint32,)
    library.kerynth_core_module_find_keybind.restype = ctypes.c_int32
    library.kerynth_core_module_register.argtypes = (ctypes.c_uint32,)
    library.kerynth_core_module_register.restype = ctypes.c_int32
    library.kerynth_core_module_unregister.argtypes = (ctypes.c_uint32,)
    library.kerynth_core_module_unregister.restype = ctypes.c_int32
    library.kerynth_core_module_is_registered.argtypes = (ctypes.c_uint32,)
    library.kerynth_core_module_is_registered.restype = ctypes.c_uint32
    library.kerynth_core_module_get_registered_mask.restype = ctypes.c_uint64
    library.kerynth_core_event_push.argtypes = (ctypes.c_uint32, ctypes.c_uint32, ctypes.c_uint32)
    library.kerynth_core_event_push.restype = ctypes.c_int32
    library.kerynth_core_event_pop.restype = ctypes.c_uint64
    library.kerynth_core_event_count.restype = ctypes.c_uint32
    library.kerynth_core_event_dropped.restype = ctypes.c_uint32
    library.kerynth_core_event_reset.restype = None
    return library


def test_arithmetic(core: ctypes.CDLL) -> None:
    assert core.kerynth_core_abi_version() == 0x00030000
    assert core.kerynth_core_feature_flags() == 0x0000001f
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
    for _ in range(4096):
        left = generator.getrandbits(64)
        right = generator.getrandbits(64)
        expected_compare = (left > right) - (left < right)
        assert core.kerynth_core_add_u64(left, right) == (left + right) & MASK64
        assert core.kerynth_core_sub_u64(left, right) == (left - right) & MASK64
        assert core.kerynth_core_mul_u64(left, right) == (left * right) & MASK64
        assert core.kerynth_core_compare_u64(left, right) == expected_compare


def test_module_mask(core: ctypes.CDLL) -> None:
    core.kerynth_core_module_reset()
    assert core.kerynth_core_module_get_enabled_mask() == 0

    enabled = ctypes.c_uint32(99)
    assert core.kerynth_core_module_get_enabled(0, ctypes.byref(enabled)) == 0
    assert enabled.value == 0
    assert core.kerynth_core_module_set_enabled(0, 1) == 0
    assert core.kerynth_core_module_get_enabled(0, ctypes.byref(enabled)) == 0
    assert enabled.value == 1
    assert core.kerynth_core_module_set_enabled(0, 0) == 0
    assert core.kerynth_core_module_get_enabled(0, ctypes.byref(enabled)) == 0
    assert enabled.value == 0

    assert core.kerynth_core_module_set_enabled(63, 7) == 0
    assert core.kerynth_core_module_get_enabled(63, ctypes.byref(enabled)) == 0
    assert enabled.value == 1
    assert core.kerynth_core_module_set_enabled(64, 1) == -1
    assert core.kerynth_core_module_get_enabled(64, ctypes.byref(enabled)) == -1
    assert core.kerynth_core_module_get_enabled(0, None) == -1

    core.kerynth_core_module_reset()
    workers = [
        threading.Thread(target=core.kerynth_core_module_set_enabled, args=(module_id, 1))
        for module_id in range(MODULE_COUNT)
    ]
    for worker in workers:
        worker.start()
    for worker in workers:
        worker.join()
    assert core.kerynth_core_module_get_enabled_mask() == MASK64

    workers = [
        threading.Thread(target=core.kerynth_core_module_set_enabled, args=(module_id, 0))
        for module_id in range(MODULE_COUNT)
    ]
    for worker in workers:
        worker.start()
    for worker in workers:
        worker.join()
    assert core.kerynth_core_module_get_enabled_mask() == 0
    core.kerynth_core_module_reset()


def test_native_registry(core: ctypes.CDLL) -> None:
    core.kerynth_core_module_reset()
    assert core.kerynth_core_module_get_registered_mask() == 0
    assert core.kerynth_core_module_register(0) == 0
    assert core.kerynth_core_module_register(63) == 0
    assert core.kerynth_core_module_register(0) == -2
    assert core.kerynth_core_module_is_registered(0) == 1
    assert core.kerynth_core_module_is_registered(63) == 1
    assert core.kerynth_core_module_get_registered_mask() == (1 << 63) | 1
    assert core.kerynth_core_module_register(64) == -1
    assert core.kerynth_core_module_set_enabled(0, 1) == 0
    assert core.kerynth_core_module_set_keybind(0, 87) == 0
    assert core.kerynth_core_module_unregister(1) == -2
    assert core.kerynth_core_module_unregister(0) == 0
    assert core.kerynth_core_module_is_registered(0) == 0
    enabled = ctypes.c_uint32()
    assert core.kerynth_core_module_get_enabled(0, ctypes.byref(enabled)) == 0
    assert enabled.value == 0
    assert core.kerynth_core_module_get_keybind(0) == 0
    assert core.kerynth_core_module_get_registered_mask() == (1 << 63)
    assert core.kerynth_core_module_unregister(63) == 0
    assert core.kerynth_core_module_get_registered_mask() == 0
    assert core.kerynth_core_module_set_keybind(7, 55) == 0
    core.kerynth_core_module_reset()
    assert core.kerynth_core_module_get_keybind(7) == 0


def test_event_queue(core: ctypes.CDLL) -> None:
    core.kerynth_core_event_reset()
    assert core.kerynth_core_event_count() == 0
    assert core.kerynth_core_event_dropped() == 0
    assert core.kerynth_core_event_push(0, 1, 1) == -1
    assert core.kerynth_core_event_push(1, 0x10000, 1) == -1

    for index in range(256):
        assert core.kerynth_core_event_push(1, index, index * 3) == 0
    assert core.kerynth_core_event_count() == 256
    assert core.kerynth_core_event_push(2, 7, 9) == -2
    assert core.kerynth_core_event_dropped() == 1

    for index in range(256):
        event = core.kerynth_core_event_pop()
        assert event >> 48 == 1
        assert (event >> 32) & 0xffff == index
        assert event & 0xffffffff == index * 3
    assert core.kerynth_core_event_pop() == 0
    assert core.kerynth_core_event_count() == 0

    for index in range(192):
        assert core.kerynth_core_event_push(2, index, (-index) & 0xffffffff) == 0
    for index in range(128):
        event = core.kerynth_core_event_pop()
        assert (event >> 32) & 0xffff == index
    for index in range(128):
        assert core.kerynth_core_event_push(0x8000, index, index + 1000) == 0
    for index in range(128, 192):
        event = core.kerynth_core_event_pop()
        assert event >> 48 == 2
        assert (event >> 32) & 0xffff == index
    for index in range(128):
        event = core.kerynth_core_event_pop()
        assert event >> 48 == 0x8000
        assert (event >> 32) & 0xffff == index
        assert event & 0xffffffff == index + 1000
    assert core.kerynth_core_event_count() == 0

    core.kerynth_core_event_reset()
    workers = [
        threading.Thread(target=core.kerynth_core_event_push, args=(0x8000, index, index + 10))
        for index in range(64)
    ]
    for worker in workers:
        worker.start()
    for worker in workers:
        worker.join()
    assert core.kerynth_core_event_count() == 64
    seen = set()
    for _ in range(64):
        event = core.kerynth_core_event_pop()
        event_type = event >> 48
        event_code = (event >> 32) & 0xffff
        event_value = event & 0xffffffff
        assert event_type == 0x8000
        assert event_code not in seen
        assert event_value == event_code + 10
        seen.add(event_code)
    assert seen == set(range(64))
    core.kerynth_core_event_reset()
    assert core.kerynth_core_event_dropped() == 0


def test_module_keybinds(core: ctypes.CDLL) -> None:
    for module_id in range(MODULE_COUNT):
        assert core.kerynth_core_module_set_keybind(module_id, 0) == 0

    assert core.kerynth_core_module_set_keybind(0, 87) == 0
    assert core.kerynth_core_module_set_keybind(1, 88) == 0
    assert core.kerynth_core_module_get_keybind(0) == 87
    assert core.kerynth_core_module_find_keybind(87) == 0
    assert core.kerynth_core_module_find_keybind(88) == 1

    assert core.kerynth_core_module_set_keybind(2, 87) == 0
    assert core.kerynth_core_module_find_keybind(87) == 0
    assert core.kerynth_core_module_set_keybind(0, 0) == 0
    assert core.kerynth_core_module_find_keybind(87) == 2
    assert core.kerynth_core_module_find_keybind(0) == -1

    assert core.kerynth_core_module_set_keybind(64, 1) == -1
    assert core.kerynth_core_module_set_keybind(0, MAX_KEYCODE + 1) == -1
    assert core.kerynth_core_module_get_keybind(64) == -1
    assert core.kerynth_core_module_find_keybind(MAX_KEYCODE + 1) == -1

    workers = [
        threading.Thread(target=core.kerynth_core_module_set_keybind, args=(module_id, 0x100 + module_id))
        for module_id in range(MODULE_COUNT)
    ]
    for worker in workers:
        worker.start()
    for worker in workers:
        worker.join()

    for module_id in range(MODULE_COUNT):
        keycode = 0x100 + module_id
        assert core.kerynth_core_module_get_keybind(module_id) == keycode
        assert core.kerynth_core_module_find_keybind(keycode) == module_id


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: python3 tests/test_core.py <path-to-shared-library>")

    core = load_library(pathlib.Path(sys.argv[1]))
    test_arithmetic(core)
    test_module_mask(core)
    test_native_registry(core)
    test_event_queue(core)
    test_module_keybinds(core)
    print("Kerynth native core tests passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
