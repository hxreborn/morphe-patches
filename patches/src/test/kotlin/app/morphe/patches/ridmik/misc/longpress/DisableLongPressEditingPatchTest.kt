/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.longpress

import app.morphe.patcher.patch.patch
import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import app.morphe.patches.ridmik.misc.settings.assertSkippedWhenOn
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

private const val ENTER_CODE = 0xa
private const val EDITING_KEYS = "CVXcvx"

private fun comparison(code: Int) = "const/16 v1, $code\nif-eq v0, v1, :special"

private val POINTER_TRACKER = """
.class public Lfixture/PointerTracker;
.super Ljava/lang/Object;
.method public onLongPressed()V
.registers 4
const/4 v0, 0x0
${comparison(ENTER_CODE)}
${EDITING_KEYS.map { comparison(it.code) }.joinToString("\n")}
goto :popup
:special
return-void
:popup
nop
return-void
.end method
"""

internal class DisableLongPressEditingPatchTest {
    @Test
    fun `skip only the X C and V comparisons while the switch is on`() {
        val body = patchedClasses(patch { execute { skipLongPressEditing() } }, listOf(POINTER_TRACKER))
            .single().methods.single().body()

        val skipped = body.assertSkippedWhenOn("isLongPressEditingDisabled")

        assertEquals(
            EDITING_KEYS.map { it.code },
            skipped.filterIsInstance<NarrowLiteralInstruction>().map { it.narrowLiteral },
        )
        assertEquals(EDITING_KEYS.length * 2, skipped.size)
    }
}
