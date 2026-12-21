/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

private const val ADD_ROW_WINDOW = 12

internal object BannerAdLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/gms/ads/BaseAdView;", name = "loadAd"),
    ),
)

internal object InterstitialAdLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
            name = "load",
        ),
    ),
)

internal object NativeAdLoadFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("load_native_ads")),
)

internal object RemoveAdsRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "remove_ads"),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            location = MatchAfterWithin(ADD_ROW_WINDOW),
        ),
    ),
)
