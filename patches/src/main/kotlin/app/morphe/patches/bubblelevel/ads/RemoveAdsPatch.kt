/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bubblelevel.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.bubblelevel.misc.shield.keepSensorValuesPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the banner, the full-screen ads and the promotions for the developer's other apps.",
) {
    compatibleWith(AppCompatibilities.BUBBLE_LEVEL)

    dependsOn(keepSensorValuesPatch)

    execute {
        StartAdsFingerprint.method.returnEarly()
        ShowPromoBannerFingerprint.method.returnEarly()
        ShowSettingsPromoFingerprint.method.returnEarly(false)
    }
}
