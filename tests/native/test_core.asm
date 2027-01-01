bits 64
default rel

extern puts
extern exit
extern kerynth_core_abi_version
extern kerynth_core_feature_flags
extern kerynth_core_add_u64
extern kerynth_core_sub_u64
extern kerynth_core_mul_u64
extern kerynth_core_compare_u64
extern kerynth_core_module_set_enabled
extern kerynth_core_module_get_enabled
extern kerynth_core_module_get_enabled_mask
extern kerynth_core_module_reset
extern kerynth_core_module_set_keybind
extern kerynth_core_module_get_keybind
extern kerynth_core_module_find_keybind

global main

section .rodata
success_message db "Kerynth Assembly native tests passed", 0
failure_message db "Kerynth Assembly native tests failed", 0

section .bss
enabled_value resd 1

section .text
main:
    push rbp
    mov rbp, rsp

    call test_abi
    test eax, eax
    jnz .failed

    call test_arithmetic
    test eax, eax
    jnz .failed

    call test_module_state
    test eax, eax
    jnz .failed

    call test_keybinds
    test eax, eax
    jnz .failed

    lea rdi, [success_message]
    call puts
    xor edi, edi
    call exit

.failed:
    lea rdi, [failure_message]
    call puts
    mov edi, 1
    call exit

test_abi:
    sub rsp, 8
    call kerynth_core_abi_version
    cmp eax, 0x00010000
    jne .fail
    call kerynth_core_feature_flags
    cmp eax, 0x00000007
    jne .fail
    xor eax, eax
    add rsp, 8
    ret
.fail:
    mov eax, 1
    add rsp, 8
    ret

test_arithmetic:
    sub rsp, 8
    mov edi, 2
    mov esi, 3
    call kerynth_core_add_u64
    cmp rax, 5
    jne .fail

    mov rdi, -1
    mov esi, 1
    call kerynth_core_add_u64
    test rax, rax
    jne .fail

    mov edi, 7
    mov esi, 2
    call kerynth_core_sub_u64
    cmp rax, 5
    jne .fail

    xor edi, edi
    mov esi, 1
    call kerynth_core_sub_u64
    cmp rax, -1
    jne .fail

    mov edi, 6
    mov esi, 7
    call kerynth_core_mul_u64
    cmp rax, 42
    jne .fail

    mov rdi, -1
    mov esi, 2
    call kerynth_core_mul_u64
    cmp rax, -2
    jne .fail

    mov edi, 1
    mov esi, 2
    call kerynth_core_compare_u64
    cmp eax, -1
    jne .fail

    mov edi, 2
    mov esi, 2
    call kerynth_core_compare_u64
    test eax, eax
    jne .fail

    mov edi, 3
    mov esi, 2
    call kerynth_core_compare_u64
    cmp eax, 1
    jne .fail

    xor edi, edi
    mov rsi, -1
    call kerynth_core_compare_u64
    cmp eax, -1
    jne .fail

    mov rdi, -1
    xor esi, esi
    call kerynth_core_compare_u64
    cmp eax, 1
    jne .fail

    xor eax, eax
    add rsp, 8
    ret
.fail:
    mov eax, 1
    add rsp, 8
    ret

test_module_state:
    sub rsp, 8
    call kerynth_core_module_reset
    call kerynth_core_module_get_enabled_mask
    test rax, rax
    jne .fail

    xor edi, edi
    mov esi, 1
    call kerynth_core_module_set_enabled
    test eax, eax
    jnz .fail

    xor edi, edi
    lea rsi, [enabled_value]
    call kerynth_core_module_get_enabled
    test eax, eax
    jnz .fail
    cmp dword [enabled_value], 1
    jne .fail

    mov edi, 63
    mov esi, 7
    call kerynth_core_module_set_enabled
    test eax, eax
    jnz .fail

    call kerynth_core_module_get_enabled_mask
    mov rdx, 0x8000000000000001
    cmp rax, rdx
    jne .fail

    mov edi, 64
    mov esi, 1
    call kerynth_core_module_set_enabled
    cmp eax, -1
    jne .fail

    mov edi, 64
    lea rsi, [enabled_value]
    call kerynth_core_module_get_enabled
    cmp eax, -1
    jne .fail

    call kerynth_core_module_reset
    call kerynth_core_module_get_enabled_mask
    test rax, rax
    jne .fail

    xor eax, eax
    add rsp, 8
    ret
.fail:
    mov eax, 1
    add rsp, 8
    ret

test_keybinds:
    sub rsp, 8
    xor edi, edi
    mov esi, 87
    call kerynth_core_module_set_keybind
    test eax, eax
    jnz .fail

    mov edi, 1
    mov esi, 88
    call kerynth_core_module_set_keybind
    test eax, eax
    jnz .fail

    mov edi, 2
    mov esi, 87
    call kerynth_core_module_set_keybind
    test eax, eax
    jnz .fail

    xor edi, edi
    call kerynth_core_module_get_keybind
    cmp eax, 87
    jne .fail

    mov edi, 87
    call kerynth_core_module_find_keybind
    test eax, eax
    jnz .fail

    xor edi, edi
    xor esi, esi
    call kerynth_core_module_set_keybind
    test eax, eax
    jnz .fail

    mov edi, 87
    call kerynth_core_module_find_keybind
    cmp eax, 2
    jne .fail

    xor edi, edi
    call kerynth_core_module_find_keybind
    cmp eax, -1
    jne .fail

    mov edi, 64
    mov esi, 1
    call kerynth_core_module_set_keybind
    cmp eax, -1
    jne .fail

    xor edi, edi
    mov esi, 0x10000
    call kerynth_core_module_set_keybind
    cmp eax, -1
    jne .fail

    mov edi, 64
    call kerynth_core_module_get_keybind
    cmp eax, -1
    jne .fail

    mov edi, 0x10000
    call kerynth_core_module_find_keybind
    cmp eax, -1
    jne .fail

    xor eax, eax
    add rsp, 8
    ret
.fail:
    mov eax, 1
    add rsp, 8
    ret

section .note.GNU-stack noalloc noexec nowrite progbits
