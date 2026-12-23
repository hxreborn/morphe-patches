/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvtools.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.atvtools.misc.fix.signature.disableSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all features and removes the ads.",
) {
    compatibleWith(AppCompatibilities.ATVTOOLS)
    dependsOn(disableSignatureCheckPatch, spoofCertificateHeaderPatch)

    execute {
        val purchaseType = PurchaseToStringFingerprint.match().classDef.type

        BillingHelperConstructorFingerprint.match().apply {
            val (_, _, purchasesFlowStore) = instructionMatches
            val purchasesFlowField = purchasesFlowStore.fieldReference

            method.apply {
                val index = purchasesFlowStore.index + 1
                addInstructions(
                    index,
                    """
                        new-instance t0, $purchaseType
                        const-string t1, "{}"
                        const-string t2, "morphe"
                        invoke-direct { t0, t1, t2 }, $purchaseType-><init>(Ljava/lang/String;Ljava/lang/String;)V
                        invoke-static { t0 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                        move-result-object t1
                        invoke-static { t1 }, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;
                        move-result-object t1
                        iput-object t1, p0, $purchasesFlowField
                    """,
                )
            }
        }

        PremiumActivityOnCreateFingerprint.match().apply {
            val (superOnCreate) = instructionMatches
            method.addInstructions(
                superOnCreate.index + 1,
                """
                    invoke-virtual { p0 }, Ldev/vodik7/atvtools/PremiumActivity;->finish()V
                    return-void
                """,
            )
        }
    }
}
