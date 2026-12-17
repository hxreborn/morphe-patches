/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.compatibility

import app.morphe.patcher.patch.PatchException
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val RES_TABLE_TYPE = 0x0002
private const val RES_TABLE_PACKAGE_TYPE = 0x0200
private const val RES_TABLE_TYPE_TYPE = 0x0201
private const val RES_TABLE_TYPE_SPEC_TYPE = 0x0202

private const val CHUNK_HEADER_SIZE = 8
private const val TYPE_FLAGS_OFFSET = 9
private const val TYPE_ENTRY_COUNT_OFFSET = 12
private const val TYPE_ENTRIES_START_OFFSET = 16
private const val SPEC_ENTRY_COUNT_OFFSET = 12
private const val FLAG_SPARSE = 0x01
private const val NO_ENTRY = -1
private const val OFFSET_UNIT = 4

private class Chunk(val buffer: ByteBuffer, val start: Int) {
    val type = buffer.getShort(start).toInt() and 0xFFFF
    val headerSize = buffer.getShort(start + 2).toInt() and 0xFFFF
    val size = buffer.getInt(start + 4)

    fun bytes(from: Int = 0, to: Int = size): ByteArray =
        ByteArray(to - from).also { buffer.duplicate().apply { position(start + from) }.get(it) }

    fun children(): Sequence<Chunk> = generateSequence(start + headerSize) { it + buffer.getInt(it + 4) }
        .takeWhile { it < start + size }
        .map { Chunk(buffer, it) }
}

private fun ByteArray.withInt(offset: Int, value: Int) = apply {
    ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).putInt(offset, value)
}

private fun Chunk.withChildren(children: List<ByteArray>): ByteArray {
    val out = ByteArrayOutputStream()
    out.write(bytes(to = headerSize))
    children.forEach(out::write)
    return out.toByteArray().withInt(4, out.size())
}

private fun Chunk.isSparseType() =
    type == RES_TABLE_TYPE_TYPE && buffer.get(start + TYPE_FLAGS_OFFSET).toInt() and FLAG_SPARSE != 0

private fun Chunk.dense(specEntryCount: Int?): ByteArray {
    val sparseCount = buffer.getInt(start + TYPE_ENTRY_COUNT_OFFSET)
    val entriesStart = buffer.getInt(start + TYPE_ENTRIES_START_OFFSET)
    val sparseOffsets = (0 until sparseCount).map { index ->
        val pair = start + headerSize + index * OFFSET_UNIT
        (buffer.getShort(pair).toInt() and 0xFFFF) to (buffer.getShort(pair + 2).toInt() and 0xFFFF) * OFFSET_UNIT
    }
    val entryCount = maxOf(specEntryCount ?: 0, (sparseOffsets.maxOfOrNull { it.first } ?: -1) + 1)
    val offsets = IntArray(entryCount) { NO_ENTRY }
    sparseOffsets.forEach { (index, offset) -> offsets[index] = offset }

    val denseEntriesStart = headerSize + entryCount * OFFSET_UNIT
    val entries = bytes(from = entriesStart)
    val header = bytes(to = headerSize).apply { this[TYPE_FLAGS_OFFSET] = (this[TYPE_FLAGS_OFFSET].toInt() and FLAG_SPARSE.inv()).toByte() }
        .withInt(4, denseEntriesStart + entries.size)
        .withInt(TYPE_ENTRY_COUNT_OFFSET, entryCount)
        .withInt(TYPE_ENTRIES_START_OFFSET, denseEntriesStart)
    val table = ByteBuffer.allocate(entryCount * OFFSET_UNIT).order(ByteOrder.LITTLE_ENDIAN)
    offsets.forEach(table::putInt)
    return header + table.array() + entries
}

private fun Chunk.densePackage(): ByteArray {
    val specEntryCounts = mutableMapOf<Int, Int>()
    return withChildren(
        children().map { child ->
            val typeId = child.buffer.get(child.start + CHUNK_HEADER_SIZE).toInt() and 0xFF
            when {
                child.type == RES_TABLE_TYPE_SPEC_TYPE -> child.bytes()
                    .also { specEntryCounts[typeId] = child.buffer.getInt(child.start + SPEC_ENTRY_COUNT_OFFSET) }
                child.isSparseType() -> child.dense(specEntryCounts[typeId])
                else -> child.bytes()
            }
        }.toList(),
    )
}

internal fun denseResourceTable(table: ByteArray): ByteArray? {
    val root = Chunk(ByteBuffer.wrap(table).order(ByteOrder.LITTLE_ENDIAN), 0)
    if (root.type != RES_TABLE_TYPE || root.size != table.size) throw PatchException("resources.arsc is not a resource table")

    val packages = root.children().filter { it.type == RES_TABLE_PACKAGE_TYPE }
    if (packages.none { pkg -> pkg.children().any { it.isSparseType() } }) return null

    return root.withChildren(
        root.children().map { if (it.type == RES_TABLE_PACKAGE_TYPE) it.densePackage() else it.bytes() }.toList(),
    )
}
