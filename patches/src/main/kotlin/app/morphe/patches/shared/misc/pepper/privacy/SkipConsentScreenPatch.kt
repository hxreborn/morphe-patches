/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.constructorStoring
import app.morphe.patches.shared.misc.pepper.field
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.pepper.vendors.disableTrackingVendorsPatch
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val skipConsentScreenPatch: Patch = patch(
    name = "Skip consent screen",
    description = "Skips the startup consent flow and its loading wait. Also applies Disable tracking vendors, " +
        "because the app turns on several optional vendors when the screen is skipped.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, disableTrackingVendorsPatch)

    execute {
        val requiredSteps = AppStartProcessRequiredStepsFingerprint.match()
        val (_, printedConsentFlag) = requiredSteps.instructionMatches
        val consentField = printedConsentFlag.instruction.field
        if (consentField.definingClass != requiredSteps.classDef.type) {
            throw PatchException(
                "shouldShowConsentManagementPlatform is printed from ${descriptor(consentField)}, " +
                    "which is not a field of ${requiredSteps.classDef.type}",
            )
        }

        val store = requiredSteps.classDef.constructorStoring(consentField, Opcode.IPUT_BOOLEAN)
        store.constructor.addInstruction(store.index, "const/16 v${store.sourceRegister}, 0x0")
        markPatchApplied("skipConsentScreen", skipConsentScreenPatch)
    }
}
