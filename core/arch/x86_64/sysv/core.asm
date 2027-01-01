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

kerynth_core_abi_version:
    mov eax, 0x00010000
    ret

kerynth_core_feature_flags:
    mov eax, 0x00000003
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
    ret

section .bss align=8
module_mask:
    resq 1
