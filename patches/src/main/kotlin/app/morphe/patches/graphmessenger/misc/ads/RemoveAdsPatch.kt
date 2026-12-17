/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.graphmessenger.misc.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.graphmessenger.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.graphmessenger.shared.licenseCheck
import app.morphe.patches.graphmessenger.shared.overrideResultsOf
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, interstitial, native, app open and rewarded ads, " +
        "Graph's own promotions, Telegram sponsored messages and the proxy sponsor channel.",
) {
    compatibleWith(AppCompatibilities.GRAPH_MESSENGER)
    availability(requireArm64)

    dependsOn(spoofSignaturePatch, removeMobileAdsInitProviderPatch, removeAdNetworkProvidersPatch)

    execute {
        LicenseCheckFingerprint.matchAll().forEach { it.method.overrideResultsOf(licenseCheck, 1) }

        AdSdkInitFingerprint.method.returnEarly()
        SponsoredMessagesReadParamsFingerprint.method.returnEarly()
        SponsoredPeersReadParamsFingerprint.method.returnEarly()
        PromoDataRequestFingerprint.method.returnEarly()
    }
}
