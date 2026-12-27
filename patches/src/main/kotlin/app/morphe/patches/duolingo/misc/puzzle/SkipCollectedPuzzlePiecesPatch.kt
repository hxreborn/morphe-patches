/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.puzzle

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

@Suppress("unused")
val skipCollectedPuzzlePiecesPatch: Patch = patch(
    name = "Skip collected puzzle pieces",
    description = "Gives puzzle pieces you don't own yet after lessons. Works in avatar collection events. " +
        "After you finish every puzzle, lessons award duplicates again. Pieces bought in the shop are unchanged.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("skipCollectedPuzzlePieces", skipCollectedPuzzlePiecesPatch)

        val rollMethod = RollPuzzlePieceFingerprint.method
        rollMethod.addInstructions(
            0,
            """
                if-nez p3, :original
                invoke-static { }, $PATCH_SETTINGS_CLASS->areCollectedPuzzlePiecesSkipped()Z
                move-result t0
                if-eqz t0, :original
                const/4 t0, 0x1
                invoke-virtual { p0, p1, p2, t0 }, $rollMethod
                move-result-object t0
                if-eqz t0, :original
                return-object t0
            """,
            ExternalLabel("original", rollMethod.getInstruction(0)),
        )
    }
}
