/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audiomack.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks Plus features. Region-limited songs are still restricted.",
) {
    compatibleWith(AppCompatibilities.AUDIOMACK)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val status = PremiumStatusFingerprint.matchOrNull(PremiumRepositoryFingerprint.match().classDef)
        val initialState = PremiumInitialStateFingerprint.matchOrNull()
        if (status == null && initialState == null) {
            throw PatchException("Premium status is not computed in a known form")
        }
        status?.method?.returnEarly(true)
        initialState?.let { initial ->
            val (valueOf) = initial.instructionMatches
            val stateRegister = valueOf.getInstruction<FiveRegisterInstruction>().registerC
            initial.method.addInstruction(valueOf.index, "const/4 v$stateRegister, 0x1")
        }
        val stateMatch = PremiumStateFingerprint.match()
        val (stateRead, _) = stateMatch.instructionMatches
        val stateField = stateRead.fieldReference
        premiumStatePublisherFingerprint(stateField).matchAll(1..2).forEach { match ->
            val (_, publish) = match.instructionMatches
            val premiumRegister = publish.getInstruction<FiveRegisterInstruction>().registerE
            match.method.addInstruction(
                publish.index,
                "sget-object v$premiumRegister, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
            )
        }
        val (_, _, configurationWrite) = LyricsConfigurationFingerprint.match().instructionMatches
        val configurationField = configurationWrite.fieldReference
        lyricsAvailabilityFingerprint(configurationField).matchAll(1..2).forEach { match ->
            val (_, _, configurationResult) = match.instructionMatches
            val configurationRegister = configurationResult.getInstruction<OneRegisterInstruction>().registerA
            match.method.addInstruction(
                configurationResult.index + 1,
                "const-string v$configurationRegister, \"true\"",
            )
        }
    }
}
