/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.quality

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BUILD_TAG = "Lhx/gateway/TvBuildTag;"

internal fun sendStockBuildTag() {
    BuildTagFingerprint.method.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $BUILD_TAG->create()$STRING
                move-result-object v0
                if-eqz v0, :stock
                return-object v0
            """,
            ExternalLabel("stock", getInstruction(0)),
        )
    }

    val (_, _, savedTag, _) = SavedBuildTagFingerprint.instructionMatches
    val register = savedTag.getInstruction<OneRegisterInstruction>().registerA
    SavedBuildTagFingerprint.method.addInstructions(
        savedTag.index + 1,
        """
            invoke-static { v$register }, $BUILD_TAG->keepStockTag($STRING)$STRING
            move-result-object v$register
        """,
    )
}
