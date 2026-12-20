/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.opal.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatLifetimeEntitlement
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch

private const val ENTITLEMENT = "premium_tier_1"
private const val PRODUCT = "premium_tier_1_lifetime"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Opal Pro.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.OPAL)
    dependsOn(removePairipProtectionPatch)

    execute {
        grantRevenueCatLifetimeEntitlement(ENTITLEMENT, PRODUCT)

        BlockScreenCategoryConstructorFingerprint.method.apply {
            val isProParameterIndex = parameterTypes.indexOfFirst { it == "Z" }
            if (isProParameterIndex < 0) throw PatchException("BlockScreenCategoryUiModel has no boolean parameter")
            addInstructions(0, "const/4 ${parameterRegister(isProParameterIndex)}, 0x0")
        }
    }
}
