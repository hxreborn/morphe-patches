/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.ringtonemaker.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val MAX_PURCHASE_SCREENS = 16

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium, removes ads and skips the upgrade screens.",
) {
    compatibleWith(AppCompatibilities.RINGTONE_MAKER)

    execute {
        PremiumUserFingerprint.method.returnEarly(true)

        val baseType = PurchaseScreenBaseFingerprint.match().classDef.type
        purchaseScreenFingerprint(baseType).matchAll(1..MAX_PURCHASE_SCREENS).forEach {
            it.method.addInstructions(
                0,
                """
                    invoke-super/range {p0 .. p1}, $baseType->onCreate(Landroid/os/Bundle;)V
                    invoke-virtual/range {p0 .. p0}, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }
    }
}
