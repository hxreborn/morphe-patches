#define STOCK_SETTING "hx_localsend_keep_both_files"
.text
.globl replace_existing_files_hooks
replace_existing_files_hooks:
 .word file_exists_hook - replace_existing_files_hooks
 .word use_name - replace_existing_files_hooks
 .word try_next_name - replace_existing_files_hooks
file_exists_hook:
 sub x15, x15, #32
 stp x16, x17, [x15]
 str x30, [x15, #16]
 bl stock_setting_exists
 cmp w16, #0
 ldp x16, x17, [x15]
 ldr x30, [x15, #16]
 add x15, x15, #32
 b.eq use_name
 cmp w0, w16
 b.eq use_name
try_next_name:
 brk #0
use_name:
 brk #0
#include "stock_setting.inc.S"
