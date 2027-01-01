/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.subtitles

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val SEARCH_LANGUAGES_ASSET = "assets/hx_subtitle_search_languages"

@Suppress("unused")
val chooseSubtitleSearchLanguagesPatch: Patch = patch(
    name = "Choose subtitle search languages",
    description = "Adds Persian to the player's subtitle search. " +
        "You can hide the other languages in hxreborn patches.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(chooseSubtitleSearchLanguagesPatch)

        resourceFile(SEARCH_LANGUAGES_ASSET, copy = false).writeText("panel_id=${viewId("flSyncAdjustContainer")}\n")
    }
}
