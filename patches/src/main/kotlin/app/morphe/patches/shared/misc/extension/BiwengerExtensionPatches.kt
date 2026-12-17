/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val biwengerFetchRewriteExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/biwenger-fetch-rewrite.mpe")
}

internal val biwengerRemoveAdsExtensionPatch = patch {
    dependsOn(biwengerFetchRewriteExtensionPatch)
    extendWithLicensed("extensions/hxreborn/biwenger-remove-ads.mpe")
}

internal val biwengerUnlockPremiumExtensionPatch = patch {
    dependsOn(biwengerFetchRewriteExtensionPatch)
    extendWithLicensed("extensions/hxreborn/biwenger-unlock-premium.mpe")
}
