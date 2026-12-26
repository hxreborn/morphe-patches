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
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val TRACKING_PARAMETER_REGEX = "utm_.*|extras|share_action_id|share_platform"

@Suppress("unused")
val sanitizeSharingLinksPatch = patch(
    name = "Sanitize sharing links",
    description = "Removes utm parameters, your account ID and the share ID from post and alert links.",
) {
    compatibleWith(AppCompatibilities.NEXTDOOR)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        ShareLinkFingerprint.apply {
            fun indexOf(filter: InstructionFilter) = instructionMatches.single { it.filter === filter }.index

            method.apply {
                val firstAppendIndex = indexOf(campaignAppend)
                removeInstructions(firstAppendIndex, indexOf(shareIdAppendResult) - firstAppendIndex + 1)

                val comparisonIndex = indexOf(campaignNameComparison)
                val comparison = getInstruction<FiveRegisterInstruction>(comparisonIndex)
                replaceInstruction(
                    comparisonIndex,
                    "invoke-virtual { v${comparison.registerC}, v${comparison.registerD} }, " +
                        "Ljava/lang/String;->matches(Ljava/lang/String;)Z",
                )
                addInstruction(comparisonIndex, "const-string v${comparison.registerD}, \"$TRACKING_PARAMETER_REGEX\"")
            }
        }
    }
}
