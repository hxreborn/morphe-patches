/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonpass.misc.autofill

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.PASS_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata

private const val AUTOFILL_CONFIRM_GATE_CLASS =
    "Lapp/hxreborn/extension/protonpass/autofill/AutofillConfirmGate;"

@Suppress("unused")
val bypassAutofillConfirmationPatch: Patch = patch(
    name = "Bypass autofill confirmation",
    description = "Skips the warning shown before autofilling credentials. The setting can require " +
        "biometric authentication before every autofill instead.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata(
            "bypassAutofillConfirmation",
            bypassAutofillConfirmationPatch,
            withDescription = true,
            settingsClass = PASS_SETTINGS_CLASS,
        )
        markFeaturePatched(AUTOFILL_CONFIRM_GATE_CLASS)
        AutofillConfirmationDialogFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p3 }, $AUTOFILL_CONFIRM_GATE_CLASS->gate(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :render
                return-void
            """,
            ExternalLabel("render", 0),
        )
    }
}
