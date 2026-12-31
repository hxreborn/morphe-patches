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

private const val SUBTITLE_FILE_ASSET = "assets/hx_subtitle_file"

@Suppress("unused")
val openSubtitleFilesPatch: Patch = patch(
    name = "Open subtitle files",
    description = "Adds Open .srt file below the player's subtitle list. It loads a subtitle file from the phone, " +
        "and MovieBox keeps it for that video.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(openSubtitleFilesPatch)

        resourceFile(SUBTITLE_FILE_ASSET, copy = false).writeText(
            "panel_id=${viewId("flSyncAdjustContainer")}\n" +
                "list_footer_id=${viewId("tvText")}\n" +
                "empty_list_container_id=${viewId("fl_subtitle_container")}\n" +
                "empty_list_button_id=${viewId("tv_download")}\n" +
                "empty_list_option_id=${viewId("ll_select")}\n" +
                "fragment_tag_id=${viewId("fragment_container_view_tag")}\n",
        )
    }
}
