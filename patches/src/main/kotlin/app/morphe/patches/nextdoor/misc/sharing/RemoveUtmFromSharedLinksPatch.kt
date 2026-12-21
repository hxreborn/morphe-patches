/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.misc.sharing

import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val UTM_PREFIX = "utm_"

@Suppress("unused")
val removeUtmFromSharedLinksPatch = patch(
    name = "Remove utm tracking from shared links",
    description = "Removes utm parameters from the links you share.",
) {
    compatibleWith(AppCompatibilities.NEXTDOOR)

    execute {
        ShareLinkFingerprint.apply {
            fun indexOf(filter: InstructionFilter) = instructionMatches.single { it.filter === filter }.index

            method.apply {
                removeInstructions(indexOf(campaignAppend), 2)

                val comparisonIndex = indexOf(campaignNameComparison)
                val comparison = getInstruction<FiveRegisterInstruction>(comparisonIndex)
                replaceInstruction(
                    comparisonIndex,
                    "invoke-virtual { v${comparison.registerC}, v${comparison.registerD} }, " +
                        "Ljava/lang/String;->startsWith(Ljava/lang/String;)Z",
                )
                addInstruction(comparisonIndex, "const-string v${comparison.registerD}, \"$UTM_PREFIX\"")
            }
        }
    }
}
