/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audiobookunlimited.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.hermes.hermesPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.expo.disableOtaUpdatesPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatLifetimeEntitlement
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch

private const val ENTITLEMENT = "Unlimited Books"
private const val PRODUCT = "kindle_lifetime_notrial"

private const val ONBOARDING_REPLACES_WITH_PAYWALL =
    "44 02 03 01 BE 91 01 F6 0F 01 00 6E 01 02 03 01"
private const val ONBOARDING_REPLACES_WITH_HOME =
    "44 02 03 01 BE 91 01 62 A7 00 00 6E 01 02 03 01"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Unlimited Books and skips the subscription offer shown after onboarding. " +
        "Disables OTA updates.",
) {
    dependsOn(sharedRevenuecatExtensionPatch)
    compatibleWith(AppCompatibilities.AUDIOBOOK_UNLIMITED)
    dependsOn(
        removePairipProtectionPatch,
        disableOtaUpdatesPatch,
        hermesPatch {
            setOf(ONBOARDING_REPLACES_WITH_PAYWALL to ONBOARDING_REPLACES_WITH_HOME)
        },
    )
    execute {
        grantRevenueCatLifetimeEntitlement(ENTITLEMENT, PRODUCT)
    }
}
