/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clipstudiopaint.misc.compatibility

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val TYPE_HEADER_SIZE = 84
private const val PACKAGE_HEADER_SIZE = 288
private const val SPEC_ENTRY_COUNT = 4

internal class DenseResourceTableTest {
    @Test
    fun `rewrites a sparse type chunk with an offset for every entry of its spec`() {
        val entries = ByteArray(24) { it.toByte() }
        val sparse = typeChunk(flags = 1, offsets = intArrayOf(1 or (0 shl 16), 3 or (2 shl 16)), entries = entries)

        val dense = denseResourceTable(table(typeSpec(), sparse))!!.le()

        assertEquals(dense.capacity(), dense.getInt(4))
        val pkg = 12
        assertEquals(dense.capacity() - pkg, dense.getInt(pkg + 4))
        val type = pkg + PACKAGE_HEADER_SIZE + 16 + SPEC_ENTRY_COUNT * 4
        assertEquals(0x0201, dense.getShort(type).toInt())
        assertEquals(0, dense.get(type + 9).toInt())
        assertEquals(SPEC_ENTRY_COUNT, dense.getInt(type + 12))
        val entriesStart = TYPE_HEADER_SIZE + SPEC_ENTRY_COUNT * 4
        assertEquals(entriesStart, dense.getInt(type + 16))
        assertEquals(entriesStart + entries.size, dense.getInt(type + 4))
        assertContentEquals(intArrayOf(-1, 0, -1, 8), IntArray(SPEC_ENTRY_COUNT) { dense.getInt(type + TYPE_HEADER_SIZE + it * 4) })
        assertContentEquals(entries, ByteArray(entries.size).also { dense.position(type + entriesStart); dense.get(it) })
    }

    @Test
    fun `covers entries past a spec that declares fewer`() {
        val sparse = typeChunk(flags = 1, offsets = intArrayOf(6 or (0 shl 16)), entries = ByteArray(8))

        val dense = denseResourceTable(table(typeSpec(), sparse))!!.le()

        val type = 12 + PACKAGE_HEADER_SIZE + 16 + SPEC_ENTRY_COUNT * 4
        assertEquals(7, dense.getInt(type + 12))
        assertEquals(0, dense.getInt(type + TYPE_HEADER_SIZE + 6 * 4))
    }

    @Test
    fun `leaves a table without sparse chunks alone`() {
        val denseChunk = typeChunk(flags = 0, offsets = intArrayOf(0, -1, -1, -1), entries = ByteArray(8))

        assertNull(denseResourceTable(table(typeSpec(), denseChunk)))
    }

    private fun ByteArray.le() = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)

    private fun chunk(type: Int, headerSize: Int, body: ByteArray, header: (ByteBuffer) -> Unit = {}): ByteArray =
        ByteArray(headerSize + body.size).also { bytes ->
            val buffer = bytes.le()
            buffer.putShort(0, type.toShort()).putShort(2, headerSize.toShort()).putInt(4, bytes.size)
            header(buffer)
            body.copyInto(bytes, headerSize)
        }

    private fun typeSpec() = chunk(0x0202, 16, ByteArray(SPEC_ENTRY_COUNT * 4)) {
        it.put(8, 1).putInt(12, SPEC_ENTRY_COUNT)
    }

    private fun typeChunk(flags: Int, offsets: IntArray, entries: ByteArray): ByteArray {
        val offsetBytes = ByteArray(offsets.size * 4).also { bytes -> offsets.forEachIndexed { i, o -> bytes.le().putInt(i * 4, o) } }
        return chunk(0x0201, TYPE_HEADER_SIZE, offsetBytes + entries) {
            it.put(8, 1).put(9, flags.toByte()).putInt(12, offsets.size).putInt(16, TYPE_HEADER_SIZE + offsetBytes.size)
        }
    }

    private fun table(vararg children: ByteArray): ByteArray {
        val pkg = chunk(0x0200, PACKAGE_HEADER_SIZE, children.reduce(ByteArray::plus)) { it.putInt(8, 0x7f) }
        return chunk(0x0002, 12, pkg) { it.putInt(8, 1) }
    }
}
