/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.limits

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val RAISED_FAVORITE_PEN_LIMIT = 100
private const val CUSTOM_PAPER_COLOR_LIMIT = 50

@Suppress("unused")
val raiseFavoriteLimitsPatch = patch(
    name = "Raise pen and color limits",
    description = "Raises the favorite pen limit from $FAVORITE_PEN_LIMIT to $RAISED_FAVORITE_PEN_LIMIT " +
        "and the custom paper color limit from $PAPER_COLOR_LIMIT to $CUSTOM_PAPER_COLOR_LIMIT.",
) {
    compatibleWith(AppCompatibilities.NOTEIN)

    execute {
        FavoritePenLimitFingerprint.let { fingerprint ->
            val limitCheck = fingerprint.instructionMatches.first().index
            val limitRegister = fingerprint.method.getInstruction<TwoRegisterInstruction>(limitCheck).registerB
            fingerprint.method.addInstruction(limitCheck, "const/16 v$limitRegister, $RAISED_FAVORITE_PEN_LIMIT")
        }

        FavoritePenListTrimFingerprint.let { fingerprint ->
            val trimLimit = fingerprint.instructionMatches[2].index
            val limitRegister = fingerprint.method.getInstruction<OneRegisterInstruction>(trimLimit).registerA
            fingerprint.method.replaceInstruction(trimLimit, "const/16 v$limitRegister, $RAISED_FAVORITE_PEN_LIMIT")
        }

        PaperColorLimitFingerprint.let { fingerprint ->
            val limitLiteral = fingerprint.instructionMatches.first().index
            val limitRegister = fingerprint.method.getInstruction<OneRegisterInstruction>(limitLiteral).registerA
            fingerprint.method.replaceInstruction(limitLiteral, "const/16 v$limitRegister, $CUSTOM_PAPER_COLOR_LIMIT")
        }
    }
}
