/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val aliexpressSettingsExtensionPatch = patch {
    dependsOn(sharedDimensionsExtensionPatch, sharedPatchesMenuExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-settings.mpe")
}

internal val aliexpressRemoveSponsoredItemsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-remove-sponsored-items.mpe")
}

internal val aliexpressRemoveBundleDealsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-remove-bundle-deals.mpe")
}

internal val aliexpressShowPriceRangesExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-show-price-ranges.mpe")
}

internal val aliexpressRewardsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-rewards.mpe")
}

internal val aliexpressCollectDailyCoinsExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-collect-daily-coins.mpe")
}

internal val aliexpressUseDailySpinExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-use-daily-spin.mpe")
}

internal val aliexpressClaimGoGoMatchCheckInExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-claim-gogo-match-check-in.mpe")
}

internal val aliexpressChooseCheckoutCurrencyExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-choose-checkout-currency.mpe")
}

internal val aliexpressEnableImageSavingExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-enable-image-saving.mpe")
}

internal val aliexpressFloatingNavigationBarExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch, sharedGlassNavigationExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-floating-navigation-bar.mpe")
}

internal val aliexpressHideNavigationButtonsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-hide-navigation-buttons.mpe")
}

internal val aliexpressSanitizeSharingLinksExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-sanitize-sharing-links.mpe")
}

internal val aliexpressRemovePromotionalNotificationsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-remove-promotional-notifications.mpe")
}

internal val aliexpressFixBackNavigationExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/aliexpress-fix-back-navigation.mpe")
}
