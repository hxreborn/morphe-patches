#define STOCK_SETTING "hx_localsend_open_file_auto_close"
.text
.globl open_file_dialog_hooks
open_file_dialog_hooks:
 .word label_hook - open_file_dialog_hooks
 .word close_hook - open_file_dialog_hooks
 .word label_original - open_file_dialog_hooks
 .word close_original - open_file_dialog_hooks
label_hook:
 mov x17, x30
 bl stock_setting_exists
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
 bl stock_setting_exists
 mov x30, x17
 cbnz w16, close_original
 mov x0, x22
 ret
close_original:
 brk #0
#include "stock_setting.inc.S"
