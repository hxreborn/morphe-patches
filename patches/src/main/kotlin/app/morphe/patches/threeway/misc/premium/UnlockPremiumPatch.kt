/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.threeway.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val GOLD = 1

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Gold: unblurred photos of the people who liked or visited you, " +
        "the Gold crown, and the advanced search filters.",
) {
    compatibleWith(AppCompatibilities.THREEWAY)

    execute {
        val profileFieldSetter = ProfileFieldSetterFingerprint.match()
        val profileType = profileFieldSetter.classDef.type
        val (_, _, goldSetterCall) = profileFieldSetter.instructionMatches
        val setGold = goldSetterCall.methodReference

        myProfileFingerprint(profileType).method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
            val profileRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA

            addInstructions(
                returnIndex,
                """
                    if-eqz v$profileRegister, :done
                    const/4 t0, $GOLD
                    invoke-virtual { v$profileRegister, t0 }, ${descriptor(setGold)}
                """,
                ExternalLabel("done", getInstruction(returnIndex)),
            )
        }
    }
}
