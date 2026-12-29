/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ringtonemaker.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MAX_PURCHASE_SCREENS = 16
private const val CONSENT_NOT_REQUIRED = 1

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium, removes ads, and skips the upgrade screens and the ad consent form at start.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.RINGTONE_MAKER)

    execute {
        PremiumUserFingerprint.method.returnEarly(true)

        val consentForm = LoadConsentFormFingerprint.match()
        val (_, consentStatus) = consentForm.instructionMatches
        val register = consentStatus.getInstruction<OneRegisterInstruction>().registerA
        consentForm.method.addInstruction(consentStatus.index + 1, "const/4 v$register, $CONSENT_NOT_REQUIRED")

        val baseType = PurchaseScreenBaseFingerprint.match().classDef.type
        purchaseScreenFingerprint(baseType).matchAll(1..MAX_PURCHASE_SCREENS).forEach {
            it.method.addInstructions(
                0,
                """
                    invoke-super/range {p0 .. p1}, $baseType->onCreate(Landroid/os/Bundle;)V
                    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                    return-void
                """,
            )
        }
    }
}
