/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.misc.arm64.Arm64
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val SU_PATH_COUNT = 0x27
private const val IMMEDIATE_SHIFT = 10
private const val FIRST_REGISTER_SHIFT = 5
private const val REGISTER_FIELD = 0x1f
private const val COMPARE_X_IMMEDIATE = 0xf100001f.toInt()
private const val STACK_FRAME_OPEN_MASK = 0xffc003ff.toInt()
private const val STACK_FRAME_OPEN = 0xd10003ff.toInt()
private const val ENTRY_SEARCH_WINDOW = 0x200
private const val WORDS_BEFORE_ENTRY_WITH_RETURN = 2

private val SU_FILE_CHECK_LOOP_BOUND_MASK = (REGISTER_FIELD shl FIRST_REGISTER_SHIFT).inv()
private val SU_FILE_CHECK_LOOP_BOUND = COMPARE_X_IMMEDIATE or (SU_PATH_COUNT shl IMMEDIATE_SHIFT)

private fun ByteArray.words() = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)

internal fun locateSuFileCheckEntry(library: ByteArray): Int {
    val words = library.words()
    val step = Arm64.INSTRUCTION_BYTES
    val loopBounds = (0..library.size - step step step)
        .filter { words.getInt(it) and SU_FILE_CHECK_LOOP_BOUND_MASK == SU_FILE_CHECK_LOOP_BOUND }
    val loopBound = loopBounds.singleOrNull()
        ?: throw PatchException("su file check loop bound: expected 1 match in $SMSDK_ARM64_LIBRARY, found ${loopBounds.size}")

    val entry = (loopBound downTo maxOf(loopBound - ENTRY_SEARCH_WINDOW, 0) step step)
        .firstOrNull { words.getInt(it) and STACK_FRAME_OPEN_MASK == STACK_FRAME_OPEN }
        ?: throw PatchException("su file check entry: no sub sp within 0x${ENTRY_SEARCH_WINDOW.toString(16)} bytes before the loop bound at 0x${loopBound.toString(16)} in $SMSDK_ARM64_LIBRARY")

    val followsFunctionEnd = (1..WORDS_BEFORE_ENTRY_WITH_RETURN)
        .map { entry - it * step }
        .any { it >= 0 && Arm64.isReturn(words.getInt(it)) }
    if (!followsFunctionEnd) {
        throw PatchException(
            "su file check entry: no ret within $WORDS_BEFORE_ENTRY_WITH_RETURN instructions before the sub sp at 0x${entry.toString(16)} in $SMSDK_ARM64_LIBRARY",
        )
    }

    val returnBeforeLoopBound = (entry until loopBound step step).firstOrNull { Arm64.isReturn(words.getInt(it)) }
    if (returnBeforeLoopBound != null) {
        throw PatchException(
            "su file check entry: ret at 0x${returnBeforeLoopBound.toString(16)} separates the sub sp at 0x${entry.toString(16)} from the loop bound at 0x${loopBound.toString(16)} in $SMSDK_ARM64_LIBRARY",
        )
    }

    return entry
}

internal fun ByteArray.withSuFileCheckReturningZero(): ByteArray {
    val entry = locateSuFileCheckEntry(this)
    val patched = copyOf()
    val words = patched.words()
    words.putInt(entry, Arm64.moveWideZero(0, 0))
    words.putInt(entry + Arm64.INSTRUCTION_BYTES, Arm64.RETURN)
    return patched
}
