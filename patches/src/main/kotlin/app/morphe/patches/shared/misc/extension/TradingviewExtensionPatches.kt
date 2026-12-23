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
    extendWithLicensed("extensions/hxreborn/tradingview-applied-patches.mpe")
}

internal val tradingviewSettingsExtensionPatch = patch {
    dependsOn(
        tradingviewAppliedPatchesExtensionPatch,
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedGlassNavigationExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/tradingview-settings.mpe")
}

internal val tradingviewDisableAnalyticsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/tradingview-disable-analytics.mpe")
}

internal val tradingviewUnlockChartFeaturesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/tradingview-unlock-chart-features.mpe")
}

internal val tradingviewHideWatchlistBarExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/tradingview-hide-watchlist-bar.mpe")
}

internal val tradingviewMaterialYouColorsExtensionPatch = patch {
    dependsOn(
        tradingviewSettingsExtensionPatch,
        sharedColorResourceTableExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch,
    )
    extendWithLicensed("extensions/hxreborn/tradingview-material-you-colors.mpe")
}
