/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.motu.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.expo.disableOtaUpdatesPatch
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatLifetimeEntitlement

private const val ENTITLEMENT = "pro"
private const val PRODUCT = "motu_gold_lifetime"

@Suppress("unused")
val unlockGoldPatch = patch(
    name = "Unlock Gold",
    description = "Unlocks Motu Gold, including unlimited alerts, quick replies, calendar, fonts and shapes. " +
        "Disables OTA updates.",
) {
    compatibleWith(AppCompatibilities.MOTU)
    dependsOn(sharedRevenuecatExtensionPatch, removePairipProtectionPatch, disableOtaUpdatesPatch)

    execute {
        grantRevenueCatLifetimeEntitlement(ENTITLEMENT, PRODUCT)
    }
}
