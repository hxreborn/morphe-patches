/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blurwall.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops the Google Mobile Ads SDK from starting and reading the advertising ID.",
) {
    compatibleWith(AppCompatibilities.BLURWALL)

    dependsOn(removePairipProtectionPatch, removeMobileAdsInitProviderPatch)
}
