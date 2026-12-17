/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blossomblast.misc.moves

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.blossomblast.shared.MODIFIERS
import app.morphe.patches.blossomblast.shared.blossomBlastModifiersPatch
import app.morphe.patches.blossomblast.shared.replaceStringArrayStub
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val INCREASE_STARTING_MOVES_SKILL = 2
private const val EXTRA_MOVES = 5

@Suppress("unused")
val addExtraMovesPatch = patch(
    name = "Add extra moves",
    description = "Starts every level with five extra moves.",
) {
    compatibleWith(AppCompatibilities.BLOSSOM_BLAST_SAGA)
    availability(requireArm64StandardInstall)
    dependsOn(blossomBlastModifiersPatch)

    execute {
        mutableClassDefBy(MODIFIERS).replaceStringArrayStub(
            "movesCommands",
            listOf("skill.add $INCREASE_STARTING_MOVES_SKILL $EXTRA_MOVES"),
        )
    }
}
