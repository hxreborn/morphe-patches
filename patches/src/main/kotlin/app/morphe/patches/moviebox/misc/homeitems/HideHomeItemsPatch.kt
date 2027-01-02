/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.homeitems

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val HIDDEN_HOME_ITEMS_ASSET = "assets/hx_hidden_home_items"

@Suppress("unused")
val hideHomeItemsPatch: Patch = patch(
    name = "Hide Home categories and rows",
    description = "Hides the Home categories, Home rows and the ShortTV and NovelHub tabs you pick in the " +
        "patches menu.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(hideHomeItemsPatch)

        resourceFile(HIDDEN_HOME_ITEMS_ASSET, copy = false).writeText("")
    }
}
