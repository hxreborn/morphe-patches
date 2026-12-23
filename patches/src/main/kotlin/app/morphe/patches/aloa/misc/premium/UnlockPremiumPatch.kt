/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aloa.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val ENTITLEMENT_ID = "subscribed"
private const val ENTITLEMENT_CLASS = "Lcom/superwall/sdk/models/entitlements/Entitlement;"
private const val ACTIVE_STATUS_CLASS = "Lcom/superwall/sdk/models/entitlements/SubscriptionStatus\$Active;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks conversations, tutor lessons and roadmaps.",
) {
    compatibleWith(AppCompatibilities.ALOA)

    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        SetSubscriptionStatusFingerprint.method.addInstructions(
            0,
            """
                new-instance t0, $ENTITLEMENT_CLASS
                const-string p1, "$ENTITLEMENT_ID"
                invoke-direct { t0, p1 }, $ENTITLEMENT_CLASS-><init>(Ljava/lang/String;)V
                invoke-static { t0 }, Ljava/util/Collections;->singleton(Ljava/lang/Object;)Ljava/util/Set;
                move-result-object t0
                new-instance p1, $ACTIVE_STATUS_CLASS
                invoke-direct { p1, t0 }, $ACTIVE_STATUS_CLASS-><init>(Ljava/util/Set;)V
            """,
        )
    }
}
