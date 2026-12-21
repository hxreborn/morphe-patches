/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.zerocleaner.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Removes ads and upgrade prompts, and enables Turbo Mode and color customization.",
) {
    compatibleWith(AppCompatibilities.ZERO_CLEANER)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val (_, _, premiumKeyWrite) = PremiumKeyFingerprint.match().instructionMatches
        val premiumStateRead = premiumStateReadFingerprint(premiumKeyWrite.fieldReference).match()
        val premiumStateReadInstruction = premiumStateRead.instructionMatches[3]
        val premiumStateValue = premiumStateRead.instructionMatches[4]
        val premiumStateSet = premiumStateRead.instructionMatches[5]
        val premiumRegister = premiumStateValue.getInstruction<FiveRegisterInstruction>().registerC
        val premiumState = premiumStateReadInstruction.fieldReference
        val premiumStateReset = premiumStateResetFingerprint(premiumState).match()
        val (_, premiumStateFalse) = premiumStateReset.instructionMatches
        val premiumStateRegister = premiumStateFalse.getInstruction<OneRegisterInstruction>().registerA
        val premiumStateInitializer = premiumStateInitializerFingerprint(premiumState).match()
        val initialPremiumState = premiumStateInitializer.instructionMatches.single()
        val initialPremiumStateRegister =
            initialPremiumState.getInstruction<TwoRegisterInstruction>().registerA
        val adInitialization = adInitializationFingerprint(premiumState).match()
        val (_, consentAllowedTemporary, _, consentDenied) = ConsentResultFingerprint.match().instructionMatches
        val consentResultDecision = consentResultDecisionFingerprint(consentDenied.fieldReference).match()
        val consentDeniedRead = consentResultDecision.instructionMatches.single()
        val consentResultRegister = consentDeniedRead.getInstruction<OneRegisterInstruction>().registerA

        premiumStateRead.method.addInstruction(premiumStateValue.index, "const/4 v$premiumRegister, 0x1")
        premiumStateInitializer.method.addInstructions(
            initialPremiumState.index + 1,
            """
                sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual { v$initialPremiumStateRegister, t0 }, ${premiumStateSet.methodReference}
            """,
        )
        premiumStateReset.method.replaceInstruction(
            premiumStateFalse.index,
            "sget-object v$premiumStateRegister, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
        )
        adInitialization.method.returnEarly()
        consentResultDecision.method.replaceInstruction(
            consentDeniedRead.index,
            "sget-object v$consentResultRegister, ${consentAllowedTemporary.fieldReference}",
        )
    }
}
