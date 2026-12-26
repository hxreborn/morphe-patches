/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.fix.audio

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64ElfReader
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIBRARY = "lib/arm64-v8a/liboboe.so"
private const val IS_MMAP_SAFE_SYMBOL = "_ZN4oboe13QuirksManager10isMMapSafeERNS_18AudioStreamBuilderE"
private const val RESULT_REGISTER = 0

@Suppress("unused")
val fixSilentAudioPatch = patch(
    name = "Fix silent audio",
    description = "Keeps strumming patterns audible after a long pause on phones where they go silent until the app is restarted.",
) {
    compatibleWith(AppCompatibilities.ULTIMATE_GUITAR)
    dependsOn(spoofCertificateHeaderPatch)
    availability(requireArm64)

    execute {
        val library = resourceFile(LIBRARY, true)
        if (!library.exists()) throw PatchException("$LIBRARY is missing")

        val bytes = library.readBytes()
        val elf = Arm64ElfReader(bytes)
        val functionOffset = elf.fileOffset(elf.symbol(IS_MMAP_SAFE_SYMBOL))

        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(functionOffset, Arm64.clearW(RESULT_REGISTER))
            .putInt(functionOffset + Arm64.INSTRUCTION_BYTES, Arm64.RETURN)

        library.writeBytes(bytes)
    }
}
