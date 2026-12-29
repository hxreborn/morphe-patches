/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.shortcut

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.toInstructions
import app.morphe.patches.fixtureDex
import app.morphe.patches.runFixture
import app.morphe.patches.xplore.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.xplore.misc.pairip.restoreVirtualizedMethodsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals

private const val BROWSER_CLASS = "Lcom/lonelycatgames/Xplore/Browser;"
private const val REGISTERS = 8
private const val PATH_REGISTER = 0

internal class FixFolderShortcutsPatchTest {
    @Test
    fun `reads the folder path with and without Single pane`() {
        val pathReads = mutableListOf<Opcode>()
        val checkPathReads = patch(name = "Check fixture shortcut") {
            execute {
                val method = OpenShortcutFingerprint.method

                openShortcutFolder()

                pathReads += method.instructions
                    .filter { it is OneRegisterInstruction && it.registerA == PATH_REGISTER && it.opcode.setsRegister() }
                    .map { it.opcode }
            }
        }

        runFixture(checkPathReads, fixtureDex(BROWSER_CLASS, listOf(openShortcut)))

        assertEquals(
            listOf(Opcode.CONST_STRING, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_OBJECT),
            pathReads,
        )
    }

    @Test
    fun `depends on the PairIP restore and signature patches`() {
        assertEquals(setOf(restoreVirtualizedMethodsPatch, spoofSignaturePatch), fixFolderShortcutsPatch.dependencies)
    }

    private val openShortcut = ImmutableMethod(
        BROWSER_CLASS, "open",
        listOf("Landroid/content/Intent;", "Z").map { ImmutableMethodParameter(it, null, null) },
        "V", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null,
        ImmutableMethodImplementation(
            REGISTERS,
            """
                const/4 v2, 0x2
                const/4 v3, 0x0
                const-string v0, "shortcut"
                invoke-virtual { v6, v0 }, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                iget-boolean v4, v5, $BROWSER_CLASS->singlePane:Z
                if-eqz v4, :two_panes
                move-object v0, v3
                const/4 v1, 0x0
                goto :open
                :two_panes
                invoke-virtual { v0, v2 }, Ljava/lang/String;->substring(I)Ljava/lang/String;
                move-result-object v0
                :open
                return-void
            """.trimIndent().toInstructions(),
            null,
            null,
        ),
    )
}
