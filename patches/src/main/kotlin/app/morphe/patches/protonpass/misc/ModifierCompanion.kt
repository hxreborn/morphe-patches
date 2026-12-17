/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal fun MutableMethod.modifierCompanion(
    modifierType: String,
    before: Int = instructions.count(),
): FieldReference = (before - 1 downTo 0).firstNotNullOf { index ->
    (getInstruction<Instruction>(index) as? ReferenceInstruction)
        ?.takeIf { it.opcode == Opcode.SGET_OBJECT }
        ?.getReference<FieldReference>()
        ?.takeIf { field -> classDefByOrNull(field.type)?.interfaces?.contains(modifierType) == true }
}
