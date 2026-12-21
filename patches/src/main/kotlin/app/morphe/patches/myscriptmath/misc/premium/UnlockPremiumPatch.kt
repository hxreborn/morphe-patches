/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.myscriptmath.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatLifetimeEntitlement
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val ENTITLEMENT = "MyScript Math – Full Access"
private const val PRODUCT = "msmath_standard_lifetime"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all features after the free trial ends.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.MYSCRIPT_MATH)
    execute {
        grantRevenueCatLifetimeEntitlement(ENTITLEMENT, PRODUCT)
    }
}
