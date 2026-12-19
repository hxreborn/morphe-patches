/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.athan.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.BannerLoadAdFingerprint
import app.morphe.patches.shared.misc.ads.failAdMobLoadsPatch
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, native, app open and interstitial ads, including the ad shown before " +
        "sharing.",
) {
    compatibleWith(AppCompatibilities.ATHAN)

    dependsOn(spoofSignaturePatch, failAdMobLoadsPatch, removeMobileAdsInitProviderPatch)

    execute {
        BannerLoadAdFingerprint.method.returnEarly()
        MobileAdsSetRequestConfigurationFingerprint.method.returnEarly()
        MobileAdsSetAppVolumeFingerprint.method.returnEarly()

        InterstitialBeforeActionFingerprint.method.addInstructions(
            0,
            """
                if-eqz p3, :done
                invoke-interface { p3 }, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
                :done
                return-void
            """,
        )
    }
}
