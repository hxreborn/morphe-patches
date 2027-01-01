/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.myapk.misc.rating

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.zipoapps.noPromptConstant

@Suppress("unused")
val removeRatePromptPatch = patch(
    name = "Remove rate prompt",
    description = "Removes the rate prompt that opens on its own after a few app starts.",
) {
    compatibleWith(AppCompatibilities.MY_APK)

    execute {
        val decision = RatePromptDecisionFingerprint.method

        decision.addInstructions(
            0,
            """
                sget-object v0, ${noPromptConstant(decision.returnType)}
                return-object v0
            """,
        )
    }
}
