/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.musicolet.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import java.util.Base64
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch

private const val APPLICATION_CLASS = "Lin/krosbits/musicolet/MyApplication;"

val spoofSignaturePatch = patch {
    dependsOn(sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.MUSICOLET)
    execute {
        spoofSignature(APPLICATION_CLASS)

        val certificate = Base64.getEncoder().encodeToString(packageMetadata.stockSigningCertificate().encoded)
        listOf(CertificateDigestFingerprint, CertificateChecksumFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const-string p0, "$certificate"
                    const/4 t0, 0x0
                    invoke-static { p0, t0 }, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                    move-result-object p0
                """,
            )
        }
    }
}
