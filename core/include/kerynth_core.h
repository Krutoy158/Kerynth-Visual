#ifndef KERYNTH_CORE_H
#define KERYNTH_CORE_H

#include <stdint.h>

#if defined(_WIN32) && defined(KERYNTH_BUILD_SHARED)
#define KERYNTH_API __declspec(dllexport)
#elif defined(_WIN32)
#define KERYNTH_API __declspec(dllimport)
#elif defined(__GNUC__) || defined(__clang__)
#define KERYNTH_API __attribute__((visibility("default")))
#else
#define KERYNTH_API
#endif

#ifdef __cplusplus
extern "C" {
#endif

#define KERYNTH_CORE_ABI_VERSION 0x00040000u
#define KERYNTH_CORE_FEATURE_INTEGER64 0x00000001u
#define KERYNTH_CORE_FEATURE_MODULE_MASK 0x00000002u
#define KERYNTH_CORE_FEATURE_MODULE_KEYBINDS 0x00000004u
#define KERYNTH_CORE_FEATURE_MODULE_REGISTRY 0x00000008u
#define KERYNTH_CORE_FEATURE_EVENT_QUEUE 0x00000010u
#define KERYNTH_CORE_FEATURE_INPUT_STATE 0x00000020u
#define KERYNTH_CORE_MAX_MODULES 64u
#define KERYNTH_CORE_EVENT_CAPACITY 256u
#define KERYNTH_CORE_EVENT_NONE 0u
#define KERYNTH_CORE_EVENT_KEY_DOWN 1u
#define KERYNTH_CORE_EVENT_KEY_UP 2u
#define KERYNTH_CORE_EVENT_CUSTOM 0x8000u
#define KERYNTH_CORE_INPUT_KEY_COUNT 65536u
#define KERYNTH_CORE_MAX_KEYCODE 0xffffu
#define KERYNTH_CORE_KEY_UNBOUND 0u

typedef enum kerynth_compare_result {
    KERYNTH_COMPARE_LESS = -1,
    KERYNTH_COMPARE_EQUAL = 0,
    KERYNTH_COMPARE_GREATER = 1
} kerynth_compare_result;

typedef enum kerynth_core_status {
    KERYNTH_CORE_STATUS_OK = 0,
    KERYNTH_CORE_STATUS_INVALID_ARGUMENT = -1
} kerynth_core_status;

KERYNTH_API uint32_t kerynth_core_abi_version(void);
KERYNTH_API uint32_t kerynth_core_feature_flags(void);
KERYNTH_API uint64_t kerynth_core_add_u64(uint64_t left, uint64_t right);
KERYNTH_API uint64_t kerynth_core_sub_u64(uint64_t left, uint64_t right);
KERYNTH_API uint64_t kerynth_core_mul_u64(uint64_t left, uint64_t right);
KERYNTH_API int32_t kerynth_core_compare_u64(uint64_t left, uint64_t right);
KERYNTH_API int32_t kerynth_core_module_set_enabled(uint32_t module_id, uint32_t enabled);
KERYNTH_API int32_t kerynth_core_module_get_enabled(uint32_t module_id, uint32_t *enabled);
KERYNTH_API uint64_t kerynth_core_module_get_enabled_mask(void);
KERYNTH_API void kerynth_core_module_reset(void);
KERYNTH_API int32_t kerynth_core_module_set_keybind(uint32_t module_id, uint32_t keycode);
KERYNTH_API int32_t kerynth_core_module_get_keybind(uint32_t module_id);
KERYNTH_API int32_t kerynth_core_module_find_keybind(uint32_t keycode);
KERYNTH_API int32_t kerynth_core_module_register(uint32_t module_id);
KERYNTH_API int32_t kerynth_core_module_unregister(uint32_t module_id);
KERYNTH_API uint32_t kerynth_core_module_is_registered(uint32_t module_id);
KERYNTH_API uint64_t kerynth_core_module_get_registered_mask(void);
KERYNTH_API int32_t kerynth_core_event_push(uint32_t type, uint32_t code, uint32_t value);
KERYNTH_API uint64_t kerynth_core_event_pop(void);
KERYNTH_API uint32_t kerynth_core_event_count(void);
KERYNTH_API uint32_t kerynth_core_event_dropped(void);
KERYNTH_API void kerynth_core_event_reset(void);
KERYNTH_API int32_t kerynth_core_input_key_down(uint32_t keycode);
KERYNTH_API int32_t kerynth_core_input_key_up(uint32_t keycode);
KERYNTH_API int32_t kerynth_core_input_is_down(uint32_t keycode);
KERYNTH_API int32_t kerynth_core_input_consume_pressed(uint32_t keycode);
KERYNTH_API int32_t kerynth_core_input_consume_released(uint32_t keycode);
KERYNTH_API void kerynth_core_input_reset(void);

#ifdef __cplusplus
}
#endif

#endif
