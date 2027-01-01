#!/bin/sh
set -eu

library=${1:?Usage: sh scripts/check-exports.sh <shared-library>}
exports=$(nm -D --defined-only "$library" | awk '{print $3}')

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
    kerynth_core_module_reset
do
    if ! printf '%s\n' "$exports" | grep -Fxq "$symbol"; then
        printf 'Missing exported symbol: %s\n' "$symbol" >&2
        exit 1
    fi
done
