/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.behisabi.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks BeHisabi Pro features. AI features require your own API key.",
) {
    compatibleWith(AppCompatibilities.BEHISABI)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        val integrityState = IntegrityStateFingerprint.match().method
        val trustedState = integrityState.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.definingClass == it.type && classDefByOrNull(it.type)?.superclass == integrityState.returnType }
        integrityState.addInstructions(
            0,
            """
                sget-object t0, $trustedState
                return-object t0
            """,
        )

        val (_, lifetimeWrite) = LifetimeTierFingerprint.match().instructionMatches
        val lifetime = lifetimeWrite.fieldReference
        val ledgerType = EntitlementLedgerFingerprint.match().classDef.type
        val publish = publishEntitlementFingerprint(ledgerType).match().method
        publish.addInstructions(
            0,
            """
                new-instance t0, $ledgerType
                const/4 t1, 0x1
                sget-object t2, $lifetime
                invoke-direct {t0, t1, t2, t1, t2}, $ledgerType-><init>(Z${lifetime.type}Z${lifetime.type})V
                move-object p1, t0
            """,
        )
    }
}
