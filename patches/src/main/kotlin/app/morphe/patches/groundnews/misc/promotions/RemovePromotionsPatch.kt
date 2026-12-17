/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.groundnews.misc.promotions

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removePromotionsPatch = patch(
    name = "Remove promotions",
    description = "Removes subscription promotions from the main screen.",
) {
    compatibleWith(AppCompatibilities.GROUND_NEWS)

    execute {
        SubscriptionBannerVisibilityFingerprint.method.returnEarly(false)
    }
}
