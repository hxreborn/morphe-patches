/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.devcheck.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.devcheck.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.security.MessageDigest
import java.util.Base64

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the Pro tools, tests, themes and colors.",
) {
    compatibleWith(AppCompatibilities.DEVCHECK)

    dependsOn(restoreVirtualizedMethodsPatch)

    availability(requireArm64)

    execute {
        val stockCertificateSha1Base64 = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1").digest(packageMetadata.stockSigningCertificate().encoded),
        )
        SigningCertificateDigestFingerprint.method.returnEarly(stockCertificateSha1Base64)

        IsPremiumFingerprint.method.returnEarly(true)

        val premiumStateMatch = PremiumStateFingerprint.match()
        val premiumState = premiumStateMatch.method
        val (_, _, mediatorInstantiation) = premiumStateMatch.instructionMatches
        val mediatorType = requireNotNull(mediatorInstantiation.instruction.getReference<TypeReference>()).type
        val (mode, _) = liveDataModeFingerprint(mediatorType, premiumState.returnType).match().instructionMatches
        val liveDataMode = mode.getInstruction<WideLiteralInstruction>().wideLiteral
        val liveDataConstructor = liveDataConstructorFingerprint(premiumState.returnType).method
        val setValue = LiveDataSetValueFingerprint.method
        premiumState.addInstructions(
            0,
            """
                new-instance t0, ${premiumState.returnType}
                const/16 t1, $liveDataMode
                invoke-direct {t0, t1}, $liveDataConstructor
                sget-object t1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {t0, t1}, $setValue
                return-object t0
            """,
        )
    }
}
