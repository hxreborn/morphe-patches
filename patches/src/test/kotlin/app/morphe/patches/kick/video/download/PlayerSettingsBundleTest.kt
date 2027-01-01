/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.download

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.kick.misc.settings.PATCHES_ROW_LINK
import app.morphe.patches.shared.misc.hermes.FUNCTION_COUNT_OFFSET
import app.morphe.patches.shared.misc.hermes.HEADER_LENGTH
import app.morphe.patches.shared.readInt
import app.morphe.util.byteArrayOf
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val LARGE_HEADER_START = 512
private const val FUNCTION_START = 600
private val strings = listOf(SPEED_LABEL, BIND_METHOD, PATCHES_ROW_LINK, DOWNLOAD_LABEL)

private val beforeRow = byteArrayOf("34 08 00 41 0D 03 00 00 00 89 01 01 45 0B 01 00 32 EE 37 0D 00 0B")
private val afterRow = byteArrayOf("02 01 5C 01")
private val stockRow = byteArrayOf(
    "5A 07 04 00 90 04 99 B1 19 0A 0A 04 B3 34 0A 44 0C 09 07 A6 45 04 01 0B A6 E5 " +
        "02 01 CE 11 00 00 9D 41 03 00 90 0E 00 00 6E 0E 0F 00 0E 52 01 0E 00 " +
        "84 0D 0D D7 8C 52 01 0D 01 6F 0A 0C 00 04 01",
)
private val rowsWithDownload = byteArrayOf(
    "5A 07 04 00 90 04 99 B1 19 0A 0A 04 B3 7D 0A 44 0C 09 07 A6 45 04 01 0B A6 E5 " +
        "02 01 CE 11 00 00 9D 41 03 00 90 0E 00 00 6E 0E 0F 00 0E 52 01 0E 00 " +
        "84 0E 0D D7 8C 52 01 0E 01 6F 0E 0C 00 04 01 " +
        "3B 0D 0D 01 90 0A 01 00 5D 0A 0D 0A 91 01 02 00 00 00 1E 01 01 0B 6F 01 0A 0D 00 01 " +
        "02 0D CE 11 00 00 9D 41 03 00 52 0D 01 01 90 01 03 00 6E 01 0F 00 01 52 0D 01 00 " +
        "6F 0D 0C 00 04 0D 09 0A 02 00 5A 0A 0E 00 5A 0A 0D 01",
)

private fun stockBundle(row: ByteArray = stockRow): ByteArray {
    val function = beforeRow + row + afterRow
    return ByteBuffer.allocate(FUNCTION_START + function.size + 20).order(ByteOrder.LITTLE_ENDIAN).apply {
        putInt(FUNCTION_COUNT_OFFSET, 1)
        putInt(FUNCTION_COUNT_OFFSET + 3 * Int.SIZE_BYTES, strings.size)
        position(HEADER_LENGTH)
        putInt(LARGE_HEADER_START).putInt(0).putInt(0x20000000)
        strings.runningFold(0) { offset, string -> offset + string.length }.zip(strings)
            .forEach { (offset, string) -> putInt((string.length shl 24) or (offset shl 1)) }
        put(strings.joinToString("").toByteArray())
        putInt(LARGE_HEADER_START, FUNCTION_START)
        putInt(LARGE_HEADER_START + 12, function.size)
        position(FUNCTION_START)
        put(function)
    }.array()
}

class PlayerSettingsBundleTest {
    @Test
    fun `moves the player settings to the end with a download row`() {
        val stock = stockBundle()

        val bundle = addDownloadRow(stock.copyOf())

        val start = bundle.readInt(LARGE_HEADER_START)
        val end = start + bundle.readInt(LARGE_HEADER_START + 12)
        assertEquals(stock.size - 20, start)
        assertEquals(bundle.size - 20, end)
        assertEquals(bundle.size, bundle.readInt(32))
        assertContentEquals(beforeRow + rowsWithDownload + afterRow, bundle.copyOfRange(start, end))
    }

    @Test
    fun `fails when the playback speed row is missing`() {
        val changedRow = stockRow.copyOf().apply { this[0] = 0 }

        assertFailsWith<PatchException> { addDownloadRow(stockBundle(changedRow)) }
    }
}
