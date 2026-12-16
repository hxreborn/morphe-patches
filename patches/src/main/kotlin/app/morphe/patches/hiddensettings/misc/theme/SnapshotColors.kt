/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.hiddensettings.misc.theme

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.OutputStream

private const val DATA_BITS_PER_BYTE = 7
private const val DATA_BYTE_MASK = 0x7f
private const val MIN_SIGNED_BYTE_VALUE = -64
private const val MAX_SIGNED_BYTE_VALUE = 63
private const val END_BYTE_MARKER = 192
private const val CHANNEL_MAX = 255.0
private const val HIGH_WORD_SHIFT = 32
private const val ALPHA_WORDS = 4
private const val WORDS_PER_VALUE = 2
private val ZERO_WORD = byteArrayOf(END_BYTE_MARKER.toByte())

internal class SnapshotEdit(val offset: Int, val replacement: ByteArray)

private fun encodedWord(word: Int): ByteArray {
    val output = ByteArrayOutputStream()
    var value = word
    while (value < MIN_SIGNED_BYTE_VALUE || value > MAX_SIGNED_BYTE_VALUE) {
        output.write(value and DATA_BYTE_MASK)
        value = value shr DATA_BITS_PER_BYTE
    }
    output.write(value + END_BYTE_MARKER)
    return output.toByteArray()
}

private fun encodedDouble(value: Double): List<ByteArray> {
    val bits = value.toRawBits()
    return listOf(encodedWord(bits.toInt()), ZERO_WORD, encodedWord((bits ushr HIGH_WORD_SHIFT).toInt()), ZERO_WORD)
}

private fun colorWords(argb: Int): List<ByteArray> =
    listOf(argb ushr 24, argb ushr 16, argb ushr 8, argb).flatMap { encodedDouble((it and 0xff) / CHANNEL_MAX) }

private fun ByteArray.indicesOf(pattern: ByteArray): List<Int> = (0..size - pattern.size).filter { start ->
    pattern.indices.all { this[start + it] == pattern[it] }
}

internal fun ByteArray.blackColorEdits(argb: Int): List<SnapshotEdit> {
    val words = colorWords(argb)
    val record = words.reduce(ByteArray::plus)
    val starts = indicesOf(record)
    val start = starts.singleOrNull()
        ?: throw PatchException("Expected one snapshot record for color ${"%08x".format(argb)}, found ${starts.size}")
    val edits = mutableListOf<SnapshotEdit>()
    var offset = start
    words.forEachIndexed { index, word ->
        if (index >= ALPHA_WORDS && index % WORDS_PER_VALUE == 0) {
            edits += SnapshotEdit(offset, ByteArray(word.size - 1) + ZERO_WORD)
        }
        offset += word.size
    }
    return edits
}

internal fun List<SnapshotEdit>.writeEditTable(stream: OutputStream, library: ByteArray) {
    val output = DataOutputStream(stream)
    output.writeInt(size)
    forEach { edit ->
        output.writeInt(edit.offset)
        output.writeInt(edit.replacement.size)
        output.write(library, edit.offset, edit.replacement.size)
        output.write(edit.replacement)
    }
    output.flush()
}
