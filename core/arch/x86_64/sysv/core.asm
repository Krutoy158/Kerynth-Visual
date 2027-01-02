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
global kerynth_core_event_push
global kerynth_core_event_pop
global kerynth_core_event_count
global kerynth_core_event_dropped
global kerynth_core_event_reset
global kerynth_core_input_key_down
global kerynth_core_input_key_up
global kerynth_core_input_is_down
global kerynth_core_input_consume_pressed
global kerynth_core_input_consume_released
global kerynth_core_input_reset

kerynth_core_abi_version:
    mov eax, 0x00040000
    ret

kerynth_core_feature_flags:
    mov eax, 0x0000003f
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
    xor r8d, r8d
    lea r9, [rel module_keybinds]
.module_reset_keybind_loop:
    xor r10d, r10d
    xchg dword [r9+r8*4], r10d
    inc r8d
    cmp r8d, 64
    jb .module_reset_keybind_loop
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
    ja .module_register_invalid
    lock bts qword [rel registered_mask], rdi
    jc .module_register_duplicate
    xor eax, eax
    ret

.module_register_duplicate:
    mov eax, -2
    ret

.module_register_invalid:
    mov eax, -1
    ret

kerynth_core_module_unregister:
    cmp edi, 63
    ja .module_unregister_invalid
    lock btr qword [rel registered_mask], rdi
    jnc .module_unregister_missing
    lock btr qword [rel module_mask], rdi
    lea rdx, [rel module_keybinds]
    xor ecx, ecx
    xchg dword [rdx+rdi*4], ecx
    xor eax, eax
    ret

.module_unregister_missing:
    mov eax, -2
    ret

.module_unregister_invalid:
    mov eax, -1
    ret

kerynth_core_module_is_registered:
    cmp edi, 63
    ja .module_is_registered_invalid
    bt qword [rel registered_mask], rdi
    setc al
    movzx eax, al
    ret

.module_is_registered_invalid:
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


kerynth_core_event_push:
    test edi, edi
    jz .event_push_invalid
    cmp edi, 0xffff
    ja .event_push_invalid
    cmp esi, 0xffff
    ja .event_push_invalid
.event_push_lock:
    mov al, 1
    xchg byte [rel event_lock], al
    test al, al
    jz .event_push_locked
    pause
    jmp .event_push_lock
.event_push_locked:
    cmp dword [rel event_count], 256
    jae .event_push_full
    mov r8d, dword [rel event_tail]
    mov eax, edi
    shl rax, 48
    mov ecx, esi
    shl rcx, 32
    or rax, rcx
    mov ecx, edx
    or rax, rcx
    lea r9, [rel event_buffer]
    mov qword [r9+r8*8], rax
    inc r8d
    and r8d, 255
    mov dword [rel event_tail], r8d
    inc dword [rel event_count]
    mov byte [rel event_lock], 0
    xor eax, eax
    ret
.event_push_full:
    inc dword [rel event_dropped]
    mov byte [rel event_lock], 0
    mov eax, -2
    ret
.event_push_invalid:
    mov eax, -1
    ret

kerynth_core_event_pop:
.event_pop_lock:
    mov al, 1
    xchg byte [rel event_lock], al
    test al, al
    jz .event_pop_locked
    pause
    jmp .event_pop_lock
.event_pop_locked:
    cmp dword [rel event_count], 0
    je .event_pop_empty
    mov r8d, dword [rel event_head]
    lea r9, [rel event_buffer]
    mov rax, qword [r9+r8*8]
    inc r8d
    and r8d, 255
    mov dword [rel event_head], r8d
    dec dword [rel event_count]
    mov byte [rel event_lock], 0
    ret
.event_pop_empty:
    mov byte [rel event_lock], 0
    xor eax, eax
    ret

kerynth_core_event_count:
.event_count_lock:
    mov al, 1
    xchg byte [rel event_lock], al
    test al, al
    jz .event_count_locked
    pause
    jmp .event_count_lock
