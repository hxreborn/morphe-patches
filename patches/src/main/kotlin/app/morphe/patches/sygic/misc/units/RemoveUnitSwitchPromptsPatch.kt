/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.sygic.misc.units

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val removeUnitSwitchPromptsPatch = patch(
    name = "Remove unit switch prompts",
    description = "Keeps the chosen distance units without asking to switch to the units of the current country.",
    default = false,
) {
    compatibleWith(AppCompatibilities.SYGIC)

    execute {
        val mismatchClass = DistanceUnitsMismatchFingerprint.classDef.type

        distanceUnitsComparisonFingerprint(mismatchClass).match().let { match ->
            val constructorCall = match.instructionMatches.single()
            val mismatchRegister = constructorCall.getInstruction<FiveRegisterInstruction>().registerC

            match.method.addInstruction(constructorCall.index + 1, "const/4 v$mismatchRegister, 0x0")
        }
    }
}
