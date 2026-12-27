/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.screenshot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.argumentRegister

private const val CALLBACK_ARGUMENT = 2

@Suppress("unused")
val preventScreenshotDetectionPatch: Patch = patch(
    name = "Prevent screenshot detection",
    description = "Keeps the lesson going when you take a screenshot. " +
        "The screenshot saves to the gallery, with no Share this sentence sheet or detected screenshot notice.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("preventScreenshotDetection", preventScreenshotDetectionPatch)

        RegisterScreenCaptureCallbackFingerprint.matchAllMethodIndicesForEach { index ->
            val callbackRegister = getInstruction(index).argumentRegister(CALLBACK_ARGUMENT)
            addInstructions(
                index,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isScreenshotDetectionPrevented()Z
                    move-result t0
                    if-eqz t0, :register
                    const/4 v$callbackRegister, 0x0
                    goto :registered
                """,
                ExternalLabel("register", getInstruction(index)),
                ExternalLabel("registered", getInstruction(index + 1)),
            )
        }
    }
}
