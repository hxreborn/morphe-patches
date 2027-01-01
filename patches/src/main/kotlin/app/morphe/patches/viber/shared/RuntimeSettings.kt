/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val VIBER_SETTINGS_CLASS = "Lapp/hxreborn/extension/viber/PatchSettings;"

private const val APPLIED_PATCHES_CLASS = "Lapp/hxreborn/extension/viber/settings/AppliedPatches;"

internal fun markPatchApplied(methodName: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, methodName, patch)

internal fun MutableMethod.returnWhenEnabled(settingCall: String, result: String? = null, argument: String = "") {
    val returned = result ?: when (returnType) {
        "V" -> "return-void"
        "Ljava/lang/Boolean;" -> "sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object t0"
        "Z" -> "const/4 t0, 0x0\nreturn t0"
        else -> throw PatchException("Unexpected guarded return type: $returnType")
    }
    addInstructions(
        0,
        """
            invoke-static { $argument }, $settingCall
            move-result t0
            if-eqz t0, :original
            $returned
        """,
        ExternalLabel("original", 0),
    )
}

internal fun MutableMethod.addFilterCall(index: Int, register: String, call: String) {
    val returnType = call.substringAfterLast(')')
    val wide = returnType == "J" || returnType == "D"
    val lastRegister = if (wide) register.first() + (register.drop(1).toInt() + 1).toString() else register
    val moveResult = when {
        wide -> "move-result-wide"
        returnType.length == 1 -> "move-result"
        else -> "move-result-object"
    }
    addInstructions(
        index,
        """
            invoke-static/range { $register .. $lastRegister }, $call
            $moveResult $register
        """,
    )
}

internal fun MutableMethod.addFilterCallAfter(index: Int, call: String) =
    addFilterCall(index + 1, "v${getInstruction<OneRegisterInstruction>(index).registerA}", call)
