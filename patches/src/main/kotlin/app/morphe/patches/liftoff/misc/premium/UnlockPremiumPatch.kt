/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.liftoff.misc.premium

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.liftoff.misc.settings.LIFTOFF_PATCH_SETTINGS_CLASS
import app.morphe.patches.liftoff.misc.settings.markPatchApplied
import app.morphe.patches.liftoff.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch

private const val ENTITLEMENT = "gymbros_plus_v1"
private const val PRODUCT = "gymbros_plus_v1"
@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks rank analysis, bodygraph, full chart history and nutrition tools. " +
        "Requires a Liftoff account.",
) {
    dependsOn(sharedRevenuecatExtensionPatch)
    dependsOn(patchesSettingsPatch)
    compatibleWith(AppCompatibilities.LIFTOFF)

    execute {
        markPatchApplied("unlockPremium", unlockPremiumPatch)
        grantRevenueCatEntitlements(
            ENTITLEMENT to PRODUCT,
            enabledMethod = "$LIFTOFF_PATCH_SETTINGS_CLASS->isPremiumUnlocked()Z",
        )
    }
}
