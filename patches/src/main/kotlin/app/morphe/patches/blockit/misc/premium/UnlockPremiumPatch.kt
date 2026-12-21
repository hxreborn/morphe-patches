/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blockit.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.blockit.misc.premium")
private const val OWNED_REGISTERS_MISMATCH =
    "Skipped Unlock premium: the owned flag registers do not match the premium flag store"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Premium, the big suitcase and the sound pack.",
) {
    compatibleWith(AppCompatibilities.BLOCKIT)

    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val ownedPurchases = OwnedPurchasesFingerprint.matchOrNull()
            ?: return@execute logger.warning("Skipped Unlock premium: no owned purchases handler matched")

        ownedPurchases.method.apply {
            val (premiumStoreMatch, _, adRemoveStore, bigSuitcaseStore, soundPackStore) =
                ownedPurchases.instructionMatches
            val premiumIndex = premiumStoreMatch.index
            val premiumStore = getInstruction<TwoRegisterInstruction>(premiumIndex)
            val premiumRegister = premiumStore.registerA
            val ownedRegisters = listOf(adRemoveStore, bigSuitcaseStore, soundPackStore).map {
                (instructions[it.index] as? FiveRegisterInstruction)?.registerE
                    ?: return@execute logger.warning(OWNED_REGISTERS_MISMATCH)
            }
            if (ownedRegisters.first() != premiumRegister) return@execute logger.warning(OWNED_REGISTERS_MISMATCH)
            val premiumField = getInstruction<ReferenceInstruction>(premiumIndex).reference
            val grantedRegisters = ownedRegisters.filter { it != premiumRegister }.distinct()

            replaceInstruction(premiumIndex, "const/4 v$premiumRegister, 0x1")
            addInstructions(
                premiumIndex + 1,
                grantedRegisters.joinToString("\n") { "const/4 v$it, 0x1" } +
                    "\niput-boolean v$premiumRegister, v${premiumStore.registerB}, $premiumField",
            )
        }
    }
}
