/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.OUTLOOK_PATCH_SETTINGS_CLASS
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val removeInboxAdsPatch: Patch = patch(
    name = "Remove inbox ads",
    description = "Removes sponsored messages from Focused and Other.",
) {
    dependsOn(outlookAppliedPatchesExtensionPatch)
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(fixSignInPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeInboxAds", removeInboxAdsPatch)
        val eligibilityCheck = AdsEligibilityCheckFingerprint.match()
        val (resultConstructorCall) = eligibilityCheck.instructionMatches
        val resultConstructor = resultConstructorCall.instruction.getReference<MethodReference>()!!

        eligibilityCheck.method.apply {
            check(resultConstructor.definingClass == returnType) {
                "The ad eligibility check builds ${resultConstructor.definingClass}, expected $returnType"
            }
            addInstructions(
                0,
                """
                    invoke-static {}, $OUTLOOK_PATCH_SETTINGS_CLASS->removeInboxAds()Z
                    move-result t0
                    if-eqz t0, :check_ads
                    new-instance t0, $returnType
                    invoke-direct {t0}, $resultConstructor
                    return-object t0
                """,
                ExternalLabel("check_ads", getInstruction(0)),
            )
        }
    }
}
