bits 64
default rel

section .text align=16

global kerynth_core_abi_version
global kerynth_core_feature_flags
global kerynth_core_add_u64
global kerynth_core_sub_u64
global kerynth_core_mul_u64
global kerynth_core_compare_u64
global kerynth_core_module_set_enabled
global kerynth_core_module_get_enabled
global kerynth_core_module_get_enabled_mask
global kerynth_core_module_reset
global kerynth_core_module_set_keybind
global kerynth_core_module_get_keybind
global kerynth_core_module_find_keybind
global kerynth_core_module_register
global kerynth_core_module_unregister
global kerynth_core_module_is_registered
global kerynth_core_module_get_registered_mask

kerynth_core_abi_version:
    mov eax, 0x00010000
    ret

kerynth_core_feature_flags:
    mov eax, 0x0000000f
    ret

kerynth_core_add_u64:
    mov rax, rdi
    add rax, rsi
    ret

kerynth_core_sub_u64:
    mov rax, rdi
    sub rax, rsi
    ret

kerynth_core_mul_u64:
    mov rax, rdi
    mul rsi
    ret

kerynth_core_compare_u64:
    cmp rdi, rsi
    jb .less
    ja .greater
    xor eax, eax
    ret

.less:
    mov eax, -1
    ret

.greater:
    mov eax, 1
    ret

kerynth_core_module_set_enabled:
    cmp edi, 63
    ja .module_set_invalid
    mov edx, edi
    test esi, esi
    jz .module_disable
    lock bts qword [rel module_mask], rdx
    xor eax, eax
    ret

.module_disable:
    lock btr qword [rel module_mask], rdx
    xor eax, eax
    ret

.module_set_invalid:
    mov eax, -1
    ret

kerynth_core_module_get_enabled:
    cmp edi, 63
    ja .module_get_invalid
    test rsi, rsi
    jz .module_get_invalid
    bt qword [rel module_mask], rdi
    setc al
    movzx eax, al
    mov dword [rsi], eax
    xor eax, eax
    ret

.module_get_invalid:
    mov eax, -1
    ret

kerynth_core_module_get_enabled_mask:
    mov rax, qword [rel module_mask]
    ret

kerynth_core_module_reset:
    xor eax, eax
    xchg qword [rel module_mask], rax
    xor eax, eax
    xchg qword [rel registered_mask], rax
    ret

kerynth_core_module_set_keybind:
    cmp edi, 63
    ja .keybind_set_invalid
    cmp esi, 0xffff
    ja .keybind_set_invalid
    lea rdx, [rel module_keybinds]
    mov ecx, esi
    xchg dword [rdx+rdi*4], ecx
    xor eax, eax
    ret

.keybind_set_invalid:
    mov eax, -1
    ret

kerynth_core_module_get_keybind:
    cmp edi, 63
    ja .keybind_get_invalid
    lea rdx, [rel module_keybinds]
    mov eax, dword [rdx+rdi*4]
    ret

.keybind_get_invalid:
    mov eax, -1
    ret

kerynth_core_module_register:
    cmp edi, 63
    ja .registry_invalid
    lock bts qword [rel registered_mask], rdi
    jc .registry_duplicate
    xor eax, eax
    ret

.registry_duplicate:
    mov eax, -2
    ret

kerynth_core_module_unregister:
    cmp edi, 63
    ja .registry_invalid
    lock btr qword [rel registered_mask], rdi
    jnc .registry_missing
    lock btr qword [rel module_mask], rdi
    lea rdx, [rel module_keybinds]
    mov dword [rdx+rdi*4], 0
    xor eax, eax
    ret

.registry_missing:
    mov eax, -2
    ret

.registry_invalid:
    mov eax, -1
    ret

kerynth_core_module_is_registered:
    cmp edi, 63
    ja .registry_not_registered
    bt qword [rel registered_mask], rdi
    setc al
    movzx eax, al
    ret

.registry_not_registered:
    xor eax, eax
    ret

kerynth_core_module_get_registered_mask:
    mov rax, qword [rel registered_mask]
    ret

kerynth_core_module_find_keybind:
    test edi, edi
    jz .keybind_find_invalid
    cmp edi, 0xffff
    ja .keybind_find_invalid
    mov ecx, edi
    lea rdx, [rel module_keybinds]
    xor eax, eax

.keybind_find_loop:
    cmp eax, 64
    jae .keybind_find_invalid
    cmp dword [rdx+rax*4], ecx
    je .keybind_find_done
    inc eax
    jmp .keybind_find_loop

.keybind_find_done:
    ret

.keybind_find_invalid:
    mov eax, -1
    ret

section .bss align=8
registered_mask:
    resq 1
module_mask:
    resq 1
module_keybinds:
    resd 64
