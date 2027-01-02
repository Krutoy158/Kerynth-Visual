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
global Java_org_kerynth_core_NativeCore_moduleSetKeybind
global Java_org_kerynth_core_NativeCore_moduleGetKeybind
global Java_org_kerynth_core_NativeCore_moduleFindByKeybind
global Java_org_kerynth_core_NativeCore_moduleRegister
global Java_org_kerynth_core_NativeCore_moduleUnregister
global Java_org_kerynth_core_NativeCore_moduleIsRegistered
global Java_org_kerynth_core_NativeCore_moduleRegisteredMask
global Java_org_kerynth_core_NativeCore_eventPush
global Java_org_kerynth_core_NativeCore_eventPoll
global Java_org_kerynth_core_NativeCore_eventCount
global Java_org_kerynth_core_NativeCore_eventDropped
global Java_org_kerynth_core_NativeCore_eventReset
global Java_org_kerynth_core_NativeCore_inputKeyDown
global Java_org_kerynth_core_NativeCore_inputKeyUp
global Java_org_kerynth_core_NativeCore_inputIsDown
global Java_org_kerynth_core_NativeCore_inputConsumePressed
global Java_org_kerynth_core_NativeCore_inputConsumeReleased
global Java_org_kerynth_core_NativeCore_inputReset

extern kerynth_core_abi_version
extern kerynth_core_feature_flags
extern kerynth_core_add_u64
extern kerynth_core_sub_u64
extern kerynth_core_mul_u64
extern kerynth_core_compare_u64
extern kerynth_core_module_set_enabled
extern kerynth_core_module_get_enabled_mask
extern kerynth_core_module_reset
extern kerynth_core_module_set_keybind
extern kerynth_core_module_get_keybind
extern kerynth_core_module_find_keybind
extern kerynth_core_module_register
extern kerynth_core_module_unregister
extern kerynth_core_module_is_registered
extern kerynth_core_module_get_registered_mask
extern kerynth_core_event_push
extern kerynth_core_event_pop
extern kerynth_core_event_count
extern kerynth_core_event_dropped
extern kerynth_core_event_reset
extern kerynth_core_input_key_down
extern kerynth_core_input_key_up
extern kerynth_core_input_is_down
extern kerynth_core_input_consume_pressed
extern kerynth_core_input_consume_released
extern kerynth_core_input_reset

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

Java_org_kerynth_core_NativeCore_moduleSetKeybind:
    mov edi, edx
    mov esi, ecx
    jmp kerynth_core_module_set_keybind wrt ..plt

Java_org_kerynth_core_NativeCore_moduleGetKeybind:
    mov edi, edx
    jmp kerynth_core_module_get_keybind wrt ..plt

Java_org_kerynth_core_NativeCore_moduleFindByKeybind:
    mov edi, edx
    jmp kerynth_core_module_find_keybind wrt ..plt

Java_org_kerynth_core_NativeCore_moduleRegister:
    mov edi, edx
    jmp kerynth_core_module_register wrt ..plt

Java_org_kerynth_core_NativeCore_moduleUnregister:
    mov edi, edx
    jmp kerynth_core_module_unregister wrt ..plt

Java_org_kerynth_core_NativeCore_moduleIsRegistered:
    mov edi, edx
    jmp kerynth_core_module_is_registered wrt ..plt

Java_org_kerynth_core_NativeCore_moduleRegisteredMask:
    jmp kerynth_core_module_get_registered_mask wrt ..plt

Java_org_kerynth_core_NativeCore_eventPush:
    mov edi, edx
    mov esi, ecx
    mov edx, r8d
    jmp kerynth_core_event_push wrt ..plt

Java_org_kerynth_core_NativeCore_eventPoll:
    jmp kerynth_core_event_pop wrt ..plt

Java_org_kerynth_core_NativeCore_eventCount:
    jmp kerynth_core_event_count wrt ..plt

Java_org_kerynth_core_NativeCore_eventDropped:
    jmp kerynth_core_event_dropped wrt ..plt

Java_org_kerynth_core_NativeCore_eventReset:
    jmp kerynth_core_event_reset wrt ..plt

Java_org_kerynth_core_NativeCore_inputKeyDown:
    mov edi, edx
    jmp kerynth_core_input_key_down wrt ..plt

Java_org_kerynth_core_NativeCore_inputKeyUp:
    mov edi, edx
    jmp kerynth_core_input_key_up wrt ..plt

Java_org_kerynth_core_NativeCore_inputIsDown:
    mov edi, edx
    jmp kerynth_core_input_is_down wrt ..plt

Java_org_kerynth_core_NativeCore_inputConsumePressed:
    mov edi, edx
    jmp kerynth_core_input_consume_pressed wrt ..plt

Java_org_kerynth_core_NativeCore_inputConsumeReleased:
    mov edi, edx
    jmp kerynth_core_input_consume_released wrt ..plt

Java_org_kerynth_core_NativeCore_inputReset:
    jmp kerynth_core_input_reset wrt ..plt
