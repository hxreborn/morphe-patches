/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import java.security.MessageDigest
import java.util.Base64

internal val spoofSignaturePatch = patch {
    compatibleWith(AppCompatibilities.NEXTDOOR)

    execute {
        val stockCertificateSha1Base64 = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1").digest(packageMetadata.stockSigningCertificate().encoded),
        )

        PackageCertificateHashFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const-string t0, "${packageMetadata.packageName}"
                    invoke-virtual { t0, p1 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result t0
                    if-eqz t0, :original
                    const-string t1, "$stockCertificateSha1Base64"
                    const/4 t2, 0x0
                    invoke-static { t1, t2 }, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                    move-result-object t1
                    return-object t1
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
