bits 64
default rel

section .text align=16

global kerynth_core_abi_version
global kerynth_core_feature_flags
global kerynth_core_add_u64
global kerynth_core_sub_u64
global kerynth_core_mul_u64
global kerynth_core_compare_u64

kerynth_core_abi_version:
    mov eax, 0x00010000
    ret

kerynth_core_feature_flags:
    mov eax, 0x00000001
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
