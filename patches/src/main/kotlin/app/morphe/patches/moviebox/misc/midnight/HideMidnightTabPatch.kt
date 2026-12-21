/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.midnight

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val HIDDEN_HOME_TABS_ASSET = "assets/hx_hidden_home_tabs"
private const val MIDNIGHT_TAB_CODE = "Midnight"

@Suppress("unused")
val hideMidnightTabPatch: Patch = patch(
    name = "Hide Midnight tab",
    description = "Removes the Midnight 18+ tab from the home screen.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(hideMidnightTabPatch)

        resourceFile(HIDDEN_HOME_TABS_ASSET, copy = false).writeText(MIDNIGHT_TAB_CODE)
    }
}
