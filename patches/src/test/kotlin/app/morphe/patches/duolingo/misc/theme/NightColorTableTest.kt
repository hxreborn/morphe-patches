/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.theme

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class NightColorTableTest {

    private val page = NightColor(0x7f060002, "juicySnow", 0xff131f22.toInt())
    private val translucentPage = NightColor(0x7f060004, "juicySnow70", 0xb3131f24.toInt())

    private class Chunk(private val table: ByteBuffer, private val start: Int) {
        val type = short(0)
        val headerSize = short(2)
        val size = int(4)

        fun byte(offset: Int) = table.get(start + offset).toInt()

        fun short(offset: Int) = table.getShort(start + offset).toInt()

        fun int(offset: Int) = table.getInt(start + offset)

        fun children(): List<Chunk> {
            val children = mutableListOf<Chunk>()
            var offset = headerSize
            while (offset < size) {
                val child = Chunk(table, start + offset)
                children += child
                offset += child.size
            }
            assertEquals(size, offset)
            return children
        }
    }

    private fun table(vararg colors: NightColor): Chunk {
        val bytes = nightColorTable("com.duolingo", colors.toList())
        val table = Chunk(ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN), 0)
        assertEquals(bytes.size, table.size)
        return table
    }

    private fun packageChunk(vararg colors: NightColor) = table(*colors).children().last()

    @Test
    fun `nests the package after an empty string pool`() {
        val table = table(page)

        assertEquals(0x0002, table.type)
        assertEquals(1, table.int(8))
        assertEquals(listOf(0x0001, 0x0200), table.children().map { it.type })
    }

    @Test
    fun `keeps the package id and one night type`() {
        val packageChunk = packageChunk(page, translucentPage)

        assertEquals(0x7f, packageChunk.int(8))
        assertEquals(listOf(0x0001, 0x0001, 0x0202, 0x0201), packageChunk.children().map { it.type })
        val nightType = packageChunk.children().last()
        assertEquals(6, nightType.byte(8))
        assertEquals(30, nightType.short(20 + 24))
        assertEquals(0x20, nightType.byte(20 + 29))
    }

    @Test
    fun `stores each color at its own entry and leaves the others empty`() {
        val (typeSpec, nightType) = packageChunk(translucentPage, page).children().takeLast(2)

        assertEquals(5, nightType.int(12))
        val offsets = (0..4).map { nightType.int(nightType.headerSize + it * 4) }
        assertEquals(listOf(-1, -1, 0, -1, 16), offsets)
        val entries = nightType.int(16)
        assertEquals(page.argb, nightType.int(entries + 12))
        assertEquals(translucentPage.argb, nightType.int(entries + 16 + 12))
        assertEquals(listOf(0, 0, 0x1000, 0, 0x1000), (0..4).map { typeSpec.int(typeSpec.headerSize + it * 4) })
    }

    @Test
    fun `rejects colors of different resource types`() {
        val otherType = NightColor(0x7f070004, "other", page.argb)

        assertFailsWith<PatchException> { nightColorTable("com.duolingo", listOf(page, otherType)) }
    }

    @Test
    fun `reads colors with and without alpha`() {
        assertEquals(0xff131f22.toInt(), parseColor("juicySnow", "#131f22"))
        assertEquals(0xb3131f24.toInt(), parseColor("juicySnow70", "#B3131F24"))
    }

    @Test
    fun `rejects values that are not literal colors`() {
        for (value in listOf("", "131f22", "#123", "#1131f22", "#13zf22", "@color/juicyHare", "@null")) {
            assertFailsWith<PatchException>(value) { parseColor("juicySnow", value) }
        }
    }
}
