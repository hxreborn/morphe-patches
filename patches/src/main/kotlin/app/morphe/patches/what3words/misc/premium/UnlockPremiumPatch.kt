/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.what3words.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val FREE_PLAN = "FREE"
private const val PRO_PLAN = "PRO_ANNUAL"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Live Scan, photo import and navigation. Chat and Voice AI are not included.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.WHAT3WORDS)

    execute {
        UpdatePlanInfoFingerprint.method.apply {
            val planType = parameterTypes.single().toString()
            val planFields = classDefBy(planType).staticFields.map { it.name }
            if (FREE_PLAN !in planFields || PRO_PLAN !in planFields) {
                throw PatchException("Plan enum has no $FREE_PLAN and $PRO_PLAN")
            }

            addInstructions(
                0,
                """
                    sget-object t0, $planType->$FREE_PLAN:$planType
                    if-ne p1, t0, :keep
                    sget-object p1, $planType->$PRO_PLAN:$planType
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }
    }
}
