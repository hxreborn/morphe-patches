/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musixmatch.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val ENTITLEMENT = "community_premium"
private const val PRODUCT = "com.musixmatch.offers.removeads.autorenewable.oneyear.1582713041"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks offline lyrics, animated backgrounds and Android Auto lyrics.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.MUSIXMATCH)
    execute {
        grantRevenueCatEntitlements(ENTITLEMENT to PRODUCT)
    }
}
