/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gsmarena.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CONSENT_NOT_REQUIRED = 1

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner and interstitial ads and the sponsor image in the side menu, " +
        "and skips the ad consent form at start.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.GSMARENA)

    execute {
        CanLoadAdsFingerprint.method.returnEarly(false)
        SponsorImageFingerprint.method.returnEarly()

        val startupConsent = StartupConsentFingerprint.match()
        val (_, consentStatus) = startupConsent.instructionMatches
        val register = consentStatus.getInstruction<OneRegisterInstruction>().registerA
        startupConsent.method.addInstruction(consentStatus.index + 1, "const/4 v$register, $CONSENT_NOT_REQUIRED")
        EnforceConsentPolicyFingerprint.method.returnEarly(false)
    }
}
