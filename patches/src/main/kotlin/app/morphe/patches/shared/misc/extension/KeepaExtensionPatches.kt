/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val keepaSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, sharedPatchesAboutExtensionPatch, sharedHostedComponentsExtensionPatch, sharedNightModeExtensionPatch)
    extendWithLicensed("extensions/hxreborn/keepa-settings.mpe")
}

internal val keepaMultipleAccountsExtensionPatch = patch {
    dependsOn(keepaSettingsExtensionPatch, sharedNightModeExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/keepa-multiple-accounts.mpe")
}

internal val keepaWishlistSyncExtensionPatch = patch {
    dependsOn(keepaSettingsExtensionPatch, sharedHostedComponentsExtensionPatch, sharedStreamsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/keepa-wishlist-sync.mpe")
}
