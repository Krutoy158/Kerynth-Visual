#!/bin/sh
set -eu

library=${1:?Usage: sh scripts/check-exports-win.sh <dll>}
exports=$(x86_64-w64-mingw32-objdump -p "$library" | sed -n '/[Ordinal\/Name Pointer] Table/,$p' | sed -n 's/^[[:space:]]*[0-9][0-9]*[[:space:]]*[0-9A-Fa-f][0-9A-Fa-f]*[[:space:]]*//p')

for symbol in \
    kerynth_core_abi_version \
    kerynth_core_feature_flags \
    kerynth_core_add_u64 \
    kerynth_core_sub_u64 \
    kerynth_core_mul_u64 \
    kerynth_core_compare_u64 \
    kerynth_core_module_set_enabled \
    kerynth_core_module_get_enabled \
    kerynth_core_module_get_enabled_mask \
    kerynth_core_module_reset \
    kerynth_core_module_set_keybind \
    kerynth_core_module_get_keybind \
    kerynth_core_module_find_keybind \
    Java_org_kerynth_core_NativeCore_abiVersion \
    Java_org_kerynth_core_NativeCore_featureFlags \
    Java_org_kerynth_core_NativeCore_addU64 \
    Java_org_kerynth_core_NativeCore_subU64 \
    Java_org_kerynth_core_NativeCore_mulU64 \
    Java_org_kerynth_core_NativeCore_compareU64 \
    Java_org_kerynth_core_NativeCore_moduleSetEnabled \
    Java_org_kerynth_core_NativeCore_moduleIsEnabled \
    Java_org_kerynth_core_NativeCore_moduleEnabledMask \
    Java_org_kerynth_core_NativeCore_resetModules \
    Java_org_kerynth_core_NativeCore_moduleSetKeybind \
    Java_org_kerynth_core_NativeCore_moduleGetKeybind \
    Java_org_kerynth_core_NativeCore_moduleFindByKeybind
do
    if ! printf '%s\n' "$exports" | grep -Fxq "$symbol"; then
        printf 'Missing exported Windows symbol: %s\n' "$symbol" >&2
        exit 1
    fi
done
