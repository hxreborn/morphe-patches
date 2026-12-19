/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.myapk.misc.rating

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private const val NO_PROMPT_CONSTANT = "NONE"

@Suppress("unused")
val removeRatePromptPatch = patch(
    name = "Remove rate prompt",
    description = "Removes the rate prompt that opens on its own after a few app starts.",
) {
    compatibleWith(AppCompatibilities.MY_APK)

    execute {
        val decision = RatePromptDecisionFingerprint.method
        val prompt = decision.returnType

        if (classDefBy(prompt).fields.none { it.name == NO_PROMPT_CONSTANT && it.type == prompt }) {
            throw PatchException("Could not find $NO_PROMPT_CONSTANT in the rate prompt type $prompt")
        }

        decision.addInstructions(
            0,
            """
                sget-object v0, $prompt->$NO_PROMPT_CONSTANT:$prompt
                return-object v0
            """,
        )
    }
}
