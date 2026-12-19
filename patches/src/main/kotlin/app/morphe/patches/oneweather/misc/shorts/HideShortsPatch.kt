/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.shorts

import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.todaycards.hideTodayCards
import app.morphe.patches.oneweather.misc.todaycards.hideTodayCardsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideShortsPatch = patch(
    name = "Hide Shorts",
    description = "Hides the 1Weather Shorts card from the Today screen.",
) {
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    dependsOn(hideTodayCardsPatch)

    execute {
        hideTodayCards("SHORTS")
    }
}
