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

kerynth_core_abi_version:
    mov eax, 0x00010000
    ret

kerynth_core_feature_flags:
    mov eax, 0x00000007
    ret

kerynth_core_add_u64:
    mov rax, rcx
    add rax, rdx
    ret

kerynth_core_sub_u64:
    mov rax, rcx
    sub rax, rdx
    ret

kerynth_core_mul_u64:
    mov rax, rcx
    mul rdx
    ret

kerynth_core_compare_u64:
    cmp rcx, rdx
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
    cmp ecx, 63
    ja .module_set_invalid
    mov r8d, ecx
    test edx, edx
    jz .module_disable
    lock bts qword [rel module_mask], r8
    xor eax, eax
    ret

.module_disable:
    lock btr qword [rel module_mask], r8
    xor eax, eax
    ret

.module_set_invalid:
    mov eax, -1
    ret

kerynth_core_module_get_enabled:
    cmp ecx, 63
    ja .module_get_invalid
    test rdx, rdx
    jz .module_get_invalid
    bt qword [rel module_mask], rcx
    setc al
    movzx eax, al
    mov dword [rdx], eax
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
    ret

kerynth_core_module_set_keybind:
    cmp ecx, 63
    ja .keybind_set_invalid
    cmp edx, 0xffff
    ja .keybind_set_invalid
    lea r8, [rel module_keybinds]
    xchg dword [r8+rcx*4], edx
    xor eax, eax
    ret

.keybind_set_invalid:
    mov eax, -1
    ret

kerynth_core_module_get_keybind:
    cmp ecx, 63
    ja .keybind_get_invalid
    lea r8, [rel module_keybinds]
    mov eax, dword [r8+rcx*4]
    ret

.keybind_get_invalid:
    mov eax, -1
    ret

kerynth_core_module_find_keybind:
    test ecx, ecx
    jz .keybind_find_invalid
    cmp ecx, 0xffff
    ja .keybind_find_invalid
    mov r9d, ecx
    lea rdx, [rel module_keybinds]
    xor r8d, r8d

.keybind_find_loop:
    cmp r8d, 64
    jae .keybind_find_invalid
    cmp dword [rdx+r8*4], r9d
    je .keybind_find_done
    inc r8d
    jmp .keybind_find_loop

.keybind_find_done:
    mov eax, r8d
    ret

.keybind_find_invalid:
    mov eax, -1
    ret

section .bss align=8
module_mask:
    resq 1
module_keybinds:
    resd 64
