/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.playerpro.misc.rating

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removeRatingPromptPatch = patch(
    name = "Remove rating prompt",
    description = "Removes the dialog that asks for a 5-star rating.",
) {
    compatibleWith(AppCompatibilities.PLAYER_PRO)

    execute {
        HasRatedFingerprint.match().let { match ->
            val hasRated = match.instructionMatches.last()
            val register = hasRated.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(hasRated.index + 1, "const/4 v$register, 0x1")
        }
    }
}
