/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.kotlin

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal fun returnUnitEarly(method: MutableMethod) {
    val unitClass = KotlinUnitToStringFingerprint.match().classDef
    val unitType = unitClass.type
    val instanceField = unitClass.fields.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == unitType
    }
    val registerCount = method.implementation?.registerCount
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
    if (registerCount == 0) {
        throw PatchException("${method.definingClass}->${method.name} has no register for the Unit instance")
    }

    method.addInstructions(
        0,
        """
            sget-object v0, $unitType->${instanceField.name}:$unitType
            return-object v0
        """,
    )
}
