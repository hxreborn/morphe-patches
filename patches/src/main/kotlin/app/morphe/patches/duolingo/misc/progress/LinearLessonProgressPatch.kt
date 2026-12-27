/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.progress

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val linearLessonProgressPatch: Patch = patch(
    name = "Linear lesson progress",
    description = "Moves the lesson progress bar by the same amount for every correct answer. " +
        "The bar starts almost empty. A mistake still moves it less, or moves it back.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("linearLessonProgress", linearLessonProgressPatch)

        EaseLessonProgressFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isLessonProgressLinear()Z
                    move-result t0
                    if-eqz t0, :eased
                    return p0
                """,
                ExternalLabel("eased", getInstruction(0)),
            )
        }

        // The bar draws nothing before the first answer when its minimum width is 0.
        ClassicBarMinimumWidthFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isLessonProgressLinear()Z
                    move-result t0
                    if-eqz t0, :original
                    const/high16 t0, 0x3f800000
                    return t0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        val (headStart, barHeightToFloat) = AnimatedBarPercentFingerprint.instructionMatches
        val headStartRegister = headStart.getInstruction<OneRegisterInstruction>().registerA
        val afterConversion = barHeightToFloat.index + 1
        AnimatedBarPercentFingerprint.method.apply {
            addInstructions(
                afterConversion,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->isLessonProgressLinear()Z
                    move-result t0
                    if-eqz t0, :keep_head_start
                    const/4 v$headStartRegister, 0x0
                """,
                ExternalLabel("keep_head_start", getInstruction(afterConversion)),
            )
        }
    }
}
