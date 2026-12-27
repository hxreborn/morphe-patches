/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipaclip.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIBRARY = "lib/arm64-v8a/libfc.so"
private const val COMPARISON_RESULT_REGISTER = 19
private const val CERTIFICATE_MATCHES = 0

private val lastCertificateComparison = MaskedPattern(
    "lastCertificateComparison",
    "f3 03 00 2a 68 03 00 37 f3 03 00 34 a8 03 5d 38",
)

internal val disableNativeSignatureCheckPatch = patch {
    compatibleWith(AppCompatibilities.FLIPACLIP)

    execute {
        val library = resourceFile(LIBRARY, true)
        if (!library.exists()) throw PatchException("$LIBRARY is missing")

        val bytes = library.readBytes()
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).putInt(
            lastCertificateComparison.singleIn(bytes),
            Arm64.moveWideZero(COMPARISON_RESULT_REGISTER, CERTIFICATE_MATCHES),
        )
        library.writeBytes(bytes)
    }
}
