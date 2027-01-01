/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.misc.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val AUTOMATIC_PLAYBACK_CLASS = "${PATREON_EXTENSION_PACKAGE}playback/AutomaticPlayback;"

@Suppress("unused")
val stopAutomaticPlaybackPatch: Patch = patch(
    name = "Stop automatic playback",
    description = "Opens posts without playing them and stops the next item from starting by itself.",
) {
    compatibleWith(AppCompatibilities.PATREON)
    dependsOn(patchesSettingsPatch)

    execute {
        markFeaturePatched(AUTOMATIC_PLAYBACK_CLASS, stopAutomaticPlaybackPatch)

        OpenPostFromCardFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p6 .. p6 }, $AUTOMATIC_PLAYBACK_CLASS->playsOnOpen(Z)Z
                move-result p6
            """,
        )

        val nextItem = GoToNextItemFingerprint.matchOrNull()
        if (nextItem != null) {
            val (userInitiated, unit) = nextItem.instructionMatches.drop(1).map { it.fieldReference!! }
            nextItem.method.stopNextItem(0, "iget-boolean t0, p0, $userInitiated", unit)
        } else {
            val (unitRead, playAttempt) = GoToNextItemFunctionFingerprint.instructionMatches
            GoToNextItemFunctionFingerprint.method
                .stopNextItem(playAttempt.index, "move/from16 t0, p2", unitRead.fieldReference!!)
        }
    }
}

private fun MutableMethod.stopNextItem(index: Int, readUserInitiated: String, unit: FieldReference) = addInstructions(
    index,
    """
        $readUserInitiated
        invoke-static { t0 }, $AUTOMATIC_PLAYBACK_CLASS->playsNextItem(Z)Z
        move-result t0
        if-nez t0, :play_next
        sget-object t0, $unit
        return-object t0
    """,
    ExternalLabel("play_next", getInstruction(index)),
)
