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
    extendWith("extensions/hxreborn/aliexpress-settings.mpe")
}

internal val aliexpressRemoveSponsoredItemsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-remove-sponsored-items.mpe")
}

internal val aliexpressRemoveBundleDealsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-remove-bundle-deals.mpe")
}

internal val aliexpressRewardsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-rewards.mpe")
}

internal val aliexpressCollectDailyCoinsExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-collect-daily-coins.mpe")
}

internal val aliexpressUseDailySpinExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-use-daily-spin.mpe")
}

internal val aliexpressClaimGoGoMatchCheckInExtensionPatch = patch {
    dependsOn(aliexpressRewardsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-claim-gogo-match-check-in.mpe")
}

internal val aliexpressEnableImageSavingExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-enable-image-saving.mpe")
}

internal val aliexpressFloatingNavigationBarExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch, sharedGlassNavigationExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-floating-navigation-bar.mpe")
}

internal val aliexpressHideNavigationButtonsExtensionPatch = patch {
    dependsOn(aliexpressSettingsExtensionPatch)
    extendWith("extensions/hxreborn/aliexpress-hide-navigation-buttons.mpe")
}
