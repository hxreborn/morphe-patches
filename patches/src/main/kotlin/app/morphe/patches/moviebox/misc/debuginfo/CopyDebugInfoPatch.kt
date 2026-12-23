/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.debuginfo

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
import app.morphe.patches.shared.misc.patchesmenu.patchesBundleVersion
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val DEBUG_INFO_ASSET = "assets/hx_debug_info"

@Suppress("unused")
val copyDebugInfoPatch: Patch = patch(
    name = "Copy debug info",
    description = "Adds a Debug info button to the player's top bar and, with Save downloads to phone, a Copy debug " +
        "info row to Save to phone in Downloads. The report copies app, device and network details plus the " +
        "source and server of each stream and download quality, leaves out IP addresses and opens the share sheet.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(copyDebugInfoPatch)

        resourceFile(DEBUG_INFO_ASSET, copy = false).writeText(
            "help_button_id=${viewId("tvFeedback")}\n" +
                "tv_button_id=${viewId("tvPro")}\n" +
                "download_view_id=${viewId("tvDownloadView")}\n" +
                "unlock_hd_id=${viewId("tvUnlockHD")}\n" +
                "title_id=${viewId("vd_title")}\n" +
                "icon_id=${resourceIdHex(ResourceType.DRAWABLE, "abc_ic_menu_copy_mtrl_am_alpha")}\n" +
                "patches_version=${patchesBundleVersion()}\n",
        )
    }
}
