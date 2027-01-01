/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.hermes

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.writeInt

internal const val HEADER_LENGTH = 128
internal const val FUNCTION_COUNT_OFFSET = 40
internal const val FUNCTION_HEADER_LENGTH = 12
private const val OVERFLOW_ENTRY_LENGTH = 8
private const val STRING_LENGTH_SHIFT = 24
private const val STRING_OFFSET_MASK = 0x7FFFFF

internal class HermesStringTable(private val bundle: ByteArray) {
    private val counts = List(5) { bundle.readInt(FUNCTION_COUNT_OFFSET + it * Int.SIZE_BYTES) }
    private val entries = counts.let { (functions, kinds, identifiers) ->
        HEADER_LENGTH + functions * FUNCTION_HEADER_LENGTH + (kinds + identifiers) * Int.SIZE_BYTES
    }
    private val storage = counts.let { (_, _, _, strings, overflows) ->
        entries + strings * Int.SIZE_BYTES + overflows * OVERFLOW_ENTRY_LENGTH
    }

    fun idOf(value: String): Int {
        val bytes = value.toByteArray(Charsets.US_ASCII)
        return (0 until counts[3]).singleOrNull { id ->
            val entry = bundle.readInt(entries + id * Int.SIZE_BYTES)
            val start = storage + entry.storageOffset()
            entry ushr STRING_LENGTH_SHIFT == bytes.size && entry and 1 == 0 &&
                bytes.indices.all { bundle[start + it] == bytes[it] }
        } ?: throw PatchException("Expected one \"$value\" in the JavaScript bundle")
    }

    fun storageOffsetOf(id: Int) = bundle.readInt(entries + id * Int.SIZE_BYTES).storageOffset()

    fun store(id: Int, storageOffset: Int, value: String) {
        value.toByteArray(Charsets.US_ASCII).copyInto(bundle, storage + storageOffset)
        bundle.writeInt(entries + id * Int.SIZE_BYTES, (value.length shl STRING_LENGTH_SHIFT) or (storageOffset shl 1))
    }

    private fun Int.storageOffset() = this ushr 1 and STRING_OFFSET_MASK
}
