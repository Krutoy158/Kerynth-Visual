bits 64
default rel

section .text align=16

global Java_org_kerynth_core_NativeCore_abiVersion
global Java_org_kerynth_core_NativeCore_featureFlags
global Java_org_kerynth_core_NativeCore_addU64
global Java_org_kerynth_core_NativeCore_subU64
global Java_org_kerynth_core_NativeCore_mulU64
global Java_org_kerynth_core_NativeCore_compareU64
global Java_org_kerynth_core_NativeCore_moduleSetEnabled
global Java_org_kerynth_core_NativeCore_moduleIsEnabled
global Java_org_kerynth_core_NativeCore_moduleEnabledMask
global Java_org_kerynth_core_NativeCore_resetModules

extern kerynth_core_abi_version
extern kerynth_core_feature_flags
extern kerynth_core_add_u64
extern kerynth_core_sub_u64
extern kerynth_core_mul_u64
extern kerynth_core_compare_u64
extern kerynth_core_module_set_enabled
extern kerynth_core_module_get_enabled_mask
extern kerynth_core_module_reset

Java_org_kerynth_core_NativeCore_abiVersion:
    jmp kerynth_core_abi_version wrt ..plt

Java_org_kerynth_core_NativeCore_featureFlags:
    jmp kerynth_core_feature_flags wrt ..plt

Java_org_kerynth_core_NativeCore_addU64:
    mov rdi, rdx
    mov rsi, rcx
    jmp kerynth_core_add_u64 wrt ..plt

Java_org_kerynth_core_NativeCore_subU64:
    mov rdi, rdx
    mov rsi, rcx
    jmp kerynth_core_sub_u64 wrt ..plt

Java_org_kerynth_core_NativeCore_mulU64:
    mov rdi, rdx
    mov rsi, rcx
    jmp kerynth_core_mul_u64 wrt ..plt

Java_org_kerynth_core_NativeCore_compareU64:
    mov rdi, rdx
    mov rsi, rcx
    jmp kerynth_core_compare_u64 wrt ..plt

Java_org_kerynth_core_NativeCore_moduleSetEnabled:
    mov edi, edx
    mov esi, ecx
    jmp kerynth_core_module_set_enabled wrt ..plt

Java_org_kerynth_core_NativeCore_moduleIsEnabled:
    cmp edx, 63
    ja .module_disabled
    sub rsp, 8
    mov dword [rsp], edx
    call kerynth_core_module_get_enabled_mask wrt ..plt
    mov ecx, dword [rsp]
    bt rax, rcx
    setc al
    movzx eax, al
    add rsp, 8
    ret

.module_disabled:
    xor eax, eax
    ret

Java_org_kerynth_core_NativeCore_moduleEnabledMask:
    jmp kerynth_core_module_get_enabled_mask wrt ..plt

Java_org_kerynth_core_NativeCore_resetModules:
    jmp kerynth_core_module_reset wrt ..plt
