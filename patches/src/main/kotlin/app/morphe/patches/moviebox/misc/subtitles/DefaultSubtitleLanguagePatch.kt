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
import app.morphe.patches.moviebox.shared.MOVIEBOX_4_0_03
import app.morphe.patches.moviebox.shared.forPatchedVersion
import app.morphe.patches.moviebox.shared.viewId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val SUBTITLES_OFF_ASSET = "assets/hx_subtitles_off"

private data class SubtitleControlNames(
    val managerHolderClass: String,
    val listenerClass: String,
    val shownMethod: String,
    val switchMethod: String,
)

private val SUBTITLE_CONTROL_NAMES = mapOf(
    MOVIEBOX_4_0_03 to SubtitleControlNames(
        managerHolderClass = "com.transsion.subtitle.h\$a",
        listenerClass = "xv.c",
        shownMethod = "f",
        switchMethod = "Q",
    ),
)

@Suppress("unused")
val defaultSubtitleLanguagePatch: Patch = patch(
    name = "Default subtitle language",
    description = "Adds a subtitle language to choose in hxreborn patches, or Off. New videos " +
        "start with it, and with English when a video lacks it.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(defaultSubtitleLanguagePatch)

        val names = SUBTITLE_CONTROL_NAMES.forPatchedVersion()
        resourceFile(SUBTITLES_OFF_ASSET, copy = false).writeText(
            "panel_id=${viewId("flSyncAdjustContainer")}\n" +
                "manager_holder_class=${names.managerHolderClass}\n" +
                "listener_class=${names.listenerClass}\n" +
                "shown_method=${names.shownMethod}\n" +
                "switch_method=${names.switchMethod}\n",
        )
    }
}
