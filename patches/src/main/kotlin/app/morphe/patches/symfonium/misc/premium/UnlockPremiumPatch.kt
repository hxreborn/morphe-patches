/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.symfonium.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium features.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.SYMFONIUM)

    execute {
        val (licensedStateLiteral) = IsLicensedFingerprint.match().instructionMatches
        val licensedState = licensedStateLiteral.getInstruction<WideLiteralInstruction>()
            .wideLiteral

        LicenseStateWriterFingerprint.method
            .addInstructions(0, "const-wide p1, ${licensedState}L")

        LicenseKeyCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """,
        )

        TrialExpiryTextFingerprint.method.returnEarly(null)

        NativeVerdictHandlerFingerprint.method.returnEarly()
    }
}
