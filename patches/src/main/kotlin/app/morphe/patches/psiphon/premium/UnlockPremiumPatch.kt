/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.psiphon.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.psiphonUnlockPremiumExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/psiphon/premium/PlayPurchases;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all regions. Removes ads and the upgrade button.",
) {
    dependsOn(psiphonUnlockPremiumExtensionPatch)
    compatibleWith(AppCompatibilities.PSIPHON)
    execute {
        PlayPurchasesResponseFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS->withSyntheticSubscription(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )

        SubscriptionExpectedFingerprint.method.returnEarly(false)
    }
}
