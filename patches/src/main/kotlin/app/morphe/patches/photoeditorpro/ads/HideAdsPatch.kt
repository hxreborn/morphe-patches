/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.photoeditorpro.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.photoeditorpro.shared.PATCH_GATES_CLASS
import app.morphe.patches.photoeditorpro.shared.RemoveAdsPurchasedFingerprint
import app.morphe.patches.photoeditorpro.shared.markPatchInstalled
import app.morphe.patches.photoeditorpro.shared.markPatchMetadata
import app.morphe.patches.photoeditorpro.shared.returnTrueWhileEnabled
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.photoeditorproPatchGatesExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideAdsPatch: Patch = patch(
    name = "Hide ads",
    description = "Removes banner, interstitial, app-open and rewarded ads, and skips the ad consent form at start.",
) {
    dependsOn(photoeditorproPatchGatesExtensionPatch)
    compatibleWith(AppCompatibilities.PHOTO_EDITOR_PRO)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchMetadata("hideAds", hideAdsPatch)
        RemoveAdsPurchasedFingerprint.method.returnTrueWhileEnabled("hideAds")

        val consentForm = ShowConsentFormFingerprint.match()
        val (loadedForm) = consentForm.instructionMatches
        val register = loadedForm.getInstruction<TwoRegisterInstruction>().registerA
        consentForm.method.addInstructions(
            loadedForm.index + 1,
            """
                invoke-static { }, $PATCH_GATES_CLASS->hideAds()Z
                move-result t0
                if-eqz t0, :ads_shown
                const/4 v$register, 0x0
                :ads_shown
                nop
            """,
        )

        markPatchInstalled("pep_hide_ads")
    }
}
