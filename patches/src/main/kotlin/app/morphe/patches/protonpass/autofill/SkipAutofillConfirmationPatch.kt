/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.autofill

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.smali.parameterRegister

private const val AUTOFILL_CONFIRMATION_CLASS = "Lapp/hxreborn/extension/protonpass/autofill/AutofillConfirmation;"
private const val DANGEROUS_AUTOFILL_PARAMETER = 2
private const val UNVERIFIED_BROWSER_PARAMETER = 3

@Suppress("unused")
val skipAutofillConfirmationPatch: Patch = patch(
    name = "Skip autofill confirmation",
    description = "Autofills website logins into apps without the confirmation dialog. " +
        "Turn it on in the patches menu. Apps posing as a known browser still ask.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("skipAutofillConfirmation", skipAutofillConfirmationPatch, settingsClass = PASS_SETTINGS_CLASS)
        markFeaturePatched(AUTOFILL_CONFIRMATION_CLASS)

        val constructor = AutofillDataConstructorFingerprint.method
        val dangerousAutofill = constructor.parameterRegister(DANGEROUS_AUTOFILL_PARAMETER)
        val readUnverifiedBrowser = if (constructor.parameterTypes.size > UNVERIFIED_BROWSER_PARAMETER) {
            "move t0, ${constructor.parameterRegister(UNVERIFIED_BROWSER_PARAMETER)}"
        } else {
            "const/4 t0, 0x0"
        }
        constructor.addInstructions(
            0,
            """
                $readUnverifiedBrowser
                invoke-static { $dangerousAutofill, t0 }, $AUTOFILL_CONFIRMATION_CLASS->requiresConfirmation(ZZ)Z
                move-result $dangerousAutofill
            """,
        )
    }
}
