/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.kotlin

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private fun unitInstanceField(): String {
    val unitClass = KotlinUnitToStringFingerprint.match().classDef
    val unitType = unitClass.type
    val instanceField = unitClass.fields.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == unitType
    }
    return "$unitType->${instanceField.name}:$unitType"
}

private fun requireScratchRegister(method: MutableMethod) {
    val registerCount = method.implementation?.registerCount
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
    if (registerCount == 0) {
        throw PatchException("${method.definingClass}->${method.name} has no register for the Unit instance")
    }
}

internal fun returnUnitEarly(method: MutableMethod) {
    requireScratchRegister(method)
    method.addInstructions(
        0,
        """
            sget-object v0, ${unitInstanceField()}
            return-object v0
        """,
    )
}

internal fun returnUnitEarlyWhen(method: MutableMethod, conditionCall: String) {
    method.addInstructions(
        0,
        """
            invoke-static { }, $conditionCall
            move-result t0
            if-eqz t0, :continue
            sget-object t0, ${unitInstanceField()}
            return-object t0
        """,
        ExternalLabel("continue", method.getInstruction(0)),
    )
}
