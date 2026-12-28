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

private const val SUBTITLE_SYNC_ASSET = "assets/hx_subtitle_sync"

private data class SubtitleNames(
    val engineField: String,
    val turnedOffField: String,
    val playerField: String,
    val selectedField: String,
    val delayField: String,
    val cacheGetter: String,
    val cachedLinesField: String,
    val lineStartField: String,
    val lineTextField: String,
    val timeField: String,
)

private val SUBTITLE_NAMES = mapOf(
    MOVIEBOX_4_0_03 to SubtitleNames(
        engineField = "a",
        turnedOffField = "c",
        playerField = "e",
        selectedField = "h",
        delayField = "i",
        cacheGetter = "i",
        cachedLinesField = "a",
        lineStartField = "b",
        lineTextField = "d",
        timeField = "a",
    ),
)

@Suppress("unused")
val syncSubtitlesByLinePatch: Patch = patch(
    name = "Sync subtitles by line",
    description = "Adds Pick the line you hear to Subtitle Delay in the player. It lists the subtitle lines, and " +
        "tapping the one being spoken sets the delay while the video keeps playing.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(syncSubtitlesByLinePatch)

        val names = SUBTITLE_NAMES.forPatchedVersion()
        resourceFile(SUBTITLE_SYNC_ASSET, copy = false).writeText(
            "panel_id=${viewId("flSyncAdjustContainer")}\n" +
                "first_delay_id=${viewId("viewSyncAdJustaST")}\n" +
                "second_delay_id=${viewId("viewSyncAdJustaND")}\n" +
                "delay_input_id=${viewId("et_sync_adjust")}\n" +
                "first_subtitle_id=${viewId("vSubtitleTop")}\n" +
                "second_subtitle_id=${viewId("vSubtitleBottom")}\n" +
                "engine_field=${names.engineField}\n" +
                "turned_off_field=${names.turnedOffField}\n" +
                "player_field=${names.playerField}\n" +
                "selected_field=${names.selectedField}\n" +
                "delay_field=${names.delayField}\n" +
                "cache_getter=${names.cacheGetter}\n" +
                "cached_lines_field=${names.cachedLinesField}\n" +
                "line_start_field=${names.lineStartField}\n" +
                "line_text_field=${names.lineTextField}\n" +
                "time_field=${names.timeField}\n",
        )
    }
}
