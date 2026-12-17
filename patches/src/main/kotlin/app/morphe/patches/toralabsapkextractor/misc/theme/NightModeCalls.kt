/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.toralabsapkextractor.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val APPCOMPAT_PACKAGE = "Landroidx/appcompat/app/"
private const val CONTEXT = "Landroid/content/Context;"

internal fun Instruction.isSetDefaultNightMode(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC) return false

    val reference = getReference<MethodReference>() ?: return false

    return reference.definingClass.startsWith(APPCOMPAT_PACKAGE) &&
        reference.returnType == "V" &&
        reference.parameterTypes.map(CharSequence::toString) == listOf("I")
}

internal fun MutableMethod.indexOfSetDefaultNightMode(startIndex: Int = 0) =
    indexOfFirstInstructionOrThrow(startIndex) { isSetDefaultNightMode() }

internal fun MutableMethod.nightModeRegister(index: Int) = getInstruction<FiveRegisterInstruction>(index).registerC

internal fun MutableMethod.settingsActivityRegisterBefore(index: Int) = getInstruction<OneRegisterInstruction>(
    indexOfFirstInstructionReversedOrThrow(index) {
        opcode == Opcode.CHECK_CAST && getReference<TypeReference>()?.type == SETTINGS_ACTIVITY
    },
).registerA

internal fun MutableMethod.contextRegisterBefore(index: Int) = getInstruction<FiveRegisterInstruction>(
    indexOfFirstInstructionReversedOrThrow(index) {
        opcode == Opcode.INVOKE_DIRECT &&
            getReference<MethodReference>()?.let { reference ->
                reference.name == "<init>" &&
                    reference.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
            } == true
    },
).registerD
