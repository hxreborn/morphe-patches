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
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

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
    val register = when (val construction = getInstruction(index)) {
        is FiveRegisterInstruction -> construction.registerC
        is RegisterRangeInstruction -> construction.startRegister
        else -> throw PatchException("Unexpected constructor call: ${construction.opcode}")
    }
    addInstructions(
        index + 1,
        body(register),
        ExternalLabel("keep", getInstruction(index + 1)),
    )
}
