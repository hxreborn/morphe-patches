/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.ads

import app.morphe.patcher.Fingerprint

internal object AreAdsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/ads/impl/entity/AdsInitializationEntity;",
    name = "areAdsAvailable",
    returnType = "Z",
    parameters = listOf(
        "Z",
        "Lcom/tradingview/tradingviewapp/feature/ads/api/model/toggle/AdsConfigToggleInfo;",
        "J",
        "J",
    ),
)
