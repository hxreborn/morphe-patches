/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.one4home.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks One4Home Pro and the collector Pals.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ONE4HOME)

    execute {
        val proBillingStateConstructor = ProBillingStateToStringFingerprint.match()
            .classDef.methods.single { it.name == "<init>" }
        val proSourceType = proBillingStateConstructor.parameterTypes[1]

        proBillingStateConstructor.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const-string p2, "LIFETIME"
                invoke-static { p2 }, $proSourceType->valueOf(Ljava/lang/String;)$proSourceType
                move-result-object p2
            """,
        )

        val palAccessCheck = HomePalCatalogFingerprint.match()
            .classDef.methods.single { it.returnType == "Z" }

        palAccessCheck.returnEarly(true)
    }
}
