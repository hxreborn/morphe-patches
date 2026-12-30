/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.speaking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SPEAKING_GRADE_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}speaking/SpeakingGrade;"

@Suppress("unused")
val acceptLastSpeakingTryPatch: Patch = patch(
    name = "Accept last speaking try",
    description = "Counts the third and last try of a speaking exercise as right. " +
        "Duolingo still checks the first two tries and marks a wrong pick as wrong. " +
        "Word cards, video calls and roleplay don't change.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("acceptLastSpeakingTry", acceptLastSpeakingTryPatch)

        val (belowLimitBranch, lastTryBranch) = GradeSpokenAnswerFingerprint.instructionMatches.takeLast(2)
        val comparison = belowLimitBranch.getInstruction<OneRegisterInstruction>().registerA
        val tries = lastTryBranch.getInstruction<TwoRegisterInstruction>()
        GradeSpokenAnswerFingerprint.method.addInstructions(
            belowLimitBranch.index,
            """
                move-object/from16 t0, p5
                move-object/from16 t1, p6
                invoke-static { v$comparison, v${tries.registerA}, v${tries.registerB}, t0, t1 }, $SPEAKING_GRADE_CLASS->acceptLastTry(IIILjava/lang/Integer;Ljava/lang/Integer;)I
                move-result v$comparison
            """,
        )
    }
}
