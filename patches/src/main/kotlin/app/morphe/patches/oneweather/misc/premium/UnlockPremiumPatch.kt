/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val LIFETIME_PLAN_CLASS = "Lcom/oneweather/premium/domain/model/UserPlan\$LifetimePlan;"

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks premium and removes ads.",
) {
    dependsOn(patchesSettingsPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("unlockPremium", unlockPremiumPatch)
        PremiumUserFingerprint.method.returnEarly(true)

        PremiumUserFlowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static { v0 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                invoke-static { v0 }, Lkotlinx/coroutines/flow/FlowKt;->flowOf(Ljava/lang/Object;)Lkotlinx/coroutines/flow/Flow;
                move-result-object v0
                return-object v0
            """,
        )

        SyncPremiumDataFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static { v0 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                invoke-static { v0 }, Lkotlin/Result;->constructor-impl(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
        )

        val lifetimePlan = classDefBy(LIFETIME_PLAN_CLASS).staticFields
            .singleOrNull { it.type == LIFETIME_PLAN_CLASS }
            ?: throw PatchException("$LIFETIME_PLAN_CLASS has no singleton field")

        UserPlanFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $LIFETIME_PLAN_CLASS->${lifetimePlan.name}:$LIFETIME_PLAN_CLASS
                return-object v0
            """,
        )
    }
}
