/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.zipoapps.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.zipoapps.HasActivePurchaseFingerprint
import app.morphe.patches.shared.misc.zipoapps.noPromptConstant

private const val CALLBACK_PARAMETER_INDEX = 3

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks paid features and removes ads and automatic rating prompts.",
) {
    compatibleWith(*AppCompatibilities.ZIPOAPPS_APPS)

    execute {
        HasActivePurchaseFingerprint.method.returnEarly(true)

        ShowRatingDialogFingerprint.matchAll(1..2).forEach { match ->
            val callbackType = match.method.parameterTypes[CALLBACK_PARAMETER_INDEX].toString()
            val callbackMethod = classDefBy(callbackType).methods.single()
            val resultType = callbackMethod.parameterTypes.first().toString()
            val arguments = if (callbackMethod.parameterTypes.size > 1) "p4, t0, t1" else "p4, t0"

            match.method.addInstructionsWithLabels(
                0,
                """
                    if-eqz p4, :opened_by_user
                    sget-object t0, ${noPromptConstant(resultType)}
                    const/4 t1, 0x0
                    invoke-interface { $arguments }, $callbackMethod
                    return-void
                    :opened_by_user
                    nop
                """,
            )
        }
    }
}
