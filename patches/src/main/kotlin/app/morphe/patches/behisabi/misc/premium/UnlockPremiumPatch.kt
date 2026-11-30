/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.behisabi.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks BeHisabi Pro features. AI features require your own API key.",
) {
    compatibleWith(AppCompatibilities.BEHISABI)
    dependsOn(removePairipProtectionPatch)

    execute {
        val integrityState = IntegrityStateFingerprint.match().method
        val trustedState = integrityState.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.definingClass == it.type && classDefByOrNull(it.type)?.superclass == integrityState.returnType }
        val integrityRegister = integrityState.getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
        integrityState.addInstructions(
            0,
            """
                sget-object v$integrityRegister, $trustedState
                return-object v$integrityRegister
            """,
        )

        val (_, lifetimeWrite) = LifetimeTierFingerprint.match().instructionMatches
        val lifetime = lifetimeWrite.fieldReference
        val ledgerType = EntitlementLedgerFingerprint.match().classDef.type
        val publish = publishEntitlementFingerprint(ledgerType).match().method
        val registers = publish.getFreeRegisterProvider(0, 3)
        val ledgerRegister = registers.getFreeRegister4Bit()
        val proRegister = registers.getFreeRegister4Bit()
        val tierRegister = registers.getFreeRegister4Bit()
        publish.addInstructions(
            0,
            """
                new-instance v$ledgerRegister, $ledgerType
                const/4 v$proRegister, 0x1
                sget-object v$tierRegister, $lifetime
                invoke-direct {v$ledgerRegister, v$proRegister, v$tierRegister, v$proRegister, v$tierRegister}, $ledgerType-><init>(Z${lifetime.type}Z${lifetime.type})V
                move-object/from16 p1, v$ledgerRegister
            """,
        )
    }
}
