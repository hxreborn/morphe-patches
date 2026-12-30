/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pixlr.misc.doodle

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val keepDoodleDotsPatch = patch(
    name = "Keep Doodle dots",
    description = "Keeps dots and short taps made with the Doodle brush in the picture.",
) {
    compatibleWith(AppCompatibilities.PIXLR_DROPPING_DOODLE_DOTS)

    execute {
        DrawDoodleLayerFingerprint.match().apply {
            val (_, _, minimumPoints) = instructionMatches
            val minimumPointsRegister = minimumPoints.getInstruction<OneRegisterInstruction>().registerA
            method.replaceInstruction(minimumPoints.index, "const/4 v$minimumPointsRegister, 0x1")
        }
    }
}
