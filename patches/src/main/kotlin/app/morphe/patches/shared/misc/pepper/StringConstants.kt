/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun Instruction.isStringConstant() = opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO

internal fun MutableMethod.replaceStringConstants(old: String, new: String) = replaceStringConstants(listOf(old), new)

internal fun MutableMethod.replaceStringConstants(olds: Collection<String>, new: String) {
    implementation!!.instructions.withIndex()
        .filter { (_, instruction) ->
            instruction.isStringConstant() &&
                (instruction as ReferenceInstruction).reference.let { (it as StringReference).string in olds }
        }
        .forEach { (index, instruction) ->
            replaceInstruction(index, "const-string v${(instruction as OneRegisterInstruction).registerA}, \"$new\"")
        }
}
