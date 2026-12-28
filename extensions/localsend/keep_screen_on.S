#define STOCK_SETTING "hx_localsend_stock_screen_timeout"
.text
.globl keep_screen_on_hooks
keep_screen_on_hooks:
 .word wakelock_check_hook - keep_screen_on_hooks
 .word wakelock_check_original - keep_screen_on_hooks
wakelock_check_hook:
 mov x17, x30
 bl stock_setting_exists
 mov x30, x17
 cbnz w16, wakelock_check_original
 add x0, x22, #32
 ret
wakelock_check_original:
 brk #0
#include "stock_setting.inc.S"
