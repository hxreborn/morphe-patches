/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val tradingviewAppliedPatchesExtensionPatch = patch {
    extendWith("extensions/hxreborn/tradingview-applied-patches.mpe")
}

internal val tradingviewSettingsExtensionPatch = patch {
    dependsOn(
        tradingviewAppliedPatchesExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedGlassNavigationExtensionPatch,
    )
    extendWith("extensions/hxreborn/tradingview-settings.mpe")
}

internal val tradingviewDisableAnalyticsExtensionPatch = patch {
    extendWith("extensions/hxreborn/tradingview-disable-analytics.mpe")
}

internal val tradingviewUnlockChartFeaturesExtensionPatch = patch {
    extendWith("extensions/hxreborn/tradingview-unlock-chart-features.mpe")
}

internal val tradingviewHideWatchlistBarExtensionPatch = patch {
    extendWith("extensions/hxreborn/tradingview-hide-watchlist-bar.mpe")
}
