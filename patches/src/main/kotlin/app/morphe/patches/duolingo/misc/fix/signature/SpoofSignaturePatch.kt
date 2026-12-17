/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import java.security.MessageDigest

internal val spoofSignaturePatch = patch {
    compatibleWith(AppCompatibilities.DUOLINGO)

    execute {
        val stockCertificateSha1Hex = MessageDigest.getInstance("SHA-1")
            .digest(packageMetadata.stockSigningCertificate().encoded)
            .joinToString("") { "%02X".format(it) }

        InstallationsCertificateHeaderFingerprint.let {
            val headerWriteIndex = it.instructionMatches.last().index
            val valueRegister = it.method.getInstruction<FiveRegisterInstruction>(headerWriteIndex).registerE
            it.method.addInstruction(headerWriteIndex, "const-string v$valueRegister, \"$stockCertificateSha1Hex\"")
        }
    }
}
