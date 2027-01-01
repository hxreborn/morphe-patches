/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.prompts

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.DISABLE_PROMPTS
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.shared.forceServerFlags

@Suppress("unused")
val disablePromptsPatch: Patch = patch(
    name = "Disable prompts",
    description = "Removes update screens, the age survey, Google Play rating requests and the release notes banner.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disablePrompts", disablePromptsPatch)
        forceServerFlags(
            listOf(DISABLE_PROMPTS),
            enabled = false,
            "isForceUpgradeFlowEnabled",
            "isFlexUpgradeFlowEnabled",
            "isDemographicSurveyEnabled",
            "isPlayStoreRatingFlowEnabled",
            "isWhatsNewReleaseNoteBannerEnabled",
        )
    }
}
