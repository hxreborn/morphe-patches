/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allvideoplayer.subtitles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SELECTION_FLAG_DEFAULT = 1
private const val SELECTION_FLAG_FORCED = 2
private const val AUTOMATIC_TEXT_SELECTION_FLAGS = SELECTION_FLAG_DEFAULT or SELECTION_FLAG_FORCED

@Suppress("unused")
val startWithoutSubtitlesPatch = patch(
    name = "Start without subtitles",
    description = "Starts videos with subtitles off, even when the file marks a track as default or forced. " +
        "A track the app remembers for a file still shows.",
) {
    compatibleWith(AppCompatibilities.ALL_VIDEO_PLAYER)

    execute {
        BuildTrackSelectorParametersFingerprint.match().apply {
            val (_, _, buildParameters, _) = instructionMatches
            val builder = buildParameters.getInstruction<FiveRegisterInstruction>().registerD
            val builderType = buildParameters.methodReference.parameterTypes.single()
            val (_, ignoredFlagsWrite) = ignoredTextSelectionFlagsSetterFingerprint(builderType.toString())
                .match().instructionMatches
            method.addInstructions(
                buildParameters.index,
                """
                    const/4 t0, $AUTOMATIC_TEXT_SELECTION_FLAGS
                    iput t0, v$builder, ${descriptor(ignoredFlagsWrite.fieldReference)}
                """,
            )
        }
    }
}
