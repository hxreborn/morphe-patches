/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.albo.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro and Max features. Import limits are not included.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ALBO)
    dependsOn(removePairipProtectionPatch)

    execute {
        grantRevenueCatEntitlements("Pro" to "albo_pro_monthly", "max" to "albo_max_monthly")
    }
}
