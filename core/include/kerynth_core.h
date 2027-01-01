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

#define KERYNTH_CORE_ABI_VERSION 0x00010000u
#define KERYNTH_CORE_FEATURE_INTEGER64 0x00000001u

typedef enum kerynth_compare_result {
    KERYNTH_COMPARE_LESS = -1,
    KERYNTH_COMPARE_EQUAL = 0,
    KERYNTH_COMPARE_GREATER = 1
} kerynth_compare_result;

KERYNTH_API uint32_t kerynth_core_abi_version(void);
KERYNTH_API uint32_t kerynth_core_feature_flags(void);
KERYNTH_API uint64_t kerynth_core_add_u64(uint64_t left, uint64_t right);
KERYNTH_API uint64_t kerynth_core_sub_u64(uint64_t left, uint64_t right);
KERYNTH_API uint64_t kerynth_core_mul_u64(uint64_t left, uint64_t right);
KERYNTH_API int32_t kerynth_core_compare_u64(uint64_t left, uint64_t right);

#ifdef __cplusplus
}
#endif

#endif
