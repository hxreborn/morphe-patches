/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.castle.shared.IsDeviceFlaggedFingerprint
import app.morphe.patches.castle.shared.RETURN_BOXED_FALSE
import app.morphe.patches.castle.shared.method
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.baiduprotect.isBaiduProtectBuild
import app.morphe.patches.shared.misc.baiduprotect.unpackBaiduProtectPatch
import app.morphe.patches.shared.misc.secshell.editSecShellPayload
import app.morphe.patches.shared.misc.secshell.secShellPayloadPatch
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SIGNATURE_CLASS = "Landroid/content/pm/Signature;"
internal const val DIGEST_ERROR = "error!"

@Suppress("unused")
val spoofSignaturePatch = patch(
    name = "Spoof signature",
    description = "Removes the modified app warning that stops video playback.",
) {
    compatibleWith(AppCompatibilities.CASTLE)

    dependsOn(secShellPayloadPatch, unpackBaiduProtectPatch)

    execute {
        val certificate = packageMetadata.stockSigningCertificate().encoded.toHexString()

        if (isBaiduProtectBuild) {
            SignatureDigestFingerprint.method.useStockCertificate(certificate)
            IsDeviceFlaggedFingerprint.method.returnBoxedBooleanEarly(false)
            return@execute
        }

        editSecShellPayload {
            val digests = methodsUsingString(DIGEST_ERROR, firstParameter = SIGNATURE_CLASS)
            if (digests.isEmpty()) throw PatchException("No signature digest method uses \"$DIGEST_ERROR\"")

            digests.forEach { digest ->
                if (!AccessFlags.STATIC.isSet(digest.accessFlags)) {
                    throw PatchException("${digest.definingClass}->${digest.name} is not static")
                }
                digest.useStockCertificate(certificate)
            }

            replaceBody(method(IsDeviceFlaggedFingerprint), registers = 2, smali = RETURN_BOXED_FALSE)
        }
    }
}

private fun MutableMethod.useStockCertificate(certificate: String) = addInstructions(
    0,
    """
        new-instance v0, $SIGNATURE_CLASS
        const-string v1, "$certificate"
        invoke-direct { v0, v1 }, $SIGNATURE_CLASS-><init>(Ljava/lang/String;)V
        move-object p0, v0
    """,
)
