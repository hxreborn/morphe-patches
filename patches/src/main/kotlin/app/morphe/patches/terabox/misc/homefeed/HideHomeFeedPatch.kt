/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.homefeed

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.settings.HOME_FEED_HIDDEN
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch

@Suppress("unused")
val hideHomeFeedPatch: Patch = patch(
    name = "Hide home feed",
    description = "Removes recommended videos from Home and suggested titles from the search box.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideHomeFeed", hideHomeFeedPatch)
        HomeFeedAvailableFingerprint.method.overrideWhenEnabled(HOME_FEED_HIDDEN) { returnEarly(false) }
        SearchSuggestionsRequestFingerprint.method.overrideWhenEnabled(HOME_FEED_HIDDEN) { returnEarly() }
    }
}
