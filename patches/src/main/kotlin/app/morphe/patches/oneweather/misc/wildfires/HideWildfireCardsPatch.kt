/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.wildfires

import app.morphe.patcher.patch.patch
import app.morphe.patches.oneweather.misc.todaycards.hideTodayCards
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideWildfireCardsPatch = patch(
    name = "Hide wildfire cards",
    description = "Hides the wildfire cards from the Today screen, even when a fire is close to you. " +
        "Keeps official weather alerts.",
    default = false,
) {
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        hideTodayCards("ACTIVE_WILD_FIRES", "WILDFIRE_NEAR_YOU")
    }
}
