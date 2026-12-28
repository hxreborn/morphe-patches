/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipaclip.drawing

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.flipaclip.shared.disableNativeSignatureCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIBRARY = "lib/arm64-v8a/libfc.so"
private const val UNSUPPORTED_TOOL_BRANCH_INDEX = 10

private val eyedropperLongPressStart = MaskedPattern(
    "eyedropperLongPressStart",
    """
        28 00 40 b9 e8 01 00 35 00 30 40 f9 f4 03 01 aa
        08 00 40 f9 08 65 40 f9 00 01 3f d6 e1 03 14 aa
        e8 03 00 2a e0 03 13 aa c8 00 00 36 00 b0 40 f9
        e1 03 14 aa ?? ?? ?? ?? e1 03 14 aa e0 03 13 aa
        28 10 40 39 1f 05 00 71
    """,
)

internal fun skipEyedropperLongPress(library: ByteArray) {
    val branch = eyedropperLongPressStart.singleIn(library) + UNSUPPORTED_TOOL_BRANCH_INDEX * Arm64.INSTRUCTION_BYTES
    val instructions = ByteBuffer.wrap(library).order(ByteOrder.LITTLE_ENDIAN)
    instructions.putInt(branch, Arm64.branch(Arm64.testBranchOffsetWords(instructions.getInt(branch))))
}

@Suppress("unused")
val disableLongPressEyedropperPatch = patch(
    name = "Disable long press eyedropper",
    description = "Keeps drawing in your color when you press and hold or start a line slowly. " +
        "The eyedropper button still works.",
    default = false,
) {
    compatibleWith(AppCompatibilities.FLIPACLIP)
    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, disableNativeSignatureCheckPatch)
    availability(requireArm64)

    execute {
        val library = resourceFile(LIBRARY, true)
        if (!library.exists()) throw PatchException("$LIBRARY is missing")

        val bytes = library.readBytes()
        skipEyedropperLongPress(bytes)
        library.writeBytes(bytes)
    }
}
