/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.downloads

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.moviebox.shared.resourceIdHex
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val SAVE_DOWNLOADS_ASSET = "assets/hx_save_downloads"

@Suppress("unused")
val saveDownloadsPatch: Patch = patch(
    name = "Save downloads to phone",
    description = "Adds Save to phone to Downloads. It copies finished movies and episodes to " +
        "Movies/MovieBox or a folder you pick, where any video player can open them.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(saveDownloadsPatch)

        resourceFile(SAVE_DOWNLOADS_ASSET, copy = false).writeText(
            "transfer_button_id=${viewId("tv_transfer")}\n" +
                "speed_up_button_id=${viewId("speedUpTip")}\n" +
                "title_id=${viewId("tv_title")}\n" +
                "save_icon_id=${resourceIdHex(ResourceType.DRAWABLE, "ic_post_download_new")}\n",
        )
    }
}
