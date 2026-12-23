/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.dokuenreader.misc.premium

import app.morphe.patches.shared.misc.arm64.ANY_WORD
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.writeInt

private const val MOV_W0_1 = 0x52800020

internal object EntitlementSignatureCheck {
    const val LIBRARY = "lib/arm64-v8a/libdokuen_native.so"

    private val verifySignature = MaskedPattern(
        "verifySignature",
        "ff c3 01 d1 fd 7b 03 a9 f8 5f 04 a9 f6 57 05 a9 f4 4f 06 a9 fd c3 00 91 57 d0 3b d5 f5 03 00 aa " +
            "e0 03 01 aa e8 16 40 f9 a8 83 1f f8 e8 43 00 91 $ANY_WORD f3 63 41 a9 7f 02 18 eb",
    )

    fun acceptAnySignature(library: ByteArray) {
        val function = verifySignature.singleIn(library)
        library.writeInt(function, MOV_W0_1)
        library.writeInt(function + Arm64.INSTRUCTION_BYTES, Arm64.RETURN)
    }
}
