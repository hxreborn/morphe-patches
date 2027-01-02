/*
 * Copyright © 2027 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gestordegastos.misc.ads

import app.morphe.patcher.Fingerprint

internal object MobileAdsMethodCallFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("loadAppOpenAd", "loadInterstitialAd", "loadBannerAd"),
)

internal object AdInstanceManagerAdFailedToLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "L"),
    strings = listOf("onAdFailedToLoad", "loadAdError"),
)

internal object YandexInterstitialAdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/interstitial/InterstitialAdLoader;",
    name = "loadAd",
    returnType = "V",
)

internal object ConsentMethodCallFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(SHOW_CONSENT_FORM, LOAD_AND_SHOW_CONSENT_FORM),
)
