/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.otomusic.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofSignature
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val APPLICATION_CLASS = "Lcom/piyush/music/App;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Oto Music+ features and disables the signature checks that close the app and lower AutoEq gain.",
) {
    compatibleWith(AppCompatibilities.OTO_MUSIC)
    dependsOn(sharedSignatureExtensionPatch)

    execute {
        spoofSignature(APPLICATION_CLASS)

        SigningCertificateCheckFingerprint.match().apply {
            val (_, allowedSetLookup) = instructionMatches
            val lookup = allowedSetLookup.getInstruction<FiveRegisterInstruction>()
            val allowedSet = lookup.registerC
            val certificate = lookup.registerD

            method.addInstructions(
                allowedSetLookup.index,
                """
                    new-instance v$certificate, Ljava/util/TreeSet;
                    invoke-direct {v$certificate, v$allowedSet}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V
                    invoke-virtual {v$certificate}, Ljava/util/TreeSet;->pollFirst()Ljava/lang/Object;
                    move-result-object v$certificate
                    check-cast v$certificate, Ljava/lang/String;
                """,
            )
        }

        listOf(PremiumStateSeedFingerprint, PremiumStateListenerFingerprint).forEach { it.forcePremiumRead() }
    }
}

private fun Fingerprint.forcePremiumRead() = match().apply {
    val premiumRead = instructionMatches.last()
    val register = premiumRead.getInstruction<OneRegisterInstruction>().registerA

    method.addInstructions(premiumRead.index + 1, "const/4 v$register, 0x1")
}
