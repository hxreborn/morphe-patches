/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch

@Suppress("unused")
val disableAdSdksPatch = patch(
    name = "Disable ad SDKs",
    description = "Stops Google Mobile Ads and OpenWrap from starting with the app.",
) {
    compatibleWith(AppCompatibilities.TRAINLINE)
    dependsOn(removeMobileAdsInitProviderPatch)

    execute {
        InitialiseAdsFingerprint.method.returnEarly()
    }
}
