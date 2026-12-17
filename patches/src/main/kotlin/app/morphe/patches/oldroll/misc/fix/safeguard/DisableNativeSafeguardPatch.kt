/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oldroll.misc.fix.safeguard

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIBRARY = "lib/arm64-v8a/libVAVComposition.so"
private const val REGISTER_MASK = 0x1f
private const val MOVE_WIDE_ZERO_W = 0x52800000
private const val COMPARE_VERDICT = 0
private const val MISSING_DATA_VERDICT = 2

internal val disableNativeSafeguardPatch = patch {
    compatibleWith(AppCompatibilities.OLDROLL)

    execute {
        val library = resourceFile(LIBRARY, true)
        if (!library.exists()) throw PatchException("$LIBRARY is missing")

        val bytes = library.readBytes()
        val words = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val step = Arm64.INSTRUCTION_BYTES

        val verdictAssignment = MaskedPattern(
            "verificationVerdict",
            "?? 17 9f 1a 02 00 00 14 ?? 00 80 52 e0 03 ?? aa ?? ?? ?? ?? e0 03 ?? aa ?? ?? ?? ?? 08 00 00 12",
        ).singleIn(bytes)

        val compareVerdict = verdictAssignment + COMPARE_VERDICT * step
        val missingDataVerdict = verdictAssignment + MISSING_DATA_VERDICT * step
        val register = words.getInt(compareVerdict) and REGISTER_MASK
        if (words.getInt(missingDataVerdict) and REGISTER_MASK != register) {
            throw PatchException("The two verification verdict assignments use different registers in $LIBRARY")
        }

        val passed = MOVE_WIDE_ZERO_W or register
        words.putInt(compareVerdict, passed)
        words.putInt(missingDataVerdict, passed)
        library.writeBytes(bytes)
    }
}
