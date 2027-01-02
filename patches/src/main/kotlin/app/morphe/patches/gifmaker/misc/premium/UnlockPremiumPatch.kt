/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gifmaker.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.gifmaker.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks very high quality, smooth color gradients and all effects, frames, shapes and " +
        "backgrounds, and removes ads and automatic rating prompts.",
) {
    dependsOn(spoofSignaturePatch)
    compatibleWith(AppCompatibilities.GIF_MAKER)

    execute {
        ShowAdsStateFingerprint.matchAll(3..3).forEach { match ->
            val showAdsWrite = match.instructionMatches.last()
            val register = showAdsWrite.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(showAdsWrite.index, "const/4 v$register, 0x0")
        }

        RatingPromptFingerprint.match().apply {
            val promptDismissed = instructionMatches.last()
            val register = promptDismissed.getInstruction<OneRegisterInstruction>().registerA
            method.addInstruction(promptDismissed.index + 1, "const/4 v$register, 0x1")
        }
    }
}
