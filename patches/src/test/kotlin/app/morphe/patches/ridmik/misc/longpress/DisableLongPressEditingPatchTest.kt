/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.longpress

import app.morphe.patches.idlefish.body
import app.morphe.patches.idlefish.patchedClasses
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

private const val ENTER_CODE = 0xa

private fun comparison(code: Int) = "const/16 v1, $code\nif-eq v0, v1, :special"

private val POINTER_TRACKER = """
.class public Lfixture/PointerTracker;
.super Ljava/lang/Object;
.method public onLongPressed()V
.registers 3
const/4 v0, 0x0
${comparison(ENTER_CODE)}
${"CVXcvx".map { comparison(it.code) }.joinToString("\n")}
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
    fun `remove X C and V comparisons and keep the enter key comparison`() {
        val body = patchedClasses(disableLongPressEditingPatch, listOf(POINTER_TRACKER)).single().methods.single().body()

        assertEquals(listOf(0, ENTER_CODE), body.filterIsInstance<NarrowLiteralInstruction>().map { it.narrowLiteral })
        assertEquals(listOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.IF_EQ, Opcode.GOTO), body.take(4).map { it.opcode })
    }
}
