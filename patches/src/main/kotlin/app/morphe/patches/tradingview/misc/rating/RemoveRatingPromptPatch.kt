/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.rating

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.addInstructionsWhenSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val REMOVE_RATING_PROMPT_KEY = "remove_rating_prompt"

@Suppress("unused")
val removeRatingPromptPatch: Patch = patch(
    name = "Remove rating prompt",
    description = "Removes the star rating dialog that opens at launch.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("removeRatingPrompt", removeRatingPromptPatch)
        LaunchRatingPromptFingerprint.method.addInstructionsWhenSwitchOn(
            REMOVE_RATING_PROMPT_KEY,
            """
                sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object t0
            """,
        )
    }
}
