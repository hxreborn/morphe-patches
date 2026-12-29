/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.monet.layout.cards

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val RAISED_MAXIMUM_CARDS = 100
private const val PICKER_MINIMUM_ARGUMENT = 2
private const val PICKER_MAXIMUM_ARGUMENT = 3

@Suppress("unused")
val increaseCardLimitPatch = patch(
    name = "Increase displayed cards limit",
    description = "Raises the maximum number of cards in media rows from 20 to 100.",
) {
    compatibleWith(AppCompatibilities.MONET)

    execute {
        CardLimitClampFingerprint.match().let { clamp ->
            val (_, maximumLoad, _) = clamp.instructionMatches
            clamp.method.raiseMaximumLoad(maximumLoad.index)
        }

        val choices = CardLimitChoicesFingerprint.matchOrNull()
        if (choices != null) {
            choices.method.raiseMaximumLoad(choices.instructionMatches.first().index)
        } else {
            raiseCardPickerMaximums()
        }
    }
}

private fun MutableMethod.raiseMaximumLoad(index: Int) {
    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, "const/16 v$register, $RAISED_MAXIMUM_CARDS")
}

private fun raiseCardPickerMaximums() {
    val picker = NumberPickerFingerprint.method
    val raisedPickerCalls = cardPickerCallerFingerprint(picker).matchAll().sumOf { match ->
        match.method.raiseCardPickerMaximum(picker)
    }
    if (raisedPickerCalls == 0) {
        throw PatchException("No Displayed cards picker call with range $MINIMUM_CARDS..$NATIVE_MAXIMUM_CARDS")
    }
}

private fun MutableMethod.raiseCardPickerMaximum(picker: MethodReference) =
    findInstructionIndicesReversed(methodCall(reference = picker)).count { index ->
        val start = getInstruction<RegisterRangeInstruction>(index).startRegister
        val maximum = start + PICKER_MAXIMUM_ARGUMENT
        val minimumLoad = literalLoadIndexBefore(index, start + PICKER_MINIMUM_ARGUMENT)
        val maximumLoad = literalLoadIndexBefore(index, maximum)
        if (minimumLoad == null || maximumLoad == null) return@count false
        if (literalAt(minimumLoad) != MINIMUM_CARDS || literalAt(maximumLoad) != NATIVE_MAXIMUM_CARDS) {
            return@count false
        }
        addInstruction(index + 1, "const/16 v$maximum, $NATIVE_MAXIMUM_CARDS")
        replaceInstruction(maximumLoad, "const/16 v$maximum, $RAISED_MAXIMUM_CARDS")
        true
    }

private fun MutableMethod.literalAt(index: Int) = getInstruction<NarrowLiteralInstruction>(index).narrowLiteral

private fun MutableMethod.literalLoadIndexBefore(index: Int, register: Int): Int? {
    val writeIndex = indexOfFirstInstructionReversed(index - 1) {
        opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA == register
    }
    return writeIndex.takeIf { it >= 0 && getInstruction(it) is NarrowLiteralInstruction }
}
