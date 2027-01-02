#!/bin/sh
set -eu

library=${1:?Usage: sh scripts/check-exports-win.sh <dll> [objdump]}
objdump_tool=${2:-x86_64-w64-mingw32-objdump}
export_table=$("$objdump_tool" -p "$library")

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
    kerynth_core_module_register \
    kerynth_core_module_unregister \
    kerynth_core_module_is_registered \
    kerynth_core_module_get_registered_mask \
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
    Java_org_kerynth_core_NativeCore_moduleFindByKeybind \
    Java_org_kerynth_core_NativeCore_moduleRegister \
    Java_org_kerynth_core_NativeCore_moduleUnregister \
    Java_org_kerynth_core_NativeCore_moduleIsRegistered \
    Java_org_kerynth_core_NativeCore_moduleRegisteredMask \
    kerynth_core_event_push \
    kerynth_core_event_pop \
    kerynth_core_event_count \
    kerynth_core_event_dropped \
    kerynth_core_event_reset \
    Java_org_kerynth_core_NativeCore_eventPush \
    Java_org_kerynth_core_NativeCore_eventPoll \
    Java_org_kerynth_core_NativeCore_eventCount \
    Java_org_kerynth_core_NativeCore_eventDropped \
    Java_org_kerynth_core_NativeCore_eventReset \
    kerynth_core_input_key_down \
    kerynth_core_input_key_up \
    kerynth_core_input_is_down \
    kerynth_core_input_consume_pressed \
    kerynth_core_input_consume_released \
    kerynth_core_input_reset \
    Java_org_kerynth_core_NativeCore_inputKeyDown \
    Java_org_kerynth_core_NativeCore_inputKeyUp \
    Java_org_kerynth_core_NativeCore_inputIsDown \
    Java_org_kerynth_core_NativeCore_inputConsumePressed \
    Java_org_kerynth_core_NativeCore_inputConsumeReleased \
    Java_org_kerynth_core_NativeCore_inputReset \
do
    if ! printf '%s\n' "$export_table" | grep -Fq "$symbol"; then
        printf 'Missing exported Windows symbol: %s\n' "$symbol" >&2
        exit 1
    fi
done

printf 'Windows DLL exports verified\n'
