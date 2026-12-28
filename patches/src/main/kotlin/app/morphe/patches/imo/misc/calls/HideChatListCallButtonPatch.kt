/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.calls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities

private const val ROW_END_MARGIN_DP = 14f

@Suppress("unused")
val hideChatListCallButtonPatch = patch(
    name = "Hide chat list call button",
    description = "Hides the call button beside each chat in the chat list. Calls still start from inside a chat.",
    default = false,
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        ChatRowEndMarginFingerprint.match().apply {
            val (_, dpToPixels, _, currentMargin) = instructionMatches
            val insertIndex = currentMargin.index + 1
            method.addInstructionsWithLabels(
                insertIndex,
                """
                    if-nez p1, :margin_set
                    const p1, ${ROW_END_MARGIN_DP.toRawBits()}
                    invoke-static { p1 }, ${dpToPixels.methodReference}
                    move-result p1
                """,
                ExternalLabel("margin_set", method.getInstruction(insertIndex)),
            )
        }

        BindChatListCallButtonFingerprint.match().apply {
            val setVisibility = instructionMatches.first().methodReference
            val callButtonHolder = instructionMatches[2].methodReference
            val plainButtonIndex = instructionMatches.last().index
            method.addInstructionsWithLabels(
                plainButtonIndex,
                """
                    if-nez p3, :popup
                    invoke-virtual { p0 }, $callButtonHolder
                    move-result-object t0
                    const/16 t1, 0x8
                    const/4 t2, 0x0
                    invoke-virtual { t0, t1, t2 }, $setVisibility
                    return-void
                """,
                ExternalLabel("popup", method.getInstruction(plainButtonIndex)),
            )
        }
    }
}
