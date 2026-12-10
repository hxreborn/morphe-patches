.text
.globl open_file_dialog_hooks
open_file_dialog_hooks:
 .word label_hook - open_file_dialog_hooks
 .word close_hook - open_file_dialog_hooks
 .word label_original - open_file_dialog_hooks
 .word close_original - open_file_dialog_hooks
label_hook:
 mov x17, x30
 bl auto_close_marker_exists
 mov x30, x17
 cbnz w16, label_original
 ldr x16, [x15]
 ldur w0, [x16, #0xf]
 add x0, x0, x28, lsl #32
 ret
label_original:
 brk #0
close_hook:
 mov x17, x30
 bl auto_close_marker_exists
 mov x30, x17
 cbnz w16, close_original
 mov x0, x22
 ret
close_original:
 brk #0
auto_close_marker_exists:
 sub x15, x15, #256
 stp x0, x1, [x15]
 stp x2, x3, [x15, #16]
 stp x4, x5, [x15, #32]
 stp x6, x7, [x15, #48]
 str x8, [x15, #64]
 mov x8, #174
 svc #0
 ldr w1, user_uid_range
 udiv w0, w0, w1
 adr x1, path_prefix
 add x2, x15, #112
copy_prefix:
 ldrb w3, [x1], #1
 cbz w3, write_user
 strb w3, [x2], #1
 b copy_prefix
write_user:
 add x4, x15, #80
 mov w5, #10
user_digit:
 udiv w6, w0, w5
 msub w3, w6, w5, w0
 add w3, w3, #48
 strb w3, [x4], #1
 mov w0, w6
 cbnz w0, user_digit
 add x5, x15, #80
copy_user:
 ldrb w3, [x4, #-1]!
 strb w3, [x2], #1
 cmp x4, x5
 b.ne copy_user
 adr x1, path_suffix
copy_suffix:
 ldrb w3, [x1], #1
 strb w3, [x2], #1
 cbnz w3, copy_suffix
 mov x0, #-100
 add x1, x15, #112
 mov x2, #0
 mov x3, #0
 mov x8, #48
 svc #0
 cmp x0, #0
 cset w16, eq
 ldp x0, x1, [x15]
 ldp x2, x3, [x15, #16]
 ldp x4, x5, [x15, #32]
 ldp x6, x7, [x15, #48]
 ldr x8, [x15, #64]
 add x15, x15, #256
 ret
user_uid_range: .word 100000
path_prefix: .asciz "/data/user/"
path_suffix: .asciz "/org.localsend.localsend_app/files/hx_localsend_open_file_auto_close"
.balign 4
