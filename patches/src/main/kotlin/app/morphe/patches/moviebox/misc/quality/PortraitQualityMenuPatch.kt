/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.quality

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val PORTRAIT_QUALITY_ASSET = "assets/hx_portrait_quality"

@Suppress("unused")
val portraitQualityMenuPatch: Patch = patch(
    name = "Portrait quality menu",
    description = "Adds a button to the portrait player that opens the quality list of the fullscreen player.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(portraitQualityMenuPatch)

        resourceFile(PORTRAIT_QUALITY_ASSET, copy = false).writeText(
            "landscape_button_id=${viewId("tv_land_bitrate")}\nportrait_time_id=${viewId("tv_middle_time")}\n",
        )
    }
}
