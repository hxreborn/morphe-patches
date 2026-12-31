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
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

@Suppress("unused")
val defaultSubtitleLanguagePatch: Patch = patch(
    name = "Default subtitle language",
    description = "Adds a subtitle language to choose in hxreborn patches. New videos start with it, " +
        "and with English when a video lacks it.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(defaultSubtitleLanguagePatch)
    }
}
