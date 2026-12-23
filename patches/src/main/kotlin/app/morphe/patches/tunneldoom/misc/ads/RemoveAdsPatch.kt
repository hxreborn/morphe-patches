/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tunneldoom.misc.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.BannerLoadAdFingerprint
import app.morphe.patches.shared.misc.ads.ConsentInfoUpdateFingerprint
import app.morphe.patches.shared.misc.ads.failAdMobLoadsPatch
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val REPORT_LOAD_FAILURE =
    "Lapp/hxreborn/extension/shared/ads/AdMobLoadFailure;->report(Ljava/lang/Object;)V"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes app open, banner, interstitial and rewarded ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.TUNNELDOOM_VPN)

    dependsOn(
        removePairipProtectionPatch,
        failAdMobLoadsPatch,
        removeMobileAdsInitProviderPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        val rewardedAds = RewardedAdLoadFingerprint.matchAll(2..2)
        val rewardedInterstitials = RewardedInterstitialAdLoadFingerprint.matchAll(2..2)
        (rewardedAds + rewardedInterstitials).forEach { match ->
            match.method.addInstructions(
                0,
                "invoke-static { p${match.method.parameters.size - 1} }, $REPORT_LOAD_FAILURE\n" +
                    "return-void",
            )
        }

        BannerLoadAdFingerprint.method.returnEarly()
        ConsentInfoUpdateFingerprint.method.returnEarly()
    }
}
