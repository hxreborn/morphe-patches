/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.sponsored

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.todaycards.removeHiddenTodayCardsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideSponsoredStoriesPatch: Patch = patch(
    name = "Hide sponsored stories and promos",
    description = "Hides the sponsored stories feed and the promo card carousel from the Today screen.",
) {
    dependsOn(removeHiddenTodayCardsPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("hideSponsoredStories", hideSponsoredStoriesPatch)
    }
}
