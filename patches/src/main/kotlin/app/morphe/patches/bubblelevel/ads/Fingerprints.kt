/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bubblelevel.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object StartAdsFingerprint : Fingerprint(
    definingClass = "Lnet/androgames/level/Level;",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/facebook/ads/AudienceNetworkAds;", name = "initialize"),
    ),
)

internal object ShowPromoBannerFingerprint : Fingerprint(
    definingClass = "Lnet/androgames/level/LevelActivity;",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;", "I", "Ljava/lang/String;"),
)

internal object ShowSettingsPromoFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("settings_promo_mode")),
)
