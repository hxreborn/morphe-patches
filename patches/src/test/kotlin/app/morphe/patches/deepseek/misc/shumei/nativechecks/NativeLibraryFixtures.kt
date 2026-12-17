/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal const val GAP_BYTES = 16
private const val FILLER = 0xa5.toByte()
private const val WORD_BYTES = 4
private const val NOP_WORD = 0xd503201f.toInt()
private const val RETURN_WORD = 0xd65f03c0.toInt()
private const val BRANCH_LINK_WORD = 0x97ff776b.toInt()
private const val SUB_SP_WORD = 0xd101c3ff.toInt()
private const val COMPARE_X8_WITH_PATH_COUNT_WORD = 0xf1009d1f.toInt()

internal fun encrypted(plain: String, key: Int): ByteArray =
    ByteArray(plain.length + 1) { ((if (it < plain.length) plain[it].code else 0) xor key).toByte() }

internal fun codeWords(vararg words: Int): ByteArray {
    val buffer = ByteBuffer.allocate(words.size * WORD_BYTES).order(ByteOrder.LITTLE_ENDIAN)
    words.forEach(buffer::putInt)
    return buffer.array()
}

internal fun suFileCheckFunction(): ByteArray = codeWords(
    RETURN_WORD,
    BRANCH_LINK_WORD,
    SUB_SP_WORD,
    NOP_WORD,
    COMPARE_X8_WITH_PATH_COUNT_WORD,
    NOP_WORD,
)

internal fun libraryOf(vararg parts: ByteArray): ByteArray {
    val filler = ByteArray(GAP_BYTES) { FILLER }
    return parts.fold(filler) { image, part -> image + part + filler }
}

internal fun ByteArray.decrypted(start: Int, length: Int, key: Int) =
    String(ByteArray(length) { (this[start + it].toInt() xor key).toByte() }, Charsets.ISO_8859_1)

internal fun changedOffsets(before: ByteArray, after: ByteArray) = before.indices.filter { before[it] != after[it] }
