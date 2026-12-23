/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.banglacalendar.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val BOOLEAN_TRUE = "Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
private const val BOOLEAN_FALSE = "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium and removes ads.",
) {
    compatibleWith(AppCompatibilities.BANGLA_CALENDAR)

    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        PremiumCodeFingerprint.method.returnEarly("p")

        BillingStateConstructorFingerprint.match().let { match ->
            val factoryCall = match.instructionMatches.single()
            val flag = factoryCall.getInstruction<FiveRegisterInstruction>().registerC
            match.method.addInstruction(factoryCall.index + 2, "sget-object v$flag, $BOOLEAN_FALSE")
            match.method.addInstruction(factoryCall.index, "sget-object v$flag, $BOOLEAN_TRUE")
        }

        PurchasesQueriedFingerprint.match().let { match ->
            val (boxing, _) = match.instructionMatches
            val flag = boxing.getInstruction<FiveRegisterInstruction>().registerC
            match.method.addInstruction(boxing.index, "const/4 v$flag, 0x1")
        }
    }
}
