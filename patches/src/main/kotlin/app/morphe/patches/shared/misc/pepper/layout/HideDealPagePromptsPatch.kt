/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

@Suppress("unused")
val hideDealPagePromptsPatch: Patch = patch(
    name = "Hide deal page prompts",
    description = "Removes the Never miss a deal alert suggestions and the vote prompt from deal pages.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        DealAlertSuggestionsSectionFingerprint.match().skipSection()
        DealVotePromptFingerprint.method.returnEarly(null)
        markPatchApplied("hideDealPagePrompts", hideDealPagePromptsPatch)
    }
}
