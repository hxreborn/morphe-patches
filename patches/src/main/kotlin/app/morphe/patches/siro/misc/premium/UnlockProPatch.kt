/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.siro.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Siro Pro, including all widget styles and themes.",
) {
    compatibleWith(AppCompatibilities.SIRO)

    dependsOn(removePairipProtectionPatch)

    execute {
        val toString = SettingsToStringFingerprint.match()
        val settingsClass = toString.classDef

        val (_, appendFlagsHelper) = toString.instructionMatches
        val flagRegister = appendFlagsHelper.getInstruction<FiveRegisterInstruction>().registerF
        val proCachedField = toString.method.let { method ->
            val readIndex = method.indexOfFirstInstructionReversedOrThrow(appendFlagsHelper.index) {
                opcode == Opcode.IGET_BOOLEAN &&
                    (this as TwoRegisterInstruction).registerA == flagRegister &&
                    getReference<FieldReference>()?.definingClass == settingsClass.type
            }
            method.getInstruction(readIndex).getReference<FieldReference>()!!
        }
        val proCachedDescriptor = descriptor(proCachedField)

        val constructors = settingsClass.methods.filter {
            it.name == "<init>" && it.indexOfFirstInstruction(fieldAccess(proCachedField, Opcode.IPUT_BOOLEAN)) >= 0
        }
        check(constructors.isNotEmpty()) { "No constructor stores $proCachedDescriptor" }

        constructors.forEach { constructor ->
            constructor.findInstructionIndicesReversed(Opcode.RETURN_VOID).forEach { index ->
                constructor.addInstructions(
                    index,
                    """
                        move-object/from16 v0, p0
                        const/4 v1, 0x1
                        iput-boolean v1, v0, $proCachedDescriptor
                    """,
                )
            }
        }

        proStateRefreshFingerprint(settingsClass.type).method.addInstructions(0, "const/16 p1, 0x1")
    }
}
