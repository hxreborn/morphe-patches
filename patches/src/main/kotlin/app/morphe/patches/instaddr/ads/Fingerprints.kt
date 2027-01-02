/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.instaddr.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val MAIN_ACTIVITY = "Lair/kukulive/mailnow/MainActivity;"

internal object ShowBannerFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/internal/consent_sdk/",
            parameters = emptyList(),
            returnType = "Z",
        ),
        methodCall(smali = "Landroid/app/Activity;->runOnUiThread(Ljava/lang/Runnable;)V"),
    ),
)

internal object StartMobileAdsFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    filters = listOf(methodCall(definingClass = "Lcom/google/android/gms/ads/MobileAds;")),
)
