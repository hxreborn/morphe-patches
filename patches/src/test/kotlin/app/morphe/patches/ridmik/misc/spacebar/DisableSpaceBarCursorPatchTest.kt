/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.spacebar

import app.morphe.patcher.patch.patch
import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import app.morphe.patches.ridmik.misc.settings.assertSkippedWhenOn
import com.android.tools.smali.dexlib2.Opcode
import kotlin.test.Test
import kotlin.test.assertEquals

private const val MAIN_KEYBOARD_VIEW = """
.class public Lfixture/MainKeyboardView;
.super Ljava/lang/Object;
.field public handler:Landroid/os/Handler;
.field public cursorTimer:Ljava/lang/Runnable;
.method public processMotionEvent(Landroid/view/MotionEvent;)Z
.registers 7
iget-object v0, p0, Lfixture/MainKeyboardView;->handler:Landroid/os/Handler;
iget-object v1, p0, Lfixture/MainKeyboardView;->cursorTimer:Ljava/lang/Runnable;
const-wide/16 v2, 0x3e8
invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
const/4 v0, 0x1
return v0
.end method
"""

internal class DisableSpaceBarCursorPatchTest {
    @Test
    fun `skip only the cursor timer start while the switch is on`() {
        val body = patchedClasses(patch { execute { skipCursorTimer() } }, listOf(MAIN_KEYBOARD_VIEW))
            .single().methods.single().body()

        val skipped = body.assertSkippedWhenOn("isSpaceBarCursorDisabled")

        assertEquals(listOf(Opcode.INVOKE_VIRTUAL), skipped.map { it.opcode })
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), body.takeLast(2).map { it.opcode })
    }
}
