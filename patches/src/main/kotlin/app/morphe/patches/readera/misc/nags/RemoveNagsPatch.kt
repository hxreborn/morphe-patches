/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.nags

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.readera.misc.speechrate.hideSpeechRateUpsellPatch
import app.morphe.patches.readera.shared.TTS_UPSELL_ROW
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.hideTtsPreferenceRow
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val removeNagsPatch = patch(
    name = "Remove nags",
    description = "Removes the rate-the-app and promotion pop-ups, the Go to Premium button and the Premium rows " +
        "in the Text to speech and Backup & Restore settings.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch, hideSpeechRateUpsellPatch)

    execute {
        registerReadEraPatch(
            "Remove nags",
            "Removes the rate-the-app and promotion pop-ups, the Go to Premium button and the Premium rows in settings",
        )
        StartupNagDispatchFingerprint.matchAll(1..1)

        StartupNagDispatchFingerprint.instructionMatches.forEach {
            it.getMethodCalled().returnEarly()
        }

        val (_, promoDispatchCall) = StartupNagDispatchFingerprint.instructionMatches
        val promoDispatcher = promoDispatchCall.getMethodCalled()
        ToolbarPromoModeFingerprint.matchAll(classDefBy(promoDispatcher.definingClass), 1..1)
        ToolbarPromoModeFingerprint.method.returnEarly(FRESH_INSTALL_TOOLBAR_MODE)

        promoMenuItemsFingerprint(promoDispatcher.definingClass, ToolbarPromoModeFingerprint.originalMethod.name).let {
            it.method.addInstruction(it.instructionMatches.single().index, "return-void")
        }

        hideTtsPreferenceRow(TTS_UPSELL_ROW)
        BackupPremiumHintFingerprint.matchAll(1..1)
        BackupPremiumHintFingerprint.method.returnEarly()
    }
}
