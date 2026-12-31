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
import app.morphe.patches.shared.misc.ads.failAdMobLoads
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProvider
import app.morphe.patches.shared.misc.ads.reportLoadFailures
import app.morphe.patches.shared.misc.extension.sharedAdmobExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val NEXT_GEN_COMMON = "Lcom/google/android/libraries/ads/mobile/sdk/common"
private const val NEXT_GEN_LOAD_ERROR = "$NEXT_GEN_COMMON/LoadAdError;"
private const val NEXT_GEN_ERROR_CODE = "$NEXT_GEN_COMMON/LoadAdError\$ErrorCode;"

private fun failNextGenAdLoads() {
    NextGenFullScreenAdLoadFingerprint.matchAll(4..4).forEach { match ->
        match.method.addInstructions(
            0,
            """
                sget-object v0, $NEXT_GEN_ERROR_CODE->NO_FILL:$NEXT_GEN_ERROR_CODE
                const-string v1, "No fill"
                const/4 v2, 0x0
                new-instance v3, $NEXT_GEN_LOAD_ERROR
                invoke-direct { v3, v0, v1, v2 }, $NEXT_GEN_LOAD_ERROR-><init>(${NEXT_GEN_ERROR_CODE}Ljava/lang/String;$NEXT_GEN_COMMON/ResponseInfo;)V
                invoke-interface { p2, v3 }, $NEXT_GEN_COMMON/AdLoadCallback;->onAdFailedToLoad($NEXT_GEN_LOAD_ERROR)V
                return-void
            """,
        )
    }
    NextGenBannerLoadAdFingerprint.method.returnEarly()
}

private fun failLegacyAdLoads() {
    failAdMobLoads()
    removeMobileAdsInitProvider()

    (RewardedAdLoadFingerprint.matchAll(2..2) + RewardedInterstitialAdLoadFingerprint.matchAll(2..2)).reportLoadFailures()
    BannerLoadAdFingerprint.method.returnEarly()
}

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes app open, banner, interstitial and rewarded ads and the ad consent form.",
) {
    compatibleWith(AppCompatibilities.TUNNELDOOM_VPN)

    dependsOn(
        removePairipProtectionPatch,
        sharedAdmobExtensionPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        if (NextGenBannerLoadAdFingerprint.matchOrNull() != null) {
            failNextGenAdLoads()
        } else {
            failLegacyAdLoads()
        }
        ConsentInfoUpdateFingerprint.method.returnEarly()
    }
}
