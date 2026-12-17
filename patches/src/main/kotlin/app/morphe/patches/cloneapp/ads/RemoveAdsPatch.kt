/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cloneapp.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.failAdMobLoadsPatch
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes splash, banner, native and interstitial ads, including the ad shown when a " +
        "cloned app opens, and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.CLONE_APP)

    dependsOn(failAdMobLoadsPatch, removeMobileAdsInitProviderPatch)

    execute {
        SplashAdEligibilityFingerprint.method.returnEarly(false)
        OtherAdEligibilityFingerprint.method.returnEarly(false)
        AdConsentAndInitFingerprint.method.returnEarly()
        EmbeddedAdsFlagFingerprint.matchAll(2..2).forEach { it.method.returnEarly(false) }
    }
}
