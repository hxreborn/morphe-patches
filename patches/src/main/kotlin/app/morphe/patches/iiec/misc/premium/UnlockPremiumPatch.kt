/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iiec.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.iiec.misc.fix.signature.bypassSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ads.removeMobileAdsInitProviderPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.findInstructionIndicesReversedOrThrow

private const val MOBILE_ADS_CLASS = "Lcom/google/android/gms/ads/MobileAds;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium and removes ads.",
) {
    compatibleWith(*AppCompatibilities.IIEC_APPS)

    dependsOn(bypassSignatureCheckPatch, removeMobileAdsInitProviderPatch, spoofCertificateHeaderPatch)

    execute {
        EditorNavigationFingerprint.match()
        PremiumUserFingerprint.method.returnEarly(true)

        MoreIdesMenuItemFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x0
                invoke-interface { p1, t0 }, Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;
                return-void
            """,
        )

        ConsentInfoUpdateFingerprint.method.returnEarly()

        AdsManagerConstructorFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(
                methodCall(definingClass = MOBILE_ADS_CLASS),
            ).forEach { removeInstruction(it) }
        }
    }
}