.event_count_locked:
    mov eax, dword [rel event_count]
    mov byte [rel event_lock], 0
    ret

kerynth_core_event_dropped:
.event_dropped_lock:
    mov al, 1
    xchg byte [rel event_lock], al
    test al, al
    jz .event_dropped_locked
    pause
    jmp .event_dropped_lock
.event_dropped_locked:
    mov eax, dword [rel event_dropped]
    mov byte [rel event_lock], 0
    ret

kerynth_core_event_reset:
.event_reset_lock:
    mov al, 1
    xchg byte [rel event_lock], al
    test al, al
    jz .event_reset_locked
    pause
    jmp .event_reset_lock
.event_reset_locked:
    mov dword [rel event_head], 0
    mov dword [rel event_tail], 0
    mov dword [rel event_count], 0
    mov dword [rel event_dropped], 0
    mov byte [rel event_lock], 0
    ret


kerynth_core_input_key_down:
    test edi, edi
    jz .input_key_down_invalid
    cmp edi, 0xffff
    ja .input_key_down_invalid
    mov edi, edi
    lock bts qword [rel input_down], rdi
    jc .input_key_down_repeat
    lock bts qword [rel input_pressed], rdi
    mov eax, 1
    ret
.input_key_down_repeat:
    xor eax, eax
    ret
.input_key_down_invalid:
    mov eax, -1
    ret

kerynth_core_input_key_up:
    test edi, edi
    jz .input_key_up_invalid
    cmp edi, 0xffff
    ja .input_key_up_invalid
    mov edi, edi
    lock btr qword [rel input_down], rdi
    jnc .input_key_up_redundant
    lock bts qword [rel input_released], rdi
    mov eax, 1
    ret
.input_key_up_redundant:
    xor eax, eax
    ret
.input_key_up_invalid:
    mov eax, -1
    ret

kerynth_core_input_is_down:
    test edi, edi
    jz .input_is_down_invalid
    cmp edi, 0xffff
    ja .input_is_down_invalid
    mov edi, edi
    bt qword [rel input_down], rdi
    setc al
    movzx eax, al
    ret
.input_is_down_invalid:
    mov eax, -1
    ret

kerynth_core_input_consume_pressed:
    test edi, edi
    jz .input_consume_pressed_invalid
    cmp edi, 0xffff
    ja .input_consume_pressed_invalid
    mov edi, edi
    lock btr qword [rel input_pressed], rdi
    setc al
    movzx eax, al
    ret
.input_consume_pressed_invalid:
    mov eax, -1
    ret

kerynth_core_input_consume_released:
    test edi, edi
    jz .input_consume_released_invalid
    cmp edi, 0xffff
    ja .input_consume_released_invalid
    mov edi, edi
    lock btr qword [rel input_released], rdi
    setc al
    movzx eax, al
    ret
.input_consume_released_invalid:
    mov eax, -1
    ret

kerynth_core_input_reset:
    xor ecx, ecx
    lea r8, [rel input_down]
    lea r9, [rel input_pressed]
    lea r10, [rel input_released]
.input_reset_loop:
    xor eax, eax
    xchg qword [r8+rcx*8], rax
    xor eax, eax
    xchg qword [r9+rcx*8], rax
    xor eax, eax
    xchg qword [r10+rcx*8], rax
    inc ecx
    cmp ecx, 1024
    jb .input_reset_loop
    ret

section .bss align=8
registered_mask:
    resq 1
module_mask:
    resq 1
module_keybinds:
    resd 64
event_lock:
    resb 1
alignb 4
event_head:
    resd 1
event_tail:
    resd 1
event_count:
    resd 1
event_dropped:
    resd 1
alignb 8
event_buffer:
    resq 256
alignb 8
input_down:
    resq 1024
input_pressed:
    resq 1024
input_released:
    resq 1024
