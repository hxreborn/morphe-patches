/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.citra.prompts

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val removeStartupPromptsPatch = patch(
    name = "Remove startup prompts",
    description = "Skips the maintenance and forced update screens that a server flag can raise, and removes the rate and Telegram prompts at launch.",
) {
    compatibleWith(AppCompatibilities.CITRA)
    dependsOn(removePairipProtectionPatch)

    execute {
        val match = RemoteConfigPromptsFingerprint.match()
        val (maintenance, update, review, telegram) = match.instructionMatches
        val method = match.method

        listOf(maintenance, update).forEach { flag ->
            val register = method.getInstruction<TwoRegisterInstruction>(flag.index).registerA
            method.replaceInstruction(flag.index, "const/4 v$register, 0x0")
        }
        method.removeInstruction(telegram.index)
        method.removeInstruction(review.index)
    }
}
