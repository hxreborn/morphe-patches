/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.writeRegister
import app.morphe.patches.shared.misc.smali.argumentRegister

internal fun MutableMethod.returnEarlyWhen(check: String, returnsNull: Boolean = false) {
    val returnInstructions = if (returnsNull) {
        "const/4 t0, 0x0\n            return-object t0"
    } else {
        "return-void"
    }
    addInstructions(
        0,
        """
            invoke-static { }, $check
            move-result t0
            if-eqz t0, :continue
            $returnInstructions
        """,
        ExternalLabel("continue", getInstruction(0)),
    )
}

internal fun MutableMethod.filterRegisterAfter(index: Int, body: (register: Int) -> String) {
    val instruction = getInstruction(index)
    val register = instruction.writeRegister ?: instruction.argumentRegister(0)
    addInstructions(
        index + 1,
        body(register),
        ExternalLabel("keep", getInstruction(index + 1)),
    )
}
