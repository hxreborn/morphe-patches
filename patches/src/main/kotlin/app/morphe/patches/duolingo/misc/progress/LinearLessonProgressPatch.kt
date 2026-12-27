/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.progress

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val linearLessonProgressPatch: Patch = patch(
    name = "Linear lesson progress",
    description = "The lesson progress bar starts almost empty, and every correct answer moves it by the same amount. " +
        "A mistake still moves it less, or moves it back.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("linearLessonProgress", linearLessonProgressPatch)

        EaseLessonProgressFingerprint.method.addInstruction(0, "return p0")

        // The bar draws nothing before the first answer when its minimum width is 0.
        ClassicBarMinimumWidthFingerprint.method.addInstructions(
            0,
            """
                const/high16 p0, 0x3f800000
                return p0
            """,
        )

        val (headStart, barHeightToFloat) = AnimatedBarPercentFingerprint.instructionMatches
        val headStartRegister = headStart.getInstruction<OneRegisterInstruction>().registerA
        AnimatedBarPercentFingerprint.method.addInstruction(
            barHeightToFloat.index + 1,
            "const/4 v$headStartRegister, 0x0",
        )
    }
}
