/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.secshell.SecShellPayload
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val HEADER_VALUE_ARGUMENT = 2

private val logger = Logger.getLogger("app.morphe.patches.shared.misc.signature")

internal val spoofCertificateHeaderPatch = patch {
    execute { spoofCertificateHeader() }
}

internal fun spoofCertificateHeader() {
    val headerWrites = CertificateHeaderFingerprint.matchAllOrNull() ?: return
    val certificate = stockCertificateHeader() ?: return

    headerWrites.forEach { it.method.sendCertificateHeader(it.instructionMatches.last().index, certificate) }
}

internal fun SecShellPayload.spoofCertificateHeader() {
    val headerWriters = methodsUsingStringInAnyDex(CERTIFICATE_HEADER)
    if (headerWriters.isEmpty()) return
    val certificate = stockCertificateHeader() ?: return

    headerWriters.forEach { method ->
        val headerName = method.indexOfFirstStringInstructionOrThrow(CERTIFICATE_HEADER)
        val headerWrite = method.indexOfFirstInstructionOrThrow(headerName) {
            getReference<MethodReference>()?.name in HEADER_SETTERS
        }
        method.sendCertificateHeader(headerWrite, certificate)
    }
}

private fun stockCertificateHeader() = try {
    packageMetadata.stockSigningCertificate().digest("SHA-1").toHexString(HexFormat.UpperCase)
} catch (ex: PatchException) {
    logger.warning("$CERTIFICATE_HEADER header left unchanged: ${ex.message}")
    null
}

private fun MutableMethod.sendCertificateHeader(headerWrite: Int, certificate: String) {
    val valueRegister = getInstruction(headerWrite).argumentRegister(HEADER_VALUE_ARGUMENT)
    addInstruction(headerWrite, "const-string v$valueRegister, \"$certificate\"")
}
