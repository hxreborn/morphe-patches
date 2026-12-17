/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Disables banner, interstitial, and native ads.",
) {
    compatibleWith(AppCompatibilities.GAMMA_SCAN)

    execute {
        BannerAdLoadFingerprint.matchOrNull()?.method?.returnEarly()
        InterstitialAdLoadFingerprint.matchOrNull()?.method?.returnEarly()
        NativeAdLoadFingerprint.method.returnEarly()
    }
}
