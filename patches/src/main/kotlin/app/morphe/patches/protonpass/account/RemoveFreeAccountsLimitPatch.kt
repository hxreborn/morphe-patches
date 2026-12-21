/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val USER_CHECK_SUCCESS_CLASS =
    "Lme/proton/core/auth/domain/usecase/PostLoginAccountSetup\$UserCheckResult\$Success;"

@Suppress("unused")
val removeFreeAccountsLimitPatch: Patch = patch(
    name = "Remove free accounts limit",
    description = "Removes the limit on signed-in free accounts.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(PASS_SETTINGS_CLASS, "removeFreeAccountsLimit", removeFreeAccountsLimitPatch)

        val limitFlag = FreeAccountsLimitFlagFingerprint.matchOrNull()
        if (limitFlag != null) {
            val limitReached = limitFlag.instructionMatches[1]
            limitFlag.method.addInstructions(
                limitReached.index + 1,
                "const/4 v${limitReached.getInstruction<OneRegisterInstruction>().registerA}, 0x0",
            )
        } else {
            FreeAccountsLimitUserCheckFingerprint.method.addInstructions(
                0,
                """
                    sget-object t0, $USER_CHECK_SUCCESS_CLASS->INSTANCE:$USER_CHECK_SUCCESS_CLASS
                    return-object t0
                """,
            )
        }
    }
}
