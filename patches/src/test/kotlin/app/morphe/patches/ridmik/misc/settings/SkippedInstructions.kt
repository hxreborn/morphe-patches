/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.settings

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import kotlin.test.assertEquals

internal fun List<Instruction>.assertSkippedWhenOn(setting: String): List<Instruction> {
    val read = indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == setting }
    val branch = read + 2
    assertEquals(
        listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ),
        subList(read, branch + 1).map { it.opcode },
    )
    var remaining = (this[branch] as OffsetInstruction).codeOffset
    return drop(branch).takeWhile { instruction ->
        val beforeTarget = remaining > 0
        remaining -= instruction.codeUnits
        beforeTarget
    }.drop(1)
}
