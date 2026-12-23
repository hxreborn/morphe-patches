/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.smali.argumentRegister
import java.util.logging.Logger

private const val HEADER_VALUE_ARGUMENT = 2

private val logger = Logger.getLogger("app.morphe.patches.shared.misc.signature")

internal val spoofCertificateHeaderPatch = patch {
    execute {
        val headerWrites = CertificateHeaderFingerprint.matchAllOrNull() ?: return@execute

        val certificateSha1Hex = try {
            packageMetadata.stockSigningCertificate().digest("SHA-1").toHexString(HexFormat.UpperCase)
        } catch (ex: PatchException) {
            logger.warning("X-Android-Cert header left unchanged: ${ex.message}")
            return@execute
        }

        headerWrites.forEach { match ->
            val headerWrite = match.instructionMatches.last()
            val valueRegister = headerWrite.instruction.argumentRegister(HEADER_VALUE_ARGUMENT)
            match.method.addInstruction(headerWrite.index, "const-string v$valueRegister, \"$certificateSha1Hex\"")
        }
    }
}
